package com.example.domain.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.max

data class HomeConsumptionInput(
    val homeId: String,
    val homeName: String,
    val units: Double,
    val customPercentage: Double? = null
)

data class CalculatedSplitResult(
    val homeId: String,
    val homeName: String,
    val units: Double,
    val percentage: Double, // in % (e.g. 36.36)
    val amount: Double      // in ₹ rounded to 2 decimals
)

data class BillCalculationSummary(
    val mainUnits: Double,
    val totalSubUnits: Double,
    val commonUnits: Double,
    val commonPercentage: Double,
    val commonCost: Double,
    val totalBillAmount: Double,
    val splits: List<CalculatedSplitResult>,
    val splitMethod: String,
    val commonDistributionMethod: String,
    val assignedHomeIdForCommon: String?
)

object BillSplitCalculator {

    const val METHOD_USAGE_BASED = "USAGE_BASED"
    const val METHOD_EQUAL = "EQUAL"
    const val METHOD_PERCENTAGE = "PERCENTAGE"

    const val COMMON_SPLIT_EQUAL = "EQUAL"
    const val COMMON_SPLIT_ASSIGN_HOME = "ASSIGN_HOME"

    fun calculate(
        mainUnits: Double,
        totalBillAmount: Double,
        homeInputs: List<HomeConsumptionInput>,
        splitMethod: String = METHOD_USAGE_BASED,
        commonDistribution: String = COMMON_SPLIT_EQUAL,
        commonAssignedHomeId: String? = null
    ): BillCalculationSummary {
        val safeMainUnits = max(0.0, mainUnits)
        val safeTotalBill = max(0.0, totalBillAmount)
        val activeHomes = homeInputs.filter { it.homeId.isNotBlank() }
        val totalSubUnits = activeHomes.sumOf { max(0.0, it.units) }
        val commonUnits = max(0.0, safeMainUnits - totalSubUnits)

        val commonPercentage = if (safeMainUnits > 0.0) {
            roundTo2((commonUnits / safeMainUnits) * 100.0)
        } else 0.0

        val commonCost = if (safeMainUnits > 0.0) {
            roundTo2((commonUnits / safeMainUnits) * safeTotalBill)
        } else 0.0

        if (activeHomes.isEmpty() || safeTotalBill <= 0.0) {
            val emptySplits = activeHomes.map {
                CalculatedSplitResult(it.homeId, it.homeName, it.units, 0.0, 0.0)
            }
            return BillCalculationSummary(
                mainUnits = safeMainUnits,
                totalSubUnits = totalSubUnits,
                commonUnits = commonUnits,
                commonPercentage = commonPercentage,
                commonCost = commonCost,
                totalBillAmount = safeTotalBill,
                splits = emptySplits,
                splitMethod = splitMethod,
                commonDistributionMethod = commonDistribution,
                assignedHomeIdForCommon = commonAssignedHomeId
            )
        }

        val initialSplits = when (splitMethod) {
            METHOD_EQUAL -> {
                val equalAmount = roundTo2(safeTotalBill / activeHomes.size)
                val equalPercent = roundTo2(100.0 / activeHomes.size)
                activeHomes.map { home ->
                    CalculatedSplitResult(
                        homeId = home.homeId,
                        homeName = home.homeName,
                        units = home.units,
                        percentage = equalPercent,
                        amount = equalAmount
                    )
                }
            }

            METHOD_PERCENTAGE -> {
                val totalCustomPercent = activeHomes.sumOf { it.customPercentage ?: 0.0 }
                activeHomes.map { home ->
                    val rawPercent = if (totalCustomPercent > 0) {
                        ((home.customPercentage ?: 0.0) / totalCustomPercent) * 100.0
                    } else {
                        100.0 / activeHomes.size
                    }
                    val amount = roundTo2((rawPercent / 100.0) * safeTotalBill)
                    CalculatedSplitResult(
                        homeId = home.homeId,
                        homeName = home.homeName,
                        units = home.units,
                        percentage = roundTo2(rawPercent),
                        amount = amount
                    )
                }
            }

            else -> { // METHOD_USAGE_BASED (Default)
                if (safeMainUnits <= 0.0) {
                    val equalAmount = roundTo2(safeTotalBill / activeHomes.size)
                    val equalPercent = roundTo2(100.0 / activeHomes.size)
                    activeHomes.map { home ->
                        CalculatedSplitResult(
                            homeId = home.homeId,
                            homeName = home.homeName,
                            units = home.units,
                            percentage = equalPercent,
                            amount = equalAmount
                        )
                    }
                } else {
                    activeHomes.map { home ->
                        val homeUnits = max(0.0, home.units)
                        val directCost = (homeUnits / safeMainUnits) * safeTotalBill
                        val commonCostShare = when {
                            commonDistribution == COMMON_SPLIT_ASSIGN_HOME && home.homeId == commonAssignedHomeId -> {
                                commonCost
                            }
                            commonDistribution == COMMON_SPLIT_ASSIGN_HOME -> {
                                0.0
                            }
                            else -> {
                                // Distributed equally among all active homes
                                commonCost / activeHomes.size
                            }
                        }
                        val totalHomeCost = directCost + commonCostShare
                        val effectivePercentage = if (safeTotalBill > 0) {
                            (totalHomeCost / safeTotalBill) * 100.0
                        } else 0.0

                        CalculatedSplitResult(
                            homeId = home.homeId,
                            homeName = home.homeName,
                            units = homeUnits,
                            percentage = roundTo2(effectivePercentage),
                            amount = roundTo2(totalHomeCost)
                        )
                    }
                }
            }
        }

        // Reconcile rounding to ensure exact sum matches safeTotalBill down to the paise
        val reconciledSplits = reconcilePaise(initialSplits, safeTotalBill)

        return BillCalculationSummary(
            mainUnits = safeMainUnits,
            totalSubUnits = totalSubUnits,
            commonUnits = commonUnits,
            commonPercentage = commonPercentage,
            commonCost = commonCost,
            totalBillAmount = safeTotalBill,
            splits = reconciledSplits,
            splitMethod = splitMethod,
            commonDistributionMethod = commonDistribution,
            assignedHomeIdForCommon = commonAssignedHomeId
        )
    }

    private fun reconcilePaise(
        splits: List<CalculatedSplitResult>,
        targetTotal: Double
    ): List<CalculatedSplitResult> {
        if (splits.isEmpty()) return splits

        val currentTotal = splits.sumOf { it.amount }
        val diff = roundTo2(targetTotal - currentTotal)

        if (diff == 0.0) return splits

        // Adjust the difference (typically +/- 0.01 or 0.02) to the largest share item
        val largestIndex = splits.indices.maxByOrNull { splits[it].amount } ?: (splits.size - 1)
        return splits.mapIndexed { index, item ->
            if (index == largestIndex) {
                val newAmount = roundTo2(item.amount + diff)
                val newPercentage = if (targetTotal > 0) roundTo2((newAmount / targetTotal) * 100.0) else item.percentage
                item.copy(amount = newAmount, percentage = newPercentage)
            } else {
                item
            }
        }
    }

    fun roundTo2(value: Double): Double {
        return BigDecimal(value.toString())
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }
}

package com.example.data.local

import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.data.model.Payment
import com.example.domain.calculator.BillSplitCalculator
import com.example.domain.calculator.HomeConsumptionInput
import java.util.UUID

object SeedData {

    const val MAIN_METER_ID = "main-meter-001"
    const val HOME_A_ID = "home-a-001"
    const val HOME_B_ID = "home-b-002"
    const val HOME_C_ID = "home-c-003"

    val defaultHomes = listOf(
        Home(
            id = HOME_A_ID,
            name = "Home A",
            occupantName = "Sany",
            meterNumber = "MTR001",
            isActive = true,
            notes = "First Floor - 2BHK"
        ),
        Home(
            id = HOME_B_ID,
            name = "Home B",
            occupantName = "Kumar",
            meterNumber = "MTR002",
            isActive = true,
            notes = "Ground Floor - 2BHK"
        ),
        Home(
            id = HOME_C_ID,
            name = "Home C",
            occupantName = "Priya",
            meterNumber = "MTR003",
            isActive = true,
            notes = "Second Floor - 2BHK"
        )
    )

    val defaultMeters = listOf(
        Meter(
            id = MAIN_METER_ID,
            homeId = null,
            meterNumber = "EB-MAIN-TNEB-889",
            type = "MAIN",
            isMain = true,
            notes = "TANGEDCO Main Service Meter No. 04-219-008-889"
        ),
        Meter(
            id = "meter-sub-001",
            homeId = HOME_A_ID,
            meterNumber = "MTR001",
            type = "SUB",
            isMain = false,
            notes = "Sub Meter for Home A (Sany)"
        ),
        Meter(
            id = "meter-sub-002",
            homeId = HOME_B_ID,
            meterNumber = "MTR002",
            type = "SUB",
            isMain = false,
            notes = "Sub Meter for Home B (Kumar)"
        ),
        Meter(
            id = "meter-sub-003",
            homeId = HOME_C_ID,
            meterNumber = "MTR003",
            type = "SUB",
            isMain = false,
            notes = "Sub Meter for Home C (Priya)"
        )
    )

    // Data for May to October 2026
    data class MonthSeedSpec(
        val monthCode: String,
        val monthLabel: String,
        val billNumber: String,
        val billAmount: Double,
        val mainPrev: Double,
        val mainCurr: Double,
        val homeAPrev: Double,
        val homeACurr: Double,
        val homeBPrev: Double,
        val homeBCurr: Double,
        val homeCPrev: Double,
        val homeCCurr: Double,
        val billDate: String,
        val dueDate: String,
        val paymentStatus: String,
        val paymentDate: String?
    )

    val monthsSpecs = listOf(
        MonthSeedSpec(
            monthCode = "2026-05",
            monthLabel = "May 2026",
            billNumber = "EB-2026-05-889",
            billAmount = 1980.0,
            mainPrev = 1100.0,
            mainCurr = 1370.0, // 270 units
            homeAPrev = 720.0,
            homeACurr = 825.0, // 105 units
            homeBPrev = 560.0,
            homeBCurr = 635.0, // 75 units
            homeCPrev = 600.0,
            homeCCurr = 670.0, // 70 units
            billDate = "2026-05-06",
            dueDate = "2026-05-22",
            paymentStatus = "PAID",
            paymentDate = "2026-05-18"
        ),
        MonthSeedSpec(
            monthCode = "2026-06",
            monthLabel = "Jun 2026",
            billNumber = "EB-2026-06-889",
            billAmount = 2050.0,
            mainPrev = 1370.0,
            mainCurr = 1650.0, // 280 units
            homeAPrev = 825.0,
            homeACurr = 935.0, // 110 units
            homeBPrev = 635.0,
            homeBCurr = 715.0, // 80 units
            homeCPrev = 670.0,
            homeCCurr = 740.0, // 70 units
            billDate = "2026-06-05",
            dueDate = "2026-06-20",
            paymentStatus = "PAID",
            paymentDate = "2026-06-16"
        ),
        MonthSeedSpec(
            monthCode = "2026-07",
            monthLabel = "Jul 2026",
            billNumber = "EB-2026-07-889",
            billAmount = 2150.0,
            mainPrev = 1650.0,
            mainCurr = 1945.0, // 295 units
            homeAPrev = 935.0,
            homeACurr = 1050.0, // 115 units
            homeBPrev = 715.0,
            homeBCurr = 800.0, // 85 units
            homeCPrev = 740.0,
            homeCCurr = 815.0, // 75 units
            billDate = "2026-07-06",
            dueDate = "2026-07-22",
            paymentStatus = "PAID",
            paymentDate = "2026-07-19"
        ),
        MonthSeedSpec(
            monthCode = "2026-08",
            monthLabel = "Aug 2026",
            billNumber = "EB-2026-08-889",
            billAmount = 2320.0,
            mainPrev = 1945.0,
            mainCurr = 2255.0, // 310 units
            homeAPrev = 1050.0,
            homeACurr = 1170.0, // 120 units
            homeBPrev = 800.0,
            homeBCurr = 885.0, // 85 units
            homeCPrev = 815.0,
            homeCCurr = 895.0, // 80 units
            billDate = "2026-08-05",
            dueDate = "2026-08-21",
            paymentStatus = "PAID",
            paymentDate = "2026-08-17"
        ),
        MonthSeedSpec(
            monthCode = "2026-09",
            monthLabel = "Sep 2026",
            billNumber = "EB-2026-09-889",
            billAmount = 2150.0,
            mainPrev = 2255.0,
            mainCurr = 2565.0, // 310 units
            homeAPrev = 1170.0,
            homeACurr = 1290.0, // 120 units
            homeBPrev = 885.0,
            homeBCurr = 965.0, // 80 units
            homeCPrev = 895.0,
            homeCCurr = 980.0, // 85 units
            billDate = "2026-09-06",
            dueDate = "2026-09-22",
            paymentStatus = "PAID",
            paymentDate = "2026-09-18"
        ),
        MonthSeedSpec(
            monthCode = "2026-10",
            monthLabel = "Oct 2026",
            billNumber = "EB-2026-10-889",
            billAmount = 2400.0,
            mainPrev = 2565.0,
            mainCurr = 2895.0, // 330 units
            homeAPrev = 1290.0,
            homeACurr = 1410.0, // 120 units
            homeBPrev = 965.0,
            homeBCurr = 1050.0, // 85 units
            homeCPrev = 980.0,
            homeCCurr = 1075.0, // 95 units
            billDate = "2026-10-04",
            dueDate = "2026-10-20",
            paymentStatus = "PENDING",
            paymentDate = null
        )
    )

    fun generateSeedData(): GeneratedSeedBundle {
        val bills = mutableListOf<EbBill>()
        val readings = mutableListOf<MeterReading>()
        val splits = mutableListOf<BillSplit>()
        val payments = mutableListOf<Payment>()

        for (spec in monthsSpecs) {
            val billId = "bill-${spec.monthCode}"
            val mainConsumption = spec.mainCurr - spec.mainPrev
            val homeAConsumption = spec.homeACurr - spec.homeAPrev
            val homeBConsumption = spec.homeBCurr - spec.homeBPrev
            val homeCConsumption = spec.homeCCurr - spec.homeCPrev
            val totalSub = homeAConsumption + homeBConsumption + homeCConsumption
            val common = mainConsumption - totalSub

            // Main reading
            readings.add(
                MeterReading(
                    id = "read-main-${spec.monthCode}",
                    meterId = MAIN_METER_ID,
                    homeId = null,
                    billingMonth = spec.monthCode,
                    monthLabel = spec.monthLabel,
                    previousReading = spec.mainPrev,
                    currentReading = spec.mainCurr,
                    consumption = mainConsumption,
                    notes = "TANGEDCO Main Service Reading"
                )
            )

            // Sub readings
            readings.add(
                MeterReading(
                    id = "read-homeA-${spec.monthCode}",
                    meterId = "meter-sub-001",
                    homeId = HOME_A_ID,
                    billingMonth = spec.monthCode,
                    monthLabel = spec.monthLabel,
                    previousReading = spec.homeAPrev,
                    currentReading = spec.homeACurr,
                    consumption = homeAConsumption,
                    notes = "Home A sub-meter reading"
                )
            )
            readings.add(
                MeterReading(
                    id = "read-homeB-${spec.monthCode}",
                    meterId = "meter-sub-002",
                    homeId = HOME_B_ID,
                    billingMonth = spec.monthCode,
                    monthLabel = spec.monthLabel,
                    previousReading = spec.homeBPrev,
                    currentReading = spec.homeBCurr,
                    consumption = homeBConsumption,
                    notes = "Home B sub-meter reading"
                )
            )
            readings.add(
                MeterReading(
                    id = "read-homeC-${spec.monthCode}",
                    meterId = "meter-sub-003",
                    homeId = HOME_C_ID,
                    billingMonth = spec.monthCode,
                    monthLabel = spec.monthLabel,
                    previousReading = spec.homeCPrev,
                    currentReading = spec.homeCCurr,
                    consumption = homeCConsumption,
                    notes = "Home C sub-meter reading"
                )
            )

            // Bill
            val bill = EbBill(
                id = billId,
                billingMonth = spec.monthCode,
                monthLabel = spec.monthLabel,
                billNumber = spec.billNumber,
                prevMainReading = spec.mainPrev,
                currMainReading = spec.mainCurr,
                mainConsumption = mainConsumption,
                totalSubConsumption = totalSub,
                commonConsumption = common,
                billAmount = spec.billAmount,
                billDate = spec.billDate,
                dueDate = spec.dueDate,
                paymentStatus = spec.paymentStatus,
                paymentDate = spec.paymentDate,
                paymentMethod = if (spec.paymentStatus == "PAID") "UPI" else null,
                splitMethod = BillSplitCalculator.METHOD_USAGE_BASED,
                commonSplitOption = BillSplitCalculator.COMMON_SPLIT_EQUAL,
                notes = "Monthly EB bill for ${spec.monthLabel}"
            )
            bills.add(bill)

            // Calculate splits using BillSplitCalculator
            val homeInputs = listOf(
                HomeConsumptionInput(HOME_A_ID, "Home A", homeAConsumption),
                HomeConsumptionInput(HOME_B_ID, "Home B", homeBConsumption),
                HomeConsumptionInput(HOME_C_ID, "Home C", homeCConsumption)
            )
            val calcResult = BillSplitCalculator.calculate(
                mainUnits = mainConsumption,
                totalBillAmount = spec.billAmount,
                homeInputs = homeInputs,
                splitMethod = BillSplitCalculator.METHOD_USAGE_BASED,
                commonDistribution = BillSplitCalculator.COMMON_SPLIT_EQUAL
            )

            for (s in calcResult.splits) {
                splits.add(
                    BillSplit(
                        id = UUID.randomUUID().toString(),
                        billId = billId,
                        homeId = s.homeId,
                        homeName = s.homeName,
                        units = s.units,
                        percentage = s.percentage,
                        amount = s.amount,
                        notes = "Split for ${spec.monthLabel}"
                    )
                )
            }

            // Payment record if paid
            if (spec.paymentStatus == "PAID") {
                payments.add(
                    Payment(
                        id = "pay-${spec.monthCode}",
                        billId = billId,
                        amountPaid = spec.billAmount,
                        paymentDate = spec.paymentDate ?: spec.dueDate,
                        paymentMethod = "UPI",
                        transactionRef = "UPI-REF-${spec.monthCode.replace("-", "")}992",
                        notes = "Settled via Google Pay to TANGEDCO"
                    )
                )
            }
        }

        return GeneratedSeedBundle(
            homes = defaultHomes,
            meters = defaultMeters,
            bills = bills,
            readings = readings,
            splits = splits,
            payments = payments
        )
    }

    data class GeneratedSeedBundle(
        val homes: List<Home>,
        val meters: List<Meter>,
        val bills: List<EbBill>,
        val readings: List<MeterReading>,
        val splits: List<BillSplit>,
        val payments: List<Payment>
    )
}

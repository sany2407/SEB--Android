package com.example

import com.example.domain.calculator.BillSplitCalculator
import com.example.domain.calculator.HomeConsumptionInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testProportionalBillSplitWithCommonSharedEqually() {
        // From prompt: Total bill ₹2400, Main = 330 units, Home A = 120, Home B = 85, Home C = 95
        // Total sub-meter = 300, Common = 30
        // Direct cost: Home A = 120/330 * 2400 = 872.73
        // Common cost = 30/330 * 2400 = 218.18
        // Each home common share = 218.18 / 3 = 72.73
        // Total Home A share = 872.73 + 72.73 = 945.46
        val homeInputs = listOf(
            HomeConsumptionInput("h1", "Home A", 120.0),
            HomeConsumptionInput("h2", "Home B", 85.0),
            HomeConsumptionInput("h3", "Home C", 95.0)
        )

        val result = BillSplitCalculator.calculate(
            mainUnits = 330.0,
            totalBillAmount = 2400.0,
            homeInputs = homeInputs,
            splitMethod = BillSplitCalculator.METHOD_USAGE_BASED,
            commonDistribution = BillSplitCalculator.COMMON_SPLIT_EQUAL
        )

        assertEquals(330.0, result.mainUnits, 0.01)
        assertEquals(300.0, result.totalSubUnits, 0.01)
        assertEquals(30.0, result.commonUnits, 0.01)
        assertEquals(218.18, result.commonCost, 0.05)

        // Verify that sum of allocated home amounts equals exactly ₹2400.0 down to the paise
        val sumAllocated = result.splits.sumOf { it.amount }
        assertEquals(2400.0, sumAllocated, 0.001)

        val homeA = result.splits.find { it.homeId == "h1" }!!
        val homeB = result.splits.find { it.homeId == "h2" }!!
        val homeC = result.splits.find { it.homeId == "h3" }!!

        assertTrue("Home A (with 1/3 common) should be ~945.45", homeA.amount in 944.0..946.5)
        assertTrue("Home B (with 1/3 common) should be ~690.91", homeB.amount in 689.5..692.0)
        assertTrue("Home C (with 1/3 common) should be ~763.64", homeC.amount in 762.5..765.0)
    }

    @Test
    fun testEqualSplit() {
        val homeInputs = listOf(
            HomeConsumptionInput("h1", "Home A", 100.0),
            HomeConsumptionInput("h2", "Home B", 50.0),
            HomeConsumptionInput("h3", "Home C", 80.0)
        )

        val result = BillSplitCalculator.calculate(
            mainUnits = 300.0,
            totalBillAmount = 3000.0,
            homeInputs = homeInputs,
            splitMethod = BillSplitCalculator.METHOD_EQUAL
        )

        val sumAllocated = result.splits.sumOf { it.amount }
        assertEquals(3000.0, sumAllocated, 0.001)
        result.splits.forEach {
            assertEquals(1000.0, it.amount, 0.01)
        }
    }

    @Test
    fun testCommonAssignedToHome() {
        val homeInputs = listOf(
            HomeConsumptionInput("h1", "Home A", 100.0),
            HomeConsumptionInput("h2", "Home B", 100.0)
        )

        val result = BillSplitCalculator.calculate(
            mainUnits = 250.0, // 50 units common
            totalBillAmount = 2500.0,
            homeInputs = homeInputs,
            splitMethod = BillSplitCalculator.METHOD_USAGE_BASED,
            commonDistribution = BillSplitCalculator.COMMON_SPLIT_ASSIGN_HOME,
            commonAssignedHomeId = "h1"
        )

        assertEquals(2500.0, result.splits.sumOf { it.amount }, 0.001)
        val homeA = result.splits.find { it.homeId == "h1" }!!
        val homeB = result.splits.find { it.homeId == "h2" }!!

        // Home B pays only 100u / 250u * 2500 = 1000
        assertEquals(1000.0, homeB.amount, 0.01)
        // Home A pays 100u + 50u common = 1500
        assertEquals(1500.0, homeA.amount, 0.01)
    }
}

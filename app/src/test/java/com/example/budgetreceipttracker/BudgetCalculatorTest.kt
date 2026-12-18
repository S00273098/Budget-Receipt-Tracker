package com.example.budgetreceipttracker

import com.example.budgetreceipttracker.utils.BudgetCalculator
import org.junit.Assert.*
import org.junit.Test

class BudgetCalculatorTest {

    @Test
    fun balanceIsCalculatedCorrectly() {
        val result =
            BudgetCalculator.calculateBalance(500.0, 150.0)

        assertEquals(350.0, result, 0.001)
    }

    @Test
    fun balanceCanBeNegative() {
        val result =
            BudgetCalculator.calculateBalance(100.0, 150.0)

        assertEquals(-50.0, result, 0.001)
    }

    @Test
    fun remainingBudgetIsCalculatedCorrectly() {
        val result =
            BudgetCalculator.calculateRemainingBudget(
                500.0, 200.0
            )

        assertEquals(300.0, result, 0.001)
    }

    @Test
    fun budgetCanBeExceeded() {
        val result =
            BudgetCalculator.calculateRemainingBudget(
                100.0, 125.0
            )

        assertEquals(-25.0, result, 0.001)
    }

    @Test
    fun budgetPercentageIsCalculatedCorrectly() {
        val result =
            BudgetCalculator.calculateBudgetPercentage(
                100.0, 85.0
            )

        assertEquals(85.0, result, 0.001)
    }

    @Test
    fun zeroBudgetDoesNotCauseDivisionByZero() {
        val result =
            BudgetCalculator.calculateBudgetPercentage(
                0.0, 50.0
            )

        assertEquals(0.0, result, 0.001)
    }

    @Test
    fun savingsRateIsCalculatedCorrectly() {
        val result =
            BudgetCalculator.calculateSavingsRate(
                1000.0, 750.0
            )

        assertEquals(25.0, result, 0.001)
    }

    @Test
    fun zeroIncomeDoesNotCauseDivisionByZero() {
        val result =
            BudgetCalculator.calculateSavingsRate(
                0.0, 50.0
            )

        assertEquals(0.0, result, 0.001)
    }

    @Test
    fun spendingBelowThresholdProducesNoAlert() {
        assertEquals(
            0,
            BudgetCalculator.getBudgetAlertLevel(
                100.0, 79.0
            )
        )
    }

    @Test
    fun eightyPercentTriggersWarning() {
        assertEquals(
            80,
            BudgetCalculator.getBudgetAlertLevel(
                100.0, 80.0
            )
        )
    }

    @Test
    fun hundredPercentTriggersLimitAlert() {
        assertEquals(
            100,
            BudgetCalculator.getBudgetAlertLevel(
                100.0, 100.0
            )
        )
    }

    @Test
    fun exceededBudgetTriggersLimitAlert() {
        assertEquals(
            100,
            BudgetCalculator.getBudgetAlertLevel(
                100.0, 150.0
            )
        )
    }

    @Test
    fun positiveAmountIsValid() {
        assertTrue(
            BudgetCalculator.isValidAmount(25.50)
        )
    }

    @Test
    fun negativeAmountIsInvalid() {
        assertFalse(
            BudgetCalculator.isValidAmount(-10.0)
        )
    }

    @Test
    fun zeroAmountIsInvalid() {
        assertFalse(
            BudgetCalculator.isValidAmount(0.0)
        )
    }

    @Test
    fun infiniteAmountIsInvalid() {
        assertFalse(
            BudgetCalculator.isValidAmount(
                Double.POSITIVE_INFINITY
            )
        )
    }

    @Test
    fun nanAmountIsInvalid() {
        assertFalse(
            BudgetCalculator.isValidAmount(Double.NaN)
        )
    }
}
package com.example.budgetreceipttracker.utils

object BudgetCalculator {

    fun calculateBalance(
        income: Double,
        expenses: Double
    ): Double {
        return income - expenses
    }

    fun calculateRemainingBudget(
        budget: Double,
        expenses: Double
    ): Double {
        return budget - expenses
    }

    fun calculateBudgetPercentage(
        budget: Double,
        expenses: Double
    ): Double {
        if (budget <= 0.0) return 0.0

        return expenses / budget * 100.0
    }

    fun calculateSavingsRate(
        income: Double,
        expenses: Double
    ): Double {
        if (income <= 0.0) return 0.0

        return (income - expenses) / income * 100.0
    }

    fun getBudgetAlertLevel(
        budget: Double,
        expenses: Double
    ): Int {
        val percentage =
            calculateBudgetPercentage(budget, expenses)

        return when {
            percentage >= 100.0 -> 100
            percentage >= 80.0 -> 80
            else -> 0
        }
    }

    fun isValidAmount(amount: Double): Boolean {
        return amount.isFinite() && amount > 0.0
    }
}
package com.example.budgetreceipttracker.data.preferences

import android.content.Context

class BudgetPreferences(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "budget_preferences",
            Context.MODE_PRIVATE
        )

    fun getMonthlyBudget(): Double {
        return preferences
            .getString("monthly_budget", "0")
            ?.toDoubleOrNull() ?: 0.0
    }

    fun setMonthlyBudget(amount: Double) {
        preferences.edit()
            .putString("monthly_budget", amount.toString())
            .apply()
    }
}
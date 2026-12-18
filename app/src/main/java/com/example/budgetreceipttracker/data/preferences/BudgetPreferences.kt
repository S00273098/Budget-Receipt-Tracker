package com.example.budgetreceipttracker.data.preferences

import android.content.Context

class BudgetPreferences(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "budget_preferences",
            Context.MODE_PRIVATE
        )

    fun getBudgetAlertKey(): String {
        return preferences.getString(
            "budget_alert_key", ""
        ) ?: ""
    }

    fun setBudgetAlertKey(key: String) {
        preferences.edit()
            .putString("budget_alert_key", key)
            .apply()
    }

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

    fun getThemeMode(): String {
        return preferences.getString(
            "theme_mode", "SYSTEM"
        ) ?: "SYSTEM"
    }

    fun setThemeMode(mode: String) {
        preferences.edit()
            .putString("theme_mode", mode)
            .apply()
    }

    fun getShakeEnabled(): Boolean {
        return preferences.getBoolean(
            "shake_enabled", false
        )
    }

    fun setShakeEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean("shake_enabled", enabled)
            .apply()
    }

    fun getAutoLightEnabled(): Boolean {
        return preferences.getBoolean(
            "auto_light_enabled", false
        )
    }

    fun setAutoLightEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean("auto_light_enabled", enabled)
            .apply()
    }
}
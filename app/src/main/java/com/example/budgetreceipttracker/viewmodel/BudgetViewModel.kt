package com.example.budgetreceipttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgetreceipttracker.data.local.BudgetDatabase
import com.example.budgetreceipttracker.data.local.TransactionEntity
import com.example.budgetreceipttracker.data.repository.BudgetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.budgetreceipttracker.data.preferences.BudgetPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.budgetreceipttracker.utils.BudgetCalculator

class BudgetViewModel(application: Application) :
    AndroidViewModel(application) {

    private val budgetPreferences = BudgetPreferences(application)

    private val _monthlyBudget = MutableStateFlow(
        budgetPreferences.getMonthlyBudget()
    )

    val monthlyBudget = _monthlyBudget.asStateFlow()

    fun setMonthlyBudget(amount: Double) {
        if (!amount.isFinite() || amount < 0) return

        budgetPreferences.setMonthlyBudget(amount)
        _monthlyBudget.value = amount
    }

    private val repository = BudgetRepository(
        BudgetDatabase.getDatabase(application).transactionDao()
    )

    val transactions: StateFlow<List<TransactionEntity>> =
        repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalIncome: StateFlow<Double> =
        repository.totalIncome.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val totalExpenses: StateFlow<Double> =
        repository.totalExpenses.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val balance: StateFlow<Double> =
        combine(totalIncome, totalExpenses) { income, expenses ->
            BudgetCalculator.calculateBalance(income, expenses)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.insert(transaction)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.update(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    private val _themeMode = MutableStateFlow(
        budgetPreferences.getThemeMode()
    )

    val themeMode = _themeMode.asStateFlow()

    private val _shakeEnabled = MutableStateFlow(
        budgetPreferences.getShakeEnabled()
    )

    val shakeEnabled = _shakeEnabled.asStateFlow()

    private val _autoLightEnabled = MutableStateFlow(
        budgetPreferences.getAutoLightEnabled()
    )

    val autoLightEnabled = _autoLightEnabled.asStateFlow()

    private val _lightLevel = MutableStateFlow<Float?>(null)
    val lightLevel = _lightLevel.asStateFlow()

    private val _sensorDarkTheme = MutableStateFlow(false)
    val sensorDarkTheme = _sensorDarkTheme.asStateFlow()

    fun setThemeMode(mode: String) {
        budgetPreferences.setThemeMode(mode)
        _themeMode.value = mode
    }

    fun setShakeEnabled(enabled: Boolean) {
        budgetPreferences.setShakeEnabled(enabled)
        _shakeEnabled.value = enabled
    }

    fun setAutoLightEnabled(enabled: Boolean) {
        budgetPreferences.setAutoLightEnabled(enabled)
        _autoLightEnabled.value = enabled

        if (!enabled) {
            _lightLevel.value = null
        }
    }

    fun updateLightLevel(lux: Float) {
        _lightLevel.value = lux

        if (lux < 15f) {
            _sensorDarkTheme.value = true
        } else if (lux > 40f) {
            _sensorDarkTheme.value = false
        }
    }


    suspend fun getTransactionById(id: Int): TransactionEntity? {
        return repository.getTransactionById(id)
    }
}
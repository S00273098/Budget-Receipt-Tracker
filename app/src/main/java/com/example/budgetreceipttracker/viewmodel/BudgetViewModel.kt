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
            income - expenses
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

    suspend fun getTransactionById(id: Int): TransactionEntity? {
        return repository.getTransactionById(id)
    }
}
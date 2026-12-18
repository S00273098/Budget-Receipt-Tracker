package com.example.budgetreceipttracker.data.repository

import com.example.budgetreceipttracker.data.local.TransactionDao
import com.example.budgetreceipttracker.data.local.TransactionEntity

class BudgetRepository(
    private val transactionDao: TransactionDao
) {
    val allTransactions = transactionDao.getAllTransactions()

    val totalIncome = transactionDao.getTotalIncome()

    val totalExpenses = transactionDao.getTotalExpenses()

    suspend fun insert(transaction: TransactionEntity) {
        transactionDao.insert(transaction)
    }

    suspend fun update(transaction: TransactionEntity) {
        transactionDao.update(transaction)
    }

    suspend fun delete(transaction: TransactionEntity) {
        transactionDao.delete(transaction)
    }

    suspend fun getTransactionById(id: Int) =
        transactionDao.getTransactionById(id)
}
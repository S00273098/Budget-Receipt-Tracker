package com.example.budgetreceipttracker

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.budgetreceipttracker.data.local.BudgetDatabase
import com.example.budgetreceipttracker.data.local.TransactionDao
import com.example.budgetreceipttracker.data.local.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var database: BudgetDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setup() {
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            BudgetDatabase::class.java
        ).build()

        dao = database.transactionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun createExpense(): TransactionEntity {
        return TransactionEntity(
            title = "Groceries",
            amount = 35.50,
            category = "Food",
            type = "EXPENSE"
        )
    }

    @Test
    fun insertTransaction() = runBlocking {
        dao.insert(createExpense())

        val transactions =
            dao.getAllTransactions().first()

        assertEquals(1, transactions.size)
        assertEquals("Groceries", transactions[0].title)
        assertEquals(
            35.50,
            transactions[0].amount,
            0.001
        )
    }

    @Test
    fun readTransactionById() = runBlocking {
        dao.insert(createExpense())

        val inserted =
            dao.getAllTransactions().first().first()

        val result =
            dao.getTransactionById(inserted.id)

        assertNotNull(result)
        assertEquals("Groceries", result?.title)
    }

    @Test
    fun updateTransaction() = runBlocking {
        dao.insert(createExpense())

        val inserted =
            dao.getAllTransactions().first().first()

        dao.update(
            inserted.copy(
                title = "Weekly Shopping",
                amount = 50.0
            )
        )

        val updated =
            dao.getTransactionById(inserted.id)

        assertEquals(
            "Weekly Shopping",
            updated?.title
        )

        assertEquals(
            50.0,
            updated?.amount ?: 0.0,
            0.001
        )
    }

    @Test
    fun deleteTransaction() = runBlocking {
        dao.insert(createExpense())

        val inserted =
            dao.getAllTransactions().first().first()

        dao.delete(inserted)

        assertTrue(
            dao.getAllTransactions().first().isEmpty()
        )
    }

    @Test
    fun calculateTotalIncome() = runBlocking {
        dao.insert(
            TransactionEntity(
                title = "Salary",
                amount = 500.0,
                category = "Salary",
                type = "INCOME"
            )
        )

        dao.insert(
            TransactionEntity(
                title = "Gift",
                amount = 100.0,
                category = "Gift",
                type = "INCOME"
            )
        )

        dao.insert(createExpense())

        assertEquals(
            600.0,
            dao.getTotalIncome().first(),
            0.001
        )
    }

    @Test
    fun calculateTotalExpenses() = runBlocking {
        dao.insert(createExpense())

        dao.insert(
            TransactionEntity(
                title = "Bus",
                amount = 10.0,
                category = "Transport",
                type = "EXPENSE"
            )
        )

        assertEquals(
            45.50,
            dao.getTotalExpenses().first(),
            0.001
        )
    }

    @Test
    fun emptyDatabaseReturnsZeroTotals() = runBlocking {
        assertEquals(
            0.0,
            dao.getTotalIncome().first(),
            0.001
        )

        assertEquals(
            0.0,
            dao.getTotalExpenses().first(),
            0.001
        )
    }

    @Test
    fun receiptUriIsStoredCorrectly() = runBlocking {
        val receiptUri =
            "file:///test/receipt.jpg"

        dao.insert(
            createExpense().copy(
                receiptUri = receiptUri
            )
        )

        val result =
            dao.getAllTransactions().first().first()

        assertEquals(receiptUri, result.receiptUri)
    }

    @Test
    fun deleteAllTransactions() = runBlocking {
        dao.insert(createExpense())
        dao.insert(createExpense())

        dao.deleteAll()

        assertTrue(
            dao.getAllTransactions().first().isEmpty()
        )
    }
}
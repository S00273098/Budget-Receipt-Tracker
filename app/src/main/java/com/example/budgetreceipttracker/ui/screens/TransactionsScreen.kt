package com.example.budgetreceipttracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetreceipttracker.data.local.TransactionEntity
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun TransactionsScreen(
    viewModel: BudgetViewModel,
    onAddTransaction: () -> Unit,
    onEditTransaction: (Int) -> Unit
) {
    val transactions by
    viewModel.transactions.collectAsStateWithLifecycle()

    var filter by rememberSaveable {
        mutableStateOf("ALL")
    }

    val isLandscape =
        LocalConfiguration.current.orientation ==
                Configuration.ORIENTATION_LANDSCAPE

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var transactionToDelete by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    val filteredTransactions = transactions.filter {
        (filter == "ALL" || it.type == filter) &&
                (
                        it.title.contains(searchQuery, ignoreCase = true) ||
                                it.category.contains(searchQuery, ignoreCase = true)
                        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Transactions",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search transactions") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            listOf(
                "ALL" to "All",
                "INCOME" to "Income",
                "EXPENSE" to "Expenses"
            ).forEach { (value, label) ->
                FilterChip(
                    selected = filter == value,
                    onClick = { filter = value },
                    label = { Text(label) }
                )
            }

            if (isLandscape) {
                Spacer(Modifier.weight(1f))

                Button(onClick = onAddTransaction) {
                    Text("+ Add")
                }
            }
        }

        if (!isLandscape) {
            Button(
                onClick = onAddTransaction,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Add Transaction")
            }
        }


        Button(
            onClick = onAddTransaction,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Transaction")
        }

        if (filteredTransactions.isEmpty()) {
            Text("No transactions found.")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = filteredTransactions,
                key = { it.id }
            ) { transaction ->
                TransactionCard(
                    transaction = transaction,
                    onEdit = {
                        onEditTransaction(transaction.id)
                    },
                    onDelete = {
                        transactionToDelete = transaction
                    }
                )
            }
        }
    }

    transactionToDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = {
                transactionToDelete = null
            },
            title = {
                Text("Delete transaction?")
            },
            text = {
                Text(
                    "Are you sure you want to delete " +
                            "\"${transaction.title}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(transaction)
                        transactionToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        transactionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TransactionCard(
    transaction: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == "INCOME"

    val formattedAmount = String.format(
        Locale.ROOT,
        "€%.2f",
        transaction.amount
    )

    val formattedDate = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date(transaction.date))

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (isIncome)
                        "+$formattedAmount"
                    else
                        "-$formattedAmount",
                    color = if (isIncome)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = "${transaction.category} • $formattedDate",
                style = MaterialTheme.typography.bodySmall
            )

            if (transaction.note.isNotBlank()) {
                Text(transaction.note)
            }

            var showReceipt by remember {
                mutableStateOf(false)
            }

            transaction.receiptUri?.let { uri ->

                OutlinedButton(
                    onClick = {
                        showReceipt = !showReceipt
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (showReceipt)
                            "Hide Receipt"
                        else
                            "View Receipt"
                    )
                }

                if (showReceipt) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Saved receipt",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }

                TextButton(onClick = onDelete) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
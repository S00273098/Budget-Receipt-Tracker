package com.example.budgetreceipttracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: BudgetViewModel,
    onAddTransaction: () -> Unit,
    onViewTransactions: () -> Unit
) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val income by viewModel.totalIncome.collectAsStateWithLifecycle()
    val expenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Total Balance")

                    Text(
                        text = formatMoney(balance),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Income")
                        Text(
                            text = formatMoney(income),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Card(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Expenses")
                        Text(
                            text = formatMoney(expenses),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onAddTransaction,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Add Transaction")
            }
        }

        item {
            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text("No transactions yet.")
            }
        }

        items(
            items = transactions.take(5),
            key = { it.id }
        ) { transaction ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(transaction.title)
                        Text(
                            text = transaction.category,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        text = if (transaction.type == "INCOME")
                            "+${formatMoney(transaction.amount)}"
                        else
                            "-${formatMoney(transaction.amount)}"
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onViewTransactions,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View All Transactions")
            }
        }
    }
}

private fun formatMoney(amount: Double): String {
    return String.format(Locale.ROOT, "€%.2f", amount)
}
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
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import java.util.Calendar
import java.util.Locale
import com.example.budgetreceipttracker.utils.BudgetCalculator

@Composable
fun StatisticsScreen(viewModel: BudgetViewModel) {

    val transactions by
    viewModel.transactions.collectAsStateWithLifecycle()

    var period by rememberSaveable {
        mutableStateOf("All Time")
    }

    val startOfMonth = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val filteredTransactions = transactions.filter {
        period == "All Time" || it.date >= startOfMonth
    }

    val income = filteredTransactions
        .filter { it.type == "INCOME" }
        .sumOf { it.amount }

    val expenses = filteredTransactions
        .filter { it.type == "EXPENSE" }
        .sumOf { it.amount }

    val savingsRate = if (income > 0) {
        ((income - expenses) / income) * 100
    } else {
        0.0
    }

    val categoryTotals = filteredTransactions
        .filter { it.type == "EXPENSE" }
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
        .toList()
        .sortedByDescending { it.second }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Statistics",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All Time", "This Month").forEach { option ->
                    FilterChip(
                        selected = period == option,
                        onClick = { period = option },
                        label = { Text(option) }
                    )
                }
            }
        }

        item {
            StatisticCard("Total Income", statsMoney(income))
        }

        item {
            StatisticCard("Total Expenses", statsMoney(expenses))
        }

        item {
            StatisticCard(
                "Net Savings",
                statsMoney(income - expenses)
            )
        }

        item {
            StatisticCard(
                "Savings Rate",
                if (income > 0)
                    String.format(Locale.ROOT, "%.1f%%", savingsRate)
                else
                    "N/A"
            )
        }

        item {
            Text(
                "Spending by Category",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (categoryTotals.isEmpty()) {
            item {
                Text("No expenses recorded for this period.")
            }
        }

        items(categoryTotals) { (category, amount) ->

            val percentage = if (expenses > 0) {
                (amount / expenses).toFloat()
            } else {
                0f
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category)
                        Text(statsMoney(amount))
                    }

                    LinearProgressIndicator(
                        progress = { percentage.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        String.format(
                            Locale.ROOT,
                            "%.1f%% of expenses",
                            percentage * 100
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title)

            Text(
                value,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

private fun statsMoney(amount: Double): String {
    return String.format(Locale.ROOT, "€%.2f", amount)
}
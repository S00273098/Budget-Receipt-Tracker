package com.example.budgetreceipttracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import java.util.Calendar
import java.util.Locale
import com.example.budgetreceipttracker.utils.BudgetCalculator

@Composable
fun BudgetsScreen(viewModel: BudgetViewModel) {

    val transactions by
    viewModel.transactions.collectAsStateWithLifecycle()

    val monthlyBudget by
    viewModel.monthlyBudget.collectAsStateWithLifecycle()

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var budgetInput by rememberSaveable {
        mutableStateOf("")
    }

    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    val startOfMonth = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val monthlyExpenses = transactions
        .filter {
            it.type == "EXPENSE" && it.date >= startOfMonth
        }
        .sumOf { it.amount }

    val remaining = monthlyBudget - monthlyExpenses

    val progress = if (monthlyBudget > 0) {
        (monthlyExpenses / monthlyBudget).toFloat()
    } else {
        0f
    }

    val status = when {
        monthlyBudget <= 0 -> "No budget set"
        progress >= 1f -> "Budget limit reached"
        progress >= 0.8f -> "Approaching budget limit"
        else -> "Within budget"
    }

    val statusColor = if (progress >= 0.8f) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Budgets",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Monthly Budget")

                Text(
                    budgetMoney(monthlyBudget),
                    style = MaterialTheme.typography.headlineLarge
                )

                Button(
                    onClick = {
                        budgetInput = if (monthlyBudget > 0)
                            monthlyBudget.toString()
                        else
                            ""

                        showError = false
                        showDialog = true
                    }
                ) {
                    Text("Set Monthly Budget")
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Monthly Spending",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    "${budgetMoney(monthlyExpenses)} / " +
                            budgetMoney(monthlyBudget)
                )

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = statusColor
                )

                Text(
                    String.format(
                        Locale.ROOT,
                        "%.1f%% used",
                        progress * 100
                    )
                )

                Text(
                    status,
                    color = statusColor
                )
            }
        }

        if (monthlyBudget > 0) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        if (remaining >= 0)
                            "Remaining Budget"
                        else
                            "Over Budget"
                    )

                    Text(
                        budgetMoney(kotlin.math.abs(remaining)),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (remaining >= 0)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Text(
            "Your spending is calculated automatically from " +
                    "expenses recorded during the current month.",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text("Set Monthly Budget")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = {
                            budgetInput = it
                            showError = false
                        },
                        label = { Text("Budget amount (€)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        isError = showError
                    )

                    if (showError) {
                        Text(
                            "Enter a valid positive amount.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = budgetInput
                            .replace(',', '.')
                            .toDoubleOrNull()

                        if (
                            amount != null &&
                            amount.isFinite() &&
                            amount > 0
                        ) {
                            viewModel.setMonthlyBudget(amount)
                            showDialog = false
                        } else {
                            showError = true
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun budgetMoney(amount: Double): String {
    return String.format(Locale.ROOT, "€%.2f", amount)
}
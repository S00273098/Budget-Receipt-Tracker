package com.example.budgetreceipttracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.budgetreceipttracker.data.local.TransactionEntity
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.example.budgetreceipttracker.utils.BudgetCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    viewModel: BudgetViewModel,
    transactionId: Int? = null,
    onNavigateBack: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Other") }
    var type by rememberSaveable { mutableStateOf("EXPENSE") }
    var note by rememberSaveable { mutableStateOf("") }

    var formInitialized by rememberSaveable(transactionId) {
        mutableStateOf(false)
    }

    var receiptUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var showCamera by rememberSaveable {
        mutableStateOf(false)
    }

    var originalTransaction by remember {
        mutableStateOf<TransactionEntity?>(null)
    }

    var isLoading by remember {
        mutableStateOf(transactionId != null)
    }

    var categoryExpanded by remember { mutableStateOf(false) }
    var showError by rememberSaveable { mutableStateOf(false) }

    val categories = if (type == "INCOME") {
        listOf("Salary", "Gift", "Freelance", "Other")
    } else {
        listOf(
            "Food",
            "Transport",
            "Shopping",
            "Entertainment",
            "Bills",
            "Rent",
            "Health",
            "Education",
            "Other"
        )
    }

    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            val transaction =
                viewModel.getTransactionById(transactionId)

            originalTransaction = transaction

            if (!formInitialized) {
                transaction?.let {
                    title = it.title
                    amount = it.amount.toString()
                    category = it.category
                    type = it.type
                    note = it.note
                    receiptUri = it.receiptUri
                }
            }
        }

        formInitialized = true
        isLoading = false
    }

    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.padding(24.dp)
        )
        return
    }

    if (transactionId != null && originalTransaction == null) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Transaction not found.")

            Button(onClick = onNavigateBack) {
                Text("Go Back")
            }
        }
        return
    }

    if (showCamera) {
        ReceiptCameraScreen(
            onPhotoCaptured = { uri ->
                receiptUri = uri
                showCamera = false
            },
            onCancel = {
                showCamera = false
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (transactionId == null)
                "Add Transaction"
            else
                "Edit Transaction",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilterChip(
                selected = type == "EXPENSE",
                onClick = {
                    type = "EXPENSE"
                    category = "Other"
                },
                label = { Text("Expense") },
                modifier = Modifier.weight(1f)
            )

            FilterChip(
                selected = type == "INCOME",
                onClick = {
                    type = "INCOME"
                    category = "Other"
                },
                label = { Text("Income") },
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Receipt",
            style = MaterialTheme.typography.titleMedium
        )

        receiptUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Transaction receipt",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Fit
            )

            OutlinedButton(
                onClick = {
                    receiptUri = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Remove Receipt")
            }
        }

        OutlinedButton(
            onClick = {
                showCamera = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (receiptUri == null)
                    "Capture Receipt"
                else
                    "Retake Receipt"
            )
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount (€)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = {
                categoryExpanded = it
            }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = categoryExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = {
                    categoryExpanded = false
                }
            ) {
                categories.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item) },
                        onClick = {
                            category = item
                            categoryExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        if (showError) {
            Text(
                text = "Enter a title and a valid positive amount.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                val parsedAmount = amount
                    .replace(',', '.')
                    .toDoubleOrNull()

                if (
                    title.isBlank() ||
                    parsedAmount == null ||
                    !BudgetCalculator.isValidAmount(parsedAmount)
                ) {
                    showError = true
                } else {
                    showError = false

                    val transaction = TransactionEntity(
                        id = originalTransaction?.id ?: 0,
                        title = title.trim(),
                        amount = parsedAmount,
                        category = category,
                        type = type,
                        note = note.trim(),
                        date = originalTransaction?.date
                            ?: System.currentTimeMillis(),
                        receiptUri = receiptUri
                    )

                    if (transactionId == null) {
                        viewModel.addTransaction(transaction)
                    } else {
                        viewModel.updateTransaction(transaction)
                    }

                    onNavigateBack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (transactionId == null)
                    "Save Transaction"
                else
                    "Save Changes"
            )
        }

        OutlinedButton(
            onClick = onNavigateBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}
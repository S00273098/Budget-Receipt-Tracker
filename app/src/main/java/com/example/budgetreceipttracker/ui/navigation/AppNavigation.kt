package com.example.budgetreceipttracker.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.budgetreceipttracker.ui.screens.DashboardScreen
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel

@Composable
fun AppNavigation(
    budgetViewModel: BudgetViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val destinations = listOf(
        "dashboard" to "Home",
        "transactions" to "History",
        "budgets" to "Budgets",
        "statistics" to "Stats",
        "settings" to "Settings"
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEach { (route, label) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo("dashboard") {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(label.take(1))
                        },
                        label = {
                            Text(label)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = budgetViewModel,
                    onAddTransaction = {
                        navController.navigate("add_transaction")
                    },
                    onViewTransactions = {
                        navController.navigate("transactions")
                    }
                )
            }

            composable("transactions") {
                PlaceholderScreen("Transactions")
            }

            composable("add_transaction") {
                PlaceholderScreen("Add Transaction")
            }

            composable("budgets") {
                PlaceholderScreen("Budgets")
            }

            composable("statistics") {
                PlaceholderScreen("Statistics")
            }

            composable("settings") {
                PlaceholderScreen("Settings")
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}
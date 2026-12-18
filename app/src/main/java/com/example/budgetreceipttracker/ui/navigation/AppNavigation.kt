package com.example.budgetreceipttracker.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.example.budgetreceipttracker.ui.screens.DashboardScreen
import com.example.budgetreceipttracker.ui.screens.TransactionFormScreen
import com.example.budgetreceipttracker.ui.screens.TransactionsScreen
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import com.example.budgetreceipttracker.ui.screens.BudgetsScreen
import com.example.budgetreceipttracker.ui.screens.StatisticsScreen
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.budgetreceipttracker.sensors.SensorController
import com.example.budgetreceipttracker.ui.screens.SettingsScreen

@Composable
fun AppNavigation(
    budgetViewModel: BudgetViewModel = viewModel()
) {
    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val shakeEnabled by
    budgetViewModel.shakeEnabled.collectAsStateWithLifecycle()

    val autoLightEnabled by
    budgetViewModel.autoLightEnabled.collectAsStateWithLifecycle()

    val latestRoute by rememberUpdatedState(currentRoute)

    val sensorController = remember(context, navController, budgetViewModel) {
        SensorController(
            context = context,
            onShake = {
                if (latestRoute == "dashboard") {
                    navController.navigate("add_transaction") {
                        launchSingleTop = true
                    }
                }
            },
            onLightChanged = { lux ->
                budgetViewModel.updateLightLevel(lux)
            }
        )
    }

    DisposableEffect(
        lifecycleOwner,
        sensorController,
        shakeEnabled,
        autoLightEnabled
    ) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    sensorController.start(
                        shakeEnabled,
                        autoLightEnabled
                    )
                }

                Lifecycle.Event.ON_PAUSE -> {
                    sensorController.stop()
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensorController.stop()
        }
    }


    val destinations = listOf(
        "dashboard" to "Home",
        "transactions" to "History",
        "budgets" to "Budgets",
        "statistics" to "Stats",
        "settings" to "Settings"
    )

    Scaffold(
        bottomBar = {
            if (destinations.any { it.first == currentRoute }) {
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
                        navController.navigate("transactions") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("transactions") {
                TransactionsScreen(
                    viewModel = budgetViewModel,
                    onAddTransaction = {
                        navController.navigate("add_transaction")
                    },
                    onEditTransaction = { id ->
                        navController.navigate("edit_transaction/$id")
                    }
                )
            }

            composable("add_transaction") {
                TransactionFormScreen(
                    viewModel = budgetViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "edit_transaction/{transactionId}",
                arguments = listOf(
                    navArgument("transactionId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->
                val transactionId =
                    entry.arguments?.getInt("transactionId")

                TransactionFormScreen(
                    viewModel = budgetViewModel,
                    transactionId = transactionId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable("budgets") {
                BudgetsScreen(budgetViewModel)
            }

            composable("statistics") {
                StatisticsScreen(budgetViewModel)
            }

            composable("settings") {
                SettingsScreen(budgetViewModel)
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
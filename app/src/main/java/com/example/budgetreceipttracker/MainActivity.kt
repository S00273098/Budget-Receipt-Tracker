package com.example.budgetreceipttracker
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.budgetreceipttracker.ui.navigation.AppNavigation
import com.example.budgetreceipttracker.ui.theme.BudgetReceiptTrackerTheme
import com.example.budgetreceipttracker.viewmodel.BudgetViewModel
import com.example.budgetreceipttracker.workers.BudgetWorkScheduler

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        BudgetWorkScheduler.schedulePeriodicCheck(this)

        setContent {

            val budgetViewModel: BudgetViewModel = viewModel()

            val themeMode by budgetViewModel.themeMode
                .collectAsStateWithLifecycle()

            val autoLightEnabled by budgetViewModel.autoLightEnabled
                .collectAsStateWithLifecycle()

            val sensorDarkTheme by budgetViewModel.sensorDarkTheme
                .collectAsStateWithLifecycle()

            val lightLevel by budgetViewModel.lightLevel
                .collectAsStateWithLifecycle()

            val systemDarkTheme = isSystemInDarkTheme()

            val darkTheme = when {
                autoLightEnabled && lightLevel != null ->
                    sensorDarkTheme

                themeMode == "DARK" -> true

                themeMode == "LIGHT" -> false

                else -> systemDarkTheme
            }

            BudgetReceiptTrackerTheme(
                darkTheme = darkTheme
            ) {
                AppNavigation(
                    budgetViewModel = budgetViewModel
                )
            }
        }
    }
}
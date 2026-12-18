package com.example.budgetreceipttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.budgetreceipttracker.ui.navigation.AppNavigation
import com.example.budgetreceipttracker.ui.theme.BudgetReceiptTrackerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BudgetReceiptTrackerTheme {
                AppNavigation()
            }
        }
    }
}

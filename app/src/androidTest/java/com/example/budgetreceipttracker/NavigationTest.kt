package com.example.budgetreceipttracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<MainActivity>()

    @Test
    fun dashboardIsDisplayed() {
        composeRule
            .onNodeWithText("Total Balance")
            .assertIsDisplayed()
    }

    @Test
    fun navigateToHistory() {
        composeRule
            .onNodeWithText("History")
            .performClick()

        composeRule
            .onNodeWithText("Transactions")
            .assertIsDisplayed()
    }

    @Test
    fun navigateToSettings() {
        composeRule
            .onNodeWithText("Settings")
            .performClick()

        composeRule
            .onNodeWithText("Appearance")
            .assertIsDisplayed()
    }

    @Test
    fun navigateToAddTransaction() {
        composeRule
            .onNodeWithText(
                "Add Transaction",
                substring = true
            )
            .performClick()

        composeRule
            .onNodeWithText("Title")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Amount (€)")
            .assertIsDisplayed()
    }
}
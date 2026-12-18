package com.example.budgetreceipttracker.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.budgetreceipttracker.MainActivity
import com.example.budgetreceipttracker.data.local.BudgetDatabase
import com.example.budgetreceipttracker.data.preferences.BudgetPreferences
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.Locale
import com.example.budgetreceipttracker.utils.BudgetCalculator

class BudgetCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {

        val preferences =
            BudgetPreferences(applicationContext)

        val monthlyBudget =
            preferences.getMonthlyBudget()

        if (monthlyBudget <= 0) {
            return Result.success()
        }

        val calendar = Calendar.getInstance()

        val monthKey =
            "${calendar.get(Calendar.YEAR)}-" +
                    "${calendar.get(Calendar.MONTH) + 1}"

        calendar.apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startOfMonth = calendar.timeInMillis

        calendar.add(Calendar.MONTH, 1)

        val startOfNextMonth = calendar.timeInMillis

        val transactions = BudgetDatabase
            .getDatabase(applicationContext)
            .transactionDao()
            .getAllTransactions()
            .first()

        val monthlyExpenses = transactions
            .filter {
                it.type == "EXPENSE" &&
                        it.date >= startOfMonth &&
                        it.date < startOfNextMonth
            }
            .sumOf { it.amount }

        val percentage =
            BudgetCalculator.calculateBudgetPercentage(
                monthlyBudget,
                monthlyExpenses
            )

        val alertLevel =
            BudgetCalculator.getBudgetAlertLevel(
                monthlyBudget,
                monthlyExpenses
            )

        if (alertLevel == 0) {
            preferences.setBudgetAlertKey("")
            return Result.success()
        }

        val alertKey =
            "$monthKey:$monthlyBudget:$alertLevel"

        val manualCheck =
            inputData.getBoolean("manual_check", false)

        if (
            !manualCheck &&
            preferences.getBudgetAlertKey() == alertKey
        ) {
            return Result.success()
        }

        val title = if (alertLevel == 100) {
            "Monthly budget limit reached"
        } else {
            "Approaching your budget limit"
        }

        val message = String.format(
            Locale.ROOT,
            "You have spent €%.2f of your €%.2f budget (%.1f%%).",
            monthlyExpenses,
            monthlyBudget,
            percentage
        )

        if (sendNotification(title, message)) {
            preferences.setBudgetAlertKey(alertKey)
        }

        return Result.success()
    }

    private fun sendNotification(
        title: String,
        message: String
    ): Boolean {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val channelId = "budget_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Budget Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Warnings about monthly spending limits"
            }

            val manager = applicationContext
                .getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

            manager.createNotificationChannel(channel)
        }

        val intent = Intent(
            applicationContext,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            channelId
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager =
            NotificationManagerCompat.from(applicationContext)

        if (!manager.areNotificationsEnabled()) {
            return false
        }

        return try {
            manager.notify(1001, notification)
            true
        } catch (e: SecurityException) {
            false
        }
    }
}
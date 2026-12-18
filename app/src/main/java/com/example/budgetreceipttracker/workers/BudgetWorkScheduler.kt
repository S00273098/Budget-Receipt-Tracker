package com.example.budgetreceipttracker.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object BudgetWorkScheduler {

    fun schedulePeriodicCheck(context: Context) {

        val request =
            PeriodicWorkRequestBuilder<BudgetCheckWorker>(
                6,
                TimeUnit.HOURS
            ).build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "periodic_budget_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
    }

    fun checkNow(context: Context) {

        val request =
            OneTimeWorkRequestBuilder<BudgetCheckWorker>()
                .setInputData(
                    workDataOf("manual_check" to true)
                )
                .build()

        WorkManager.getInstance(context)
            .enqueue(request)
    }
}
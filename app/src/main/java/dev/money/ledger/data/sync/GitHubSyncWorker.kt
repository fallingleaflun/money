package dev.money.ledger.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.money.ledger.MoneyApplication
import java.util.concurrent.TimeUnit

class GitHubSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as MoneyApplication
        val config = app.container.syncSettingsRepository.readConfig()
        if (!config.isConfigured) return Result.success()
        return when (app.container.githubSyncService.syncNow()) {
            is SyncResult.Success -> Result.success()
            is SyncResult.Failed -> Result.retry()
        }
    }
}

object SyncScheduler {
    fun schedule(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<GitHubSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    private const val WORK_NAME = "money-github-periodic-sync"
}


// Runs a sync in the background so tasks converge even when the app is closed.
package com.gamenotif.app.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gamenotif.app.GameNotifApp

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as GameNotifApp
        return when (app.container.syncEngine.sync()) {
            is SyncResult.Success, SyncResult.NotConfigured -> Result.success()
            is SyncResult.Failure -> Result.retry()
        }
    }
}

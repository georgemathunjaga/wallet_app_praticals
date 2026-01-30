package com.example.mobile_wallet.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mobile_wallet.AppGraph
import com.example.mobile_wallet.data.local.SyncStatus
import com.example.mobile_wallet.data.remote.SendMoneyResponse

class SendMoneySyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        AppGraph.init(applicationContext)

        val id = inputData.getString(KEY_CLIENT_TRANSACTION_ID)
            ?: return Result.failure()

        val dao = AppGraph.database.localTransactionDao()
        val entity = dao.getById(id) ?: return Result.failure()

        val attempt = runAttemptCount + 1

        dao.updateStatus(
            id = id,
            status = SyncStatus.SYNCING,
            attemptCount = attempt,
            lastError = null
        )

        return try {
            val response = AppGraph.sendMoneyRepository.sendMoneyNow(entity)

            if (response.responseStatus == true) {
                dao.updateStatus(
                    id = id,
                    status = SyncStatus.SYNCED,
                    attemptCount = attempt,
                    lastError = null
                )
                Result.success()
            } else {
                val errorMsg = response.responseMessage ?: "Transaction declined"
                dao.updateStatus(
                    id = id,
                    status = SyncStatus.FAILED,
                    attemptCount = attempt,
                    lastError = errorMsg
                )
                // Business failure -> do not retry automatically
                Result.failure()
            }
        } catch (e: Exception) {
            val message = e.message ?: "Unknown error"

            dao.updateStatus(
                id = id,
                status = SyncStatus.FAILED,
                attemptCount = attempt,
                lastError = message
            )

            if (attempt < 5) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val KEY_CLIENT_TRANSACTION_ID = "clientTransactionId"
    }
}

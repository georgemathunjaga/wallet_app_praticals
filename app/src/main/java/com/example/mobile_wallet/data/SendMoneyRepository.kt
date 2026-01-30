package com.example.mobile_wallet.data

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.mobile_wallet.data.local.AppDatabase
import com.example.mobile_wallet.data.local.LocalTransactionEntity
import com.example.mobile_wallet.data.local.SyncStatus
import com.example.mobile_wallet.data.remote.SendMoneyRequest
import com.example.mobile_wallet.data.remote.SendMoneyResponse
import com.example.mobile_wallet.data.remote.TransactionApiService
import com.example.mobile_wallet.work.SendMoneySyncWorker
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import java.util.concurrent.TimeUnit

class SendMoneyRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val api: TransactionApiService
) {
    fun observeLocalTransactions(): Flow<List<LocalTransactionEntity>> =
        db.localTransactionDao().observeAll()

    suspend fun queueSendMoney(
        customerId: String,
        accountFrom: String,
        accountTo: String,
        amount: Double
    ): String {
        val clientTransactionId = UUID.randomUUID().toString()

        db.localTransactionDao().upsert(
            LocalTransactionEntity(
                clientTransactionId = clientTransactionId,
                customerId = customerId,
                accountFrom = accountFrom,
                accountTo = accountTo,
                amount = amount,
                createdAt = System.currentTimeMillis(),
                syncStatus = SyncStatus.QUEUED,
                attemptCount = 0,
                lastError = null
            )
        )

        enqueueSync(clientTransactionId)

        return clientTransactionId
    }

    fun enqueueSync(clientTransactionId: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SendMoneySyncWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .setInputData(workDataOf(SendMoneySyncWorker.KEY_CLIENT_TRANSACTION_ID to clientTransactionId))
            .addTag("send_money")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "send_money_$clientTransactionId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    suspend fun markQueuedForRetry(clientTransactionId: String) {
        val existing = db.localTransactionDao().getById(clientTransactionId) ?: return
        db.localTransactionDao().updateStatus(
            id = clientTransactionId,
            status = SyncStatus.QUEUED,
            attemptCount = existing.attemptCount,
            lastError = existing.lastError
        )
        enqueueSync(clientTransactionId)
    }

    suspend fun sendMoneyNow(entity: LocalTransactionEntity): SendMoneyResponse {
        return api.sendMoney(
            SendMoneyRequest(
                customerId = entity.customerId,
                accountFrom = entity.accountFrom,
                accountTo = entity.accountTo,
                amount = entity.amount
            )
        )
    }
}

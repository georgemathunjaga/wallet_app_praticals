package com.example.mobile_wallet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalTransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LocalTransactionEntity)

    @Query("SELECT * FROM local_transactions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LocalTransactionEntity>>

    @Query("SELECT * FROM local_transactions WHERE clientTransactionId = :id LIMIT 1")
    suspend fun getById(id: String): LocalTransactionEntity?

    @Query(
        "UPDATE local_transactions SET syncStatus = :status, attemptCount = :attemptCount, lastError = :lastError WHERE clientTransactionId = :id"
    )
    suspend fun updateStatus(
        id: String,
        status: SyncStatus,
        attemptCount: Int,
        lastError: String?
    )
}

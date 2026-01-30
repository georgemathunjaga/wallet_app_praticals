package com.example.mobile_wallet.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_transactions")
data class LocalTransactionEntity(
    @PrimaryKey
    val clientTransactionId: String,
    val customerId: String,
    val accountFrom: String,
    val accountTo: String,
    val amount: Double,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val attemptCount: Int,
    val lastError: String?
)

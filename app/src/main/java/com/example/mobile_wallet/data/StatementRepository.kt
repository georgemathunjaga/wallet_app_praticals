package com.example.mobile_wallet.data

import com.example.mobile_wallet.data.remote.LastTransactionsRequest
import com.example.mobile_wallet.data.remote.ServerTransactionDto
import com.example.mobile_wallet.data.remote.TransactionApiService

class StatementRepository(
    private val api: TransactionApiService
) {
    suspend fun fetchLast100Transactions(customerId: String): List<ServerTransactionDto> {
        return api.getLast100Transactions(LastTransactionsRequest(customerId = customerId))
    }
}

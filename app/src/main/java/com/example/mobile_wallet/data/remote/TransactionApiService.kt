package com.example.mobile_wallet.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface TransactionApiService {
    @POST("api/v1/transactions/send-money")
    suspend fun sendMoney(@Body body: SendMoneyRequest): SendMoneyResponse

    @POST("api/v1/transactions/last-100-transactions")
    suspend fun getLast100Transactions(@Body body: LastTransactionsRequest): List<ServerTransactionDto>

    @POST("api/v1/customers/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("api/v1/accounts/balance")
    suspend fun checkBalance(@Body body: BalanceRequest): BalanceResponse
}

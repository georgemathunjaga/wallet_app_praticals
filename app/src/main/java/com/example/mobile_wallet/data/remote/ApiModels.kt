package com.example.mobile_wallet.data.remote

import com.google.gson.annotations.SerializedName

data class SendMoneyRequest(
    val customerId: String,
    val accountFrom: String,
    val accountTo: String,
    val amount: Double
)

data class SendMoneyResponse(
    @SerializedName("response_status") val responseStatus: Boolean?,
    @SerializedName("response_message") val responseMessage: String?
)

data class LastTransactionsRequest(
    val customerId: String
)

data class ServerTransactionDto(
    val id: Long,
    val transactionId: String,
    val customerId: String,
    val accountNo: String,
    val amount: Double,
    val balance: Double,
    val transactionType: String,
    val debitOrCredit: String,
    val createdAt: Long
)

data class LoginRequest(
    val customerId: String,
    val pin: String
)

data class LoginResponse(
    val customerName: String,
    val customerId: String,
    val email: String,
    val accountNo: String,
    val balance: Double
)

data class BalanceRequest(
    val customerId: String
)

data class BalanceResponse(
    val balance: Double,
    val accountNo: String
)

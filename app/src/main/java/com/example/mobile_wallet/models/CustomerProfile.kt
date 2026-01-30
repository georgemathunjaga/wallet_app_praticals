package com.example.mobile_wallet.models

data class CustomerProfile(
    val id: String,
    val name: String,
    val email: String,
    val accountNo: String,
    val balance: Double
)

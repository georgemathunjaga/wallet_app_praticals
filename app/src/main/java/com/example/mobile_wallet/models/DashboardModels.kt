package com.example.mobile_wallet.models


/**
 * EXPLANATION: Data classes in Kotlin are special classes that hold data.
 * They automatically generate equals(), hashCode(), toString(), and copy() methods.
 *
 * These models represent the core data structures in our financial app.
 */

// Represents a user's account information
data class User(
    val name: String = "Michael Samuel",
    val cardNumber: String = "**** **** **** 1234",
    val expiryDate: String = "02/30"
)

// Represents the user's financial balance and spending
data class Balance(
    val currentBalance: Double = 978.85,
    val earning: Double = 1582.67,
    val spend: Double = 595.11,
    val available: Double = 987.56
)

// Represents a single transaction in the app
data class Transaction(
    val id: String,
    val name: String,
    val description: String,
    val amount: Double,
    val type: TransactionType,
    val timestamp: Long = System.currentTimeMillis()
)

// Enum to categorize transaction types
enum class TransactionType {
    PAYMENT_DUE,    // Unpaid bills
    PAYMENT_RECEIVED, // Money received
    PAYMENT_SENT    // Money sent
}

// Represents spending analytics by category
data class SpendingCategory(
    val name: String,
    val percentage: Float,
    val color: androidx.compose.ui.graphics.Color
)

// Represents daily spending statistics
data class DailyStatistic(
    val dayOfWeek: String,
    val amount: Double,
    val maxAmount: Double = 105.00 // For scaling the bar chart
)
package com.example.mobile_wallet.uiState

import com.example.mobile_wallet.models.Balance
import com.example.mobile_wallet.models.DailyStatistic
import com.example.mobile_wallet.models.SpendingCategory
import com.example.mobile_wallet.models.Transaction
import com.example.mobile_wallet.models.User


/**
 * EXPLANATION: In MVI (Model-View-Intent) architecture, we have a single state
 * object that represents the entire UI state. This makes state management predictable
 * and easy to debug.
 *
 * This is our "single source of truth" - the UI renders based only on this state.
 */

data class HomeUiState(
    // User information
    val user: User = User(),

    // Financial data
    val balance: Balance = Balance(),

    // Recent transactions list
    val recentTransactions: List<Transaction> = emptyList(),

    // Unpaid bills
    val unpaidBills: List<Transaction> = emptyList(),

    // Spending analytics
    val spendingCategories: List<SpendingCategory> = emptyList(),

    // Daily statistics for the week
    val dailyStatistics: List<DailyStatistic> = emptyList(),

    // Loading state
    val isLoading: Boolean = false,

    // Error message if any
    val errorMessage: String? = null
)

/**
 * EXPLANATION: Sealed classes are like enums but can hold data.
 * We use them to represent all possible user actions (Intents in MVI).
 * Each action the user can take is a separate class/object.
 */
sealed class HomeIntent {
    object LoadData : HomeIntent()
    object CheckBalance : HomeIntent()
    object SendMoney : HomeIntent()
    object ViewProfile : HomeIntent()
    object ViewStatement : HomeIntent()
    object ViewLocalTransactions : HomeIntent()
    object Logout : HomeIntent()
    data class PayBill(val transactionId: String) : HomeIntent()
}

/**
 * EXPLANATION: Side effects are one-time events that don't change the state
 * but need to happen (like showing a toast or navigating to another screen).
 */
sealed class HomeSideEffect {
    object NavigateToBalance : HomeSideEffect()
    object NavigateToSendMoney : HomeSideEffect()
    object NavigateToProfile : HomeSideEffect()
    object NavigateToStatement : HomeSideEffect()
    object NavigateToTransactions : HomeSideEffect()
    object NavigateToLogin : HomeSideEffect()
    data class ShowMessage(val message: String) : HomeSideEffect()
}
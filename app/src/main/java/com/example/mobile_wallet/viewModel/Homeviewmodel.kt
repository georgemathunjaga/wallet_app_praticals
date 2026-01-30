package com.example.mobile_wallet.viewModel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_wallet.models.DailyStatistic
import com.example.mobile_wallet.models.SpendingCategory
import com.example.mobile_wallet.models.Transaction
import com.example.mobile_wallet.models.TransactionType
import com.example.mobile_wallet.uiState.HomeIntent
import com.example.mobile_wallet.uiState.HomeSideEffect
import com.example.mobile_wallet.uiState.HomeUiState
import com.example.mobile_wallet.data.remote.ApiClient
import com.example.mobile_wallet.data.remote.BalanceRequest
import com.example.mobile_wallet.data.remote.LastTransactionsRequest
import com.example.mobile_wallet.data.remote.TransactionApiService
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


class HomeViewModel(
    private val api: TransactionApiService = ApiClient.transactionApi
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _sideEffects = Channel<HomeSideEffect>(Channel.BUFFERED)
    val sideEffects: Flow<HomeSideEffect> = _sideEffects.receiveAsFlow()

    private var currentCustomerId: String? = null

    fun loadData(customerId: String) {
        currentCustomerId = customerId
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Parallel fetch
                val balanceDeferred = async { api.checkBalance(BalanceRequest(customerId)) }
                val transactionsDeferred = async { api.getLast100Transactions(LastTransactionsRequest(customerId)) }

                val balanceResponse = balanceDeferred.await()
                val transactionsResponse = transactionsDeferred.await()

                val recentTransactions = transactionsResponse.take(5).map { dto ->
                    Transaction(
                        id = dto.id.toString(),
                        name = dto.transactionType,
                        description = "${dto.debitOrCredit} - ${dto.accountNo}",
                        amount = dto.amount,
                        type = if (dto.debitOrCredit.equals("Credit", true)) TransactionType.PAYMENT_RECEIVED else TransactionType.PAYMENT_SENT,
                        timestamp = dto.createdAt
                    )
                }

                _state.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        balance = currentState.balance.copy(
                            currentBalance = balanceResponse.balance,
                            // Earning/Spend/Available are not provided by API balance endpoint, keeping mocks or 0
                            available = balanceResponse.balance
                        ),
                        recentTransactions = recentTransactions,
                        // Keeping mocks for unpaid bills/stats as API doesn't support them yet
                        unpaidBills = getSampleUnpaidBills(),
                        spendingCategories = getSampleSpendingCategories(),
                        dailyStatistics = getSampleDailyStatistics()
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                _sideEffects.send(HomeSideEffect.ShowMessage("Failed to load data: ${e.message}"))
            }
        }
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadData -> currentCustomerId?.let { loadData(it) }
            is HomeIntent.CheckBalance -> currentCustomerId?.let { loadData(it) }
            is HomeIntent.SendMoney -> navigateToSendMoney()
            is HomeIntent.ViewProfile -> navigateToProfile()
            is HomeIntent.ViewStatement -> navigateToStatement()
            is HomeIntent.ViewLocalTransactions -> navigateToTransactions()
            is HomeIntent.Logout -> logout()
            is HomeIntent.PayBill -> payBill(intent.transactionId)
        }
    }

    private fun navigateToBalance() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.NavigateToBalance)
        }
    }

    private fun navigateToSendMoney() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.NavigateToSendMoney)
        }
    }

    private fun navigateToProfile() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.NavigateToProfile)
        }
    }

    private fun navigateToStatement() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.NavigateToStatement)
        }
    }

    private fun navigateToTransactions() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.NavigateToTransactions)
        }
    }

    private fun logout() {
        viewModelScope.launch {
            _sideEffects.send(HomeSideEffect.ShowMessage("Logged out successfully"))
            _sideEffects.send(HomeSideEffect.NavigateToLogin)
        }
    }

    private fun payBill(transactionId: String) {
        viewModelScope.launch {
            // Simulate payment processing
            _state.update { it.copy(isLoading = true) }
            kotlinx.coroutines.delay(1000)

            // Remove the bill from unpaid bills
            _state.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    unpaidBills = currentState.unpaidBills.filter { it.id != transactionId }
                )
            }

            _sideEffects.send(HomeSideEffect.ShowMessage("Payment successful!"))
        }
    }

    // Sample data generators (in real app, these would come from a repository/API)

    private fun getSampleTransactions(): List<Transaction> {
        return listOf(
            Transaction(
                id = "1",
                name = "Transaction One",
                description = "Payment via wallet can be done",
                amount = 125.0,
                type = TransactionType.PAYMENT_DUE
            ),
            Transaction(
                id = "2",
                name = "Top up",
                description = "Payment Received",
                amount = 95.0,
                type = TransactionType.PAYMENT_RECEIVED
            )
        )
    }

    private fun getSampleUnpaidBills(): List<Transaction> {
        return listOf(
            Transaction(
                id = "3",
                name = "Dribbble",
                description = "Waiting for payment",
                amount = 50.0,
                type = TransactionType.PAYMENT_DUE
            ),
            Transaction(
                id = "4",
                name = "Front Awesome",
                description = "Pending payment",
                amount = 75.0,
                type = TransactionType.PAYMENT_DUE
            )
        )
    }

    private fun getSampleSpendingCategories(): List<SpendingCategory> {
        return listOf(
            SpendingCategory("Bank", 30f, Color(0xFF4FC3F7)),
            SpendingCategory("Ecommers", 20f, Color(0xFFFFB74D)),
            SpendingCategory("Food", 38f, Color(0xFF9575CD))
        )
    }

    private fun getSampleDailyStatistics(): List<DailyStatistic> {
        return listOf(
            DailyStatistic("MON", 85.0),
            DailyStatistic("TUE", 90.0),
            DailyStatistic("WED", 95.0),
            DailyStatistic("THU", 105.0),
            DailyStatistic("FRI", 100.0),
            DailyStatistic("SAT", 80.0),
            DailyStatistic("SUN", 95.0)
        )
    }
}
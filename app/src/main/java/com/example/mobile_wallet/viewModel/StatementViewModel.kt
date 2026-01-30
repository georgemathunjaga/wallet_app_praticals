package com.example.mobile_wallet.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_wallet.AppGraph
import com.example.mobile_wallet.data.remote.ServerTransactionDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatementViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val fetchLast100Transactions: suspend (customerId: String) -> List<ServerTransactionDto> = { customerId ->
        AppGraph.statementRepository.fetchLast100Transactions(customerId)
    }
) : ViewModel() {

    data class UiState(
        val customerId: String = "",
        val isLoading: Boolean = false,
        val transactions: List<ServerTransactionDto> = emptyList(),
        val errorMessage: String? = null
    ) {
        val totalAmount: Double
            get() = transactions.sumOf { tx ->
                val sign = if (tx.debitOrCredit.equals("Credit", ignoreCase = true)) 1 else -1
                sign * tx.amount
            }
    }

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun load(customerId: String) {
        if (customerId.isBlank()) return

        if (_uiState.value.customerId == customerId && _uiState.value.transactions.isNotEmpty()) return

        savedStateHandle[KEY_CUSTOMER_ID] = customerId

        viewModelScope.launch {
            _uiState.update { it.copy(customerId = customerId, isLoading = true, errorMessage = null) }
            try {
                val items = fetchLast100Transactions(customerId)
                _uiState.update { it.copy(isLoading = false, transactions = items, errorMessage = null) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load statement"
                    )
                }
            }
        }
    }

    companion object {
        private const val KEY_CUSTOMER_ID = "customerId"
    }
}

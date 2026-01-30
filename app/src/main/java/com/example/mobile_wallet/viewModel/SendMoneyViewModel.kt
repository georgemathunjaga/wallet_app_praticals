package com.example.mobile_wallet.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_wallet.AppGraph
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SendMoneyViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val queueSendMoney: suspend (
        customerId: String,
        accountFrom: String,
        accountTo: String,
        amount: Double
    ) -> Unit = { customerId, accountFrom, accountTo, amount ->
        AppGraph.sendMoneyRepository.queueSendMoney(
            customerId = customerId,
            accountFrom = accountFrom,
            accountTo = accountTo,
            amount = amount
        )
    }
) : ViewModel() {

    data class UiState(
        val customerId: String = "",
        val accountTo: String = "",
        val amount: String = "",
        val isSending: Boolean = false
    )

    sealed class Event {
        data class ShowMessage(val message: String) : Event()
        object QueuedForSync : Event()
    }

    private val _uiState = MutableStateFlow(
        UiState(
            customerId = savedStateHandle[KEY_CUSTOMER_ID] ?: "",
            accountTo = savedStateHandle[KEY_ACCOUNT_TO] ?: "",
            amount = savedStateHandle[KEY_AMOUNT] ?: ""
        )
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events: Flow<Event> = _events.receiveAsFlow()

    fun setCustomerId(customerId: String) {
        savedStateHandle[KEY_CUSTOMER_ID] = customerId
        _uiState.update { it.copy(customerId = customerId) }
    }

    fun onAccountToChanged(value: String) {
        savedStateHandle[KEY_ACCOUNT_TO] = value
        _uiState.update { it.copy(accountTo = value) }
    }

    fun onAmountChanged(value: String) {
        savedStateHandle[KEY_AMOUNT] = value
        _uiState.update { it.copy(amount = value) }
    }

    fun send() {
        val state = _uiState.value
        if (state.isSending) return

        val trimmedAccountTo = state.accountTo.trim()
        val parsedAmount = state.amount.trim().toDoubleOrNull()

        if (trimmedAccountTo.isBlank()) {
            viewModelScope.launch { _events.send(Event.ShowMessage("Account To is required")) }
            return
        }

        if (parsedAmount == null || parsedAmount <= 0) {
            viewModelScope.launch { _events.send(Event.ShowMessage("Amount must be greater than 0")) }
            return
        }

        val customerId = state.customerId
        if (customerId.isBlank()) {
            viewModelScope.launch { _events.send(Event.ShowMessage("Missing customer ID")) }
            return
        }

        val accountFrom = if (customerId.startsWith("CUST")) {
            "ACT" + customerId.removePrefix("CUST")
        } else {
            "ACT$customerId"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }
            try {
                queueSendMoney(
                    customerId,
                    accountFrom,
                    trimmedAccountTo,
                    parsedAmount
                )

                savedStateHandle[KEY_ACCOUNT_TO] = ""
                savedStateHandle[KEY_AMOUNT] = ""
                _uiState.update { it.copy(accountTo = "", amount = "") }

                _events.send(Event.QueuedForSync)
            } catch (e: Exception) {
                _events.send(Event.ShowMessage(e.message ?: "Failed to queue transaction"))
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    companion object {
        private const val KEY_CUSTOMER_ID = "customerId"
        private const val KEY_ACCOUNT_TO = "accountTo"
        private const val KEY_AMOUNT = "amount"
    }
}

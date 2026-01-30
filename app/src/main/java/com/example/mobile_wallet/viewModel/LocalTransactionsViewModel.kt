package com.example.mobile_wallet.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_wallet.AppGraph
import com.example.mobile_wallet.data.local.LocalTransactionEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LocalTransactionsViewModel : ViewModel() {

    private val repository = AppGraph.sendMoneyRepository

    val localTransactions: StateFlow<List<LocalTransactionEntity>> = repository
        .observeLocalTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun retry(clientTransactionId: String) {
        viewModelScope.launch {
            repository.markQueuedForRetry(clientTransactionId)
        }
    }

    fun syncNow(clientTransactionId: String) {
        repository.enqueueSync(clientTransactionId)
    }

    fun syncAllPending() {
        val items = localTransactions.value
        items
            .filter { it.syncStatus != com.example.mobile_wallet.data.local.SyncStatus.SYNCED }
            .forEach { repository.enqueueSync(it.clientTransactionId) }
    }
}

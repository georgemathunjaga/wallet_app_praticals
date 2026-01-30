package com.example.mobile_wallet.viewModel

import androidx.lifecycle.SavedStateHandle
import com.example.mobile_wallet.MainDispatcherRule
import com.example.mobile_wallet.data.remote.ServerTransactionDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatementViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `load sets transactions and computes total`() = runTest {
        val handle = SavedStateHandle()
        val transactions = listOf(
            ServerTransactionDto(
                id = 1,
                transactionId = "TRN1",
                customerId = "CUST1001",
                accountNo = "ACT1001",
                amount = 100.0,
                balance = 900.0,
                transactionType = "FT",
                debitOrCredit = "Debit",
                createdAt = 1L
            ),
            ServerTransactionDto(
                id = 2,
                transactionId = "TRN2",
                customerId = "CUST1001",
                accountNo = "ACT1001",
                amount = 40.0,
                balance = 940.0,
                transactionType = "FT",
                debitOrCredit = "Credit",
                createdAt = 2L
            )
        )

        val viewModel = StatementViewModel(
            savedStateHandle = handle,
            fetchLast100Transactions = { transactions }
        )

        viewModel.load("CUST1001")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.transactions.size)
        assertNull(state.errorMessage)

        // Total = +40 (credit) -100 (debit) = -60
        assertEquals(-60.0, state.totalAmount, 0.0001)
    }

    @Test
    fun `load sets error message on failure`() = runTest {
        val handle = SavedStateHandle()
        val viewModel = StatementViewModel(
            savedStateHandle = handle,
            fetchLast100Transactions = { throw IllegalStateException("Boom") }
        )

        viewModel.load("CUST1001")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Boom", state.errorMessage)
        assertEquals(0, state.transactions.size)
    }
}

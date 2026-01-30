package com.example.mobile_wallet.viewModel

import androidx.lifecycle.SavedStateHandle
import com.example.mobile_wallet.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SendMoneyViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `send shows validation error when accountTo is blank`() = runTest {
        val handle = SavedStateHandle()
        val viewModel = SendMoneyViewModel(
            savedStateHandle = handle,
            queueSendMoney = { _, _, _, _ ->
                throw AssertionError("queueSendMoney should not be called for invalid input")
            }
        )

        viewModel.setCustomerId("CUST1001")
        viewModel.onAmountChanged("10")
        viewModel.onAccountToChanged(" ")

        viewModel.send()
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is SendMoneyViewModel.Event.ShowMessage)
        assertEquals(
            "Account To is required",
            (event as SendMoneyViewModel.Event.ShowMessage).message
        )
    }

    @Test
    fun `send queues money and emits queued event`() = runTest {
        val handle = SavedStateHandle()

        var capturedCustomerId: String? = null
        var capturedAccountFrom: String? = null
        var capturedAccountTo: String? = null
        var capturedAmount: Double? = null

        val viewModel = SendMoneyViewModel(
            savedStateHandle = handle,
            queueSendMoney = { customerId, accountFrom, accountTo, amount ->
                capturedCustomerId = customerId
                capturedAccountFrom = accountFrom
                capturedAccountTo = accountTo
                capturedAmount = amount
            }
        )

        viewModel.setCustomerId("CUST1001")
        viewModel.onAccountToChanged("ACT1002")
        viewModel.onAmountChanged("50")

        viewModel.send()
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is SendMoneyViewModel.Event.QueuedForSync)

        assertEquals("CUST1001", capturedCustomerId)
        assertEquals("ACT1001", capturedAccountFrom)
        assertEquals("ACT1002", capturedAccountTo)
        assertEquals(50.0, capturedAmount)

        assertEquals("", viewModel.uiState.value.accountTo)
        assertEquals("", viewModel.uiState.value.amount)
    }
}

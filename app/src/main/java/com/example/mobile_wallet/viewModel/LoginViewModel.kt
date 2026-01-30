package com.example.mobile_wallet.viewModel

import LoginEvent
import LoginUiState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_wallet.models.CustomerProfile
import com.example.mobile_wallet.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.CustomerIdChanged -> {
                _uiState.update { it.copy(customerId = event.value) }
            }

            is LoginEvent.PinChanged -> {
                _uiState.update { it.copy(pin = event.value) }
            }

            LoginEvent.LoginClicked -> {
                login()
            }
        }
    }

    private fun login() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val profile = authRepository.login(
                    customerId = _uiState.value.customerId,
                    pin = _uiState.value.pin
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        isLoggedIn = true,
                        customerName = profile.name
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Invalid customer ID or PIN" // Should check e.message for 401/404
                    )
                }
            }
        }
    }
}

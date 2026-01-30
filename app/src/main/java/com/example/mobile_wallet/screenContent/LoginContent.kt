package com.example.mobile_wallet.screenContent

import LoginEvent
import LoginUiState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobile_wallet.widgets.PrimaryButton
import com.example.mobile_wallet.widgets.StyledTextField
import com.yourapp.ui.theme.Background
import com.yourapp.ui.theme.TextPrimary
import com.yourapp.ui.theme.TextSecondary

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEvent: (LoginEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Sign In",
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Enter your credentials to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StyledTextField(
                        value = uiState.customerId,
                        placeholder = "Customer ID",
                        enabled = !uiState.isLoading,
                        onValueChange = {
                            onEvent(LoginEvent.CustomerIdChanged(it))
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    StyledTextField(
                        value = uiState.pin,
                        placeholder = "PIN",
                        isPassword = true,
                        enabled = !uiState.isLoading,
                        onValueChange = {
                            onEvent(LoginEvent.PinChanged(it))
                        }
                    )

                    Spacer(Modifier.height(20.dp))

                    PrimaryButton(
                        text = "Sign In",
                        loading = uiState.isLoading,
                        onClick = {
                            onEvent(LoginEvent.LoginClicked)
                        }
                    )
                }
            }
        }
    }
}

package com.example.mobile_wallet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_wallet.models.TransactionType
import com.example.mobile_wallet.uiState.HomeIntent
import com.example.mobile_wallet.viewModel.HomeViewModel
import com.example.mobile_wallet.widgets.BalanceCard
import com.example.mobile_wallet.widgets.ServiceButton
import com.example.mobile_wallet.widgets.TransactionItem
import com.yourapp.ui.theme.BackgroundGray
import com.yourapp.ui.theme.CardBlue
import com.yourapp.ui.theme.TextPrimary
import com.yourapp.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenLeftPanelPreview(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {

    val state by viewModel.state.collectAsState()

    // EXPLANATION: Scaffold provides the basic Material Design structure
    // It handles app bar, bottom bar, floating action button automatically
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Hello",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = state.user.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                },
                actions = {
                    // Search icon
                    IconButton(onClick = { /* Search action */ }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextPrimary
                        )
                    }
                    // Notifications icon
                    IconButton(onClick = { /* Notifications action */ }) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundGray
                )
            )
        },
        bottomBar = {
            // Bottom navigation bar
            NavigationBar(
                containerColor = Color.White,
                modifier = Modifier.height(70.dp)
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    selected = true,
                    onClick = { /* Already on home */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    selected = false,
                    onClick = { viewModel.handleIntent(HomeIntent.ViewStatement) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Bills") },
                    selected = false,
                    onClick = { /* Navigate to bills */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    selected = false,
                    onClick = { /* Navigate to favorites */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    selected = false,
                    onClick = { viewModel.handleIntent(HomeIntent.ViewProfile) }
                )
            }
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        // EXPLANATION: Column with verticalScroll allows scrolling content
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Balance Card
            BalanceCard(
                userName = state.user.name,
                balance = state.balance.currentBalance,
                cardNumber = state.user.cardNumber,
                expiryDate = state.user.expiryDate
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Service buttons section
            Text(
                text = "Service",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // EXPLANATION: Row with horizontal arrangement spreads items evenly
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ServiceButton(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "Wallet",
                    backgroundColor = Color(0xFF4CAF50),
                    onClick = { viewModel.handleIntent(HomeIntent.CheckBalance) }
                )

                ServiceButton(
                    icon = Icons.Default.SwapHoriz,
                    label = "Transfer",
                    backgroundColor = Color(0xFFFF9800),
                    onClick = { viewModel.handleIntent(HomeIntent.SendMoney) }
                )

                ServiceButton(
                    icon = Icons.Default.CreditCard,
                    label = "Pay",
                    backgroundColor = Color(0xFF9C27B0),
                    onClick = { /* Pay action */ }
                )

                ServiceButton(
                    icon = Icons.Default.PhoneAndroid,
                    label = "Topup",
                    backgroundColor = Color(0xFF2196F3),
                    onClick = { /* Topup action */ }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recent Transactions section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transaction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                TextButton(
                    onClick = { viewModel.handleIntent(HomeIntent.ViewLocalTransactions) }
                ) {
                    Text("See All", color = CardBlue)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // EXPLANATION: Card wraps the transactions list
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // EXPLANATION: forEach loops through the list and creates a TransactionItem for each
                    state.recentTransactions.forEach { transaction ->
                        TransactionItem(
                            icon = when (transaction.type) {
                                TransactionType.PAYMENT_DUE -> Icons.Default.ShoppingBag
                                TransactionType.PAYMENT_RECEIVED -> Icons.Default.TrendingUp
                                TransactionType.PAYMENT_SENT -> Icons.Default.TrendingDown
                            },
                            name = transaction.name,
                            description = transaction.description,
                            amount = transaction.amount,
                            isPositive = transaction.type == TransactionType.PAYMENT_RECEIVED
                        )

                        // Add divider between items (but not after the last one)
                        if (transaction != state.recentTransactions.last()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Loading indicator
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CardBlue)
            }
        }
    }
}
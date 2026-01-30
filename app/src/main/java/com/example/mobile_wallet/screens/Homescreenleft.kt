package com.example.mobile_wallet.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.savedstate.SavedStateRegistryOwner
import com.example.mobile_wallet.data.local.LocalTransactionEntity
import com.example.mobile_wallet.data.local.SyncStatus
import com.example.mobile_wallet.models.TransactionType
import com.example.mobile_wallet.uiState.HomeIntent
import com.example.mobile_wallet.viewModel.HomeViewModel
import com.example.mobile_wallet.viewModel.LocalTransactionsViewModel
import com.example.mobile_wallet.viewModel.MobileWalletViewModelFactory
import com.example.mobile_wallet.viewModel.SendMoneyViewModel
import com.example.mobile_wallet.viewModel.StatementViewModel
import com.example.mobile_wallet.widgets.BalanceCard
import com.example.mobile_wallet.widgets.ServiceButton
import com.example.mobile_wallet.widgets.TransactionItem
import com.example.mobile_wallet.widgets.StyledTextField
import com.yourapp.ui.theme.BackgroundGray
import com.yourapp.ui.theme.CardBlue
import com.yourapp.ui.theme.TextPrimary
import com.yourapp.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * EXPLANATION: This is the main left panel of the app showing:
 * - Welcome header
 * - Balance card
 * - Service buttons (Wallet, Transfer, Pay, Topup)
 * - Recent transactions
 *
 * The @Composable annotation means this function describes UI.
 * It "observes" the ViewModel's state and automatically recomposes when state changes.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenLeftPanel(
    viewModel: HomeViewModel,
    customerName: String,
    customerId: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {

    // EXPLANATION: collectAsState() converts Flow/StateFlow to Compose State
    // When the state changes, this composable automatically recomposes (re-renders)
    val state by viewModel.state.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val viewModelStoreOwner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val savedStateOwner = viewModelStoreOwner as SavedStateRegistryOwner
    val factory = remember(viewModelStoreOwner) { MobileWalletViewModelFactory(savedStateOwner) }

    val sendMoneyViewModel: SendMoneyViewModel = viewModel(viewModelStoreOwner = viewModelStoreOwner, factory = factory)
    val localTransactionsViewModel: LocalTransactionsViewModel = viewModel()
    val statementViewModel: StatementViewModel = viewModel(viewModelStoreOwner = viewModelStoreOwner, factory = factory)

    val localTransactions by localTransactionsViewModel.localTransactions.collectAsState()

    val displayName = customerName.ifBlank { state.user.name }
    var selectedSection by rememberSaveable { mutableStateOf(HomeSection.Home) }
    var statementMode by rememberSaveable { mutableStateOf(StatementMode.Statement) }

    LaunchedEffect(customerId) {
        sendMoneyViewModel.setCustomerId(customerId)
        viewModel.loadData(customerId)
    }

    LaunchedEffect(Unit) {
        sendMoneyViewModel.events.collect { event ->
            when (event) {
                is SendMoneyViewModel.Event.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                SendMoneyViewModel.Event.QueuedForSync -> {
                    snackbarHostState.showSnackbar("Queued for sync")
                    selectedSection = HomeSection.Home
                }
            }
        }
    }

    // EXPLANATION: Scaffold provides the basic Material Design structure
    // It handles app bar, bottom bar, floating action button automatically
    Scaffold(
        Modifier.background(color = Color.White),
        contentColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "welcome $displayName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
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

                    TextButton(
                        onClick = {
                            viewModel.handleIntent(HomeIntent.Logout)
                            onLogout()
                        }
                    ) {
                        Text("Logout", color = TextPrimary)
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
                    label = { Text("Home") },
                    selected = selectedSection == HomeSection.Home,
                    onClick = { selectedSection = HomeSection.Home }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Balance") },
                    label = { Text("Balance") },
                    selected = selectedSection == HomeSection.Balance,
                    onClick = {
                        selectedSection = HomeSection.Balance
                        viewModel.handleIntent(HomeIntent.CheckBalance)
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.SwapHoriz, contentDescription = "Send") },
                    label = { Text("Send") },
                    selected = selectedSection == HomeSection.Send,
                    onClick = {
                        selectedSection = HomeSection.Send
                        viewModel.handleIntent(HomeIntent.SendMoney)
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Statement") },
                    label = { Text("Statement") },
                    selected = selectedSection == HomeSection.Statement,
                    onClick = {
                        selectedSection = HomeSection.Statement
                        statementMode = StatementMode.Statement
                        viewModel.handleIntent(HomeIntent.ViewStatement)
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    selected = selectedSection == HomeSection.Profile,
                    onClick = {
                        selectedSection = HomeSection.Profile
                        viewModel.handleIntent(HomeIntent.ViewProfile)
                    }
                )
            }
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        when (selectedSection) {
            HomeSection.Home -> {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    if (localTransactions.any { it.syncStatus != SyncStatus.SYNCED }) {
                        val queuedCount = localTransactions.count { it.syncStatus == SyncStatus.QUEUED }
                        val syncingCount = localTransactions.count { it.syncStatus == SyncStatus.SYNCING }
                        val failedCount = localTransactions.count { it.syncStatus == SyncStatus.FAILED }

                        SyncBanner(
                            queuedCount = queuedCount,
                            syncingCount = syncingCount,
                            failedCount = failedCount,
                            onSyncNow = {
                                localTransactionsViewModel.syncAllPending()
                                coroutineScope.launch { snackbarHostState.showSnackbar("Sync enqueued") }
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    BalanceCard(
                        userName = displayName,
                        balance = state.balance.currentBalance,
                        cardNumber = state.user.cardNumber,
                        expiryDate = state.user.expiryDate
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ServiceButton(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = "Check Balance",
                            backgroundColor = Color(0xFF4CAF50),
                            onClick = {
                                selectedSection = HomeSection.Balance
                                viewModel.handleIntent(HomeIntent.CheckBalance)
                            }
                        )

                        ServiceButton(
                            icon = Icons.Default.SwapHoriz,
                            label = "Send Money",
                            backgroundColor = Color(0xFFFF9800),
                            onClick = {
                                selectedSection = HomeSection.Send
                                viewModel.handleIntent(HomeIntent.SendMoney)
                            }
                        )

                        ServiceButton(
                            icon = Icons.Default.Person,
                            label = "View Profile",
                            backgroundColor = Color(0xFF9C27B0),
                            onClick = {
                                selectedSection = HomeSection.Profile
                                viewModel.handleIntent(HomeIntent.ViewProfile)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ServiceButton(
                            icon = Icons.Default.Receipt,
                            label = "View Statement",
                            backgroundColor = Color(0xFF2196F3),
                            onClick = {
                                selectedSection = HomeSection.Statement
                                statementMode = StatementMode.Statement
                                viewModel.handleIntent(HomeIntent.ViewStatement)
                            }
                        )

                        ServiceButton(
                            icon = Icons.Default.History,
                            label = "View Local Transactions",
                            backgroundColor = Color(0xFF607D8B),
                            onClick = {
                                selectedSection = HomeSection.Statement
                                statementMode = StatementMode.LocalTransactions
                                viewModel.handleIntent(HomeIntent.ViewLocalTransactions)
                            }
                        )

                        ServiceButton(
                            icon = Icons.Default.Home,
                            label = "Logout",
                            backgroundColor = Color(0xFFE53935),
                            onClick = {
                                viewModel.handleIntent(HomeIntent.Logout)
                                onLogout()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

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
                            onClick = {
                                selectedSection = HomeSection.Statement
                                statementMode = StatementMode.LocalTransactions
                                viewModel.handleIntent(HomeIntent.ViewLocalTransactions)
                            }
                        ) {
                            Text("See All", color = CardBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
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

                            if (transaction != state.recentTransactions.last()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = Color.LightGray.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            HomeSection.Balance -> {
                BalanceSection(
                    state = state,
                    displayName = displayName,
                    modifier = modifier.padding(paddingValues)
                )
            }

            HomeSection.Send -> {
                SendMoneySection(
                    viewModel = sendMoneyViewModel,
                    modifier = modifier.padding(paddingValues)
                )
            }

            HomeSection.Statement -> {
                StatementSection(
                    state = state,
                    mode = statementMode,
                    customerId = customerId,
                    statementViewModel = statementViewModel,
                    localTransactionsViewModel = localTransactionsViewModel,
                    onMessage = { message ->
                        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                    },
                    modifier = modifier.padding(paddingValues)
                )
            }

            HomeSection.Profile -> {
                ProfileSection(
                    displayName = displayName,
                    cardNumber = state.user.cardNumber,
                    expiryDate = state.user.expiryDate,
                    onLogout = {
                        viewModel.handleIntent(HomeIntent.Logout)
                        onLogout()
                    },
                    modifier = modifier.padding(paddingValues)
                )
            }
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

private enum class HomeSection {
    Home,
    Balance,
    Send,
    Statement,
    Profile
}

private enum class StatementMode {
    Statement,
    LocalTransactions
}

@Composable
private fun SyncBanner(
    queuedCount: Int,
    syncingCount: Int,
    failedCount: Int,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sync status",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Queued: $queuedCount • Syncing: $syncingCount • Failed: $failedCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            TextButton(onClick = onSyncNow) {
                Text("Sync now", color = CardBlue)
            }
        }
    }
}

@Composable
private fun BalanceSection(
    state: com.example.mobile_wallet.uiState.HomeUiState,
    displayName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        BalanceCard(
            userName = displayName,
            balance = state.balance.currentBalance,
            cardNumber = state.user.cardNumber,
            expiryDate = state.user.expiryDate
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Balance Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Earning", color = TextSecondary)
                    Text("$%.2f".format(state.balance.earning), color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Spend", color = TextSecondary)
                    Text("$%.2f".format(state.balance.spend), color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Available", color = TextSecondary)
                    Text("$%.2f".format(state.balance.available), color = TextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SendMoneySection(
    viewModel: SendMoneyViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Send Money",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))
                StyledTextField(
                    value = uiState.accountTo,
                    placeholder = "Account To",
                    enabled = !uiState.isSending,
                    onValueChange = viewModel::onAccountToChanged
                )

                Spacer(modifier = Modifier.height(12.dp))

                StyledTextField(
                    value = uiState.amount,
                    placeholder = "Amount",
                    enabled = !uiState.isSending,
                    onValueChange = viewModel::onAmountChanged
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.send() },
                    enabled = !uiState.isSending,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (uiState.isSending) "Sending..." else "Send")
                }
            }
        }
    }
}

@Composable
private fun LocalTransactionItem(
    transaction: LocalTransactionEntity,
    onRetry: (String) -> Unit,
    onSyncNow: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateTime = remember(transaction.createdAt) {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        formatter.format(Date(transaction.createdAt))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "To: ${transaction.accountTo}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            Text(
                text = "${transaction.syncStatus} • $dateTime • attempts ${transaction.attemptCount}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (transaction.syncStatus == SyncStatus.FAILED && !transaction.lastError.isNullOrBlank()) {
                Text(
                    text = transaction.lastError,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "-$%.2f".format(transaction.amount),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF44336)
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (transaction.syncStatus == SyncStatus.FAILED) {
                TextButton(onClick = { onRetry(transaction.clientTransactionId) }) {
                    Text("Retry", color = CardBlue)
                }
            } else {
                TextButton(onClick = { onSyncNow(transaction.clientTransactionId) }) {
                    Text("Sync now", color = CardBlue)
                }
            }
        }
    }
}

@Composable
private fun StatementSection(
    state: com.example.mobile_wallet.uiState.HomeUiState,
    mode: StatementMode,
    customerId: String,
    statementViewModel: StatementViewModel,
    localTransactionsViewModel: LocalTransactionsViewModel,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val localTransactions by localTransactionsViewModel.localTransactions.collectAsState()
    val statementState by statementViewModel.uiState.collectAsState()

    LaunchedEffect(customerId, mode) {
        if (mode == StatementMode.Statement) {
            statementViewModel.load(customerId)
        }
    }

    val dateTimeFormatter = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (mode == StatementMode.Statement) "Statement" else "Local Transactions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (mode == StatementMode.Statement) {
                    if (statementState.isLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = CardBlue)
                        }
                    } else if (!statementState.errorMessage.isNullOrBlank()) {
                        Text(
                            text = statementState.errorMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else if (statementState.transactions.isEmpty()) {
                        Text(
                            text = "No transactions yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        statementState.transactions.forEachIndexed { index, tx ->
                            val isCredit = tx.debitOrCredit.equals("Credit", ignoreCase = true)
                            val dateTime = dateTimeFormatter.format(Date(tx.createdAt))
                            TransactionItem(
                                icon = if (isCredit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                name = tx.transactionType,
                                description = "${tx.debitOrCredit} • ${tx.accountNo} • $dateTime",
                                amount = tx.amount,
                                isPositive = isCredit
                            )

                            if (index != statementState.transactions.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = Color.LightGray.copy(alpha = 0.3f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", color = TextSecondary)
                            Text(
                                text = "$%.2f".format(statementState.totalAmount),
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    if (localTransactions.isEmpty()) {
                        Text(
                            text = "No local transactions yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        localTransactions.forEachIndexed { index, tx ->
                            LocalTransactionItem(
                                transaction = tx,
                                onRetry = {
                                    localTransactionsViewModel.retry(it)
                                    onMessage("Queued for sync")
                                },
                                onSyncNow = {
                                    localTransactionsViewModel.syncNow(it)
                                    onMessage("Sync enqueued")
                                }
                            )

                            if (index != localTransactions.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = Color.LightGray.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ProfileSection(
    displayName: String,
    cardNumber: String,
    expiryDate: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Name", color = TextSecondary)
                    Text(displayName, color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Card", color = TextSecondary)
                    Text(cardNumber, color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Expiry", color = TextSecondary)
                    Text(expiryDate, color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Logout")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
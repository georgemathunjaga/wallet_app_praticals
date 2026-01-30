package com.example.mobile_wallet.screens


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mobile_wallet.uiState.HomeIntent
import com.example.mobile_wallet.viewModel.HomeViewModel
import com.yourapp.ui.theme.BackgroundGray
import com.yourapp.ui.theme.CardBlue
import com.yourapp.ui.theme.ChartBlue
import com.yourapp.ui.theme.ChartCyan
import com.yourapp.ui.theme.TextPrimary
import com.yourapp.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

/**
 * EXPLANATION: This is the middle panel showing:
 * - Pie chart of spending distribution
 * - Available balance breakdown (Earning, Spend, Available)
 * - Unpaid bills with pay buttons
 *
 * Demonstrates advanced Compose features like Canvas drawing
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { /* Navigate back */ }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundGray
                )
            )
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Pie Chart Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Pie Chart
                    DonutChart(
                        data = state.spendingCategories.map {
                            it.percentage to it.color
                        },
                        modifier = Modifier.size(180.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Balance amount
                    Text(
                        text = "$%.2f".format(state.balance.currentBalance),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = "Available Balance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Balance breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BalanceItem(
                            label = "Earning",
                            amount = state.balance.earning,
                            color = ChartBlue
                        )
                        BalanceItem(
                            label = "Spend",
                            amount = state.balance.spend,
                            color = Color(0xFFFFA726)
                        )
                        BalanceItem(
                            label = "Available",
                            amount = state.balance.available,
                            color = ChartCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Unpaid Bills Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Unpaid Bill",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                // Tab indicators
                Row {
                    TabIndicator("All", true)
                    Spacer(modifier = Modifier.width(12.dp))
                    TabIndicator("Upcomming", false)
                    Spacer(modifier = Modifier.width(12.dp))
                    TabIndicator("Previous", false)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Unpaid bills list
            state.unpaidBills.forEach { bill ->
                UnpaidBillItem(
                    name = bill.name,
                    description = bill.description,
                    onPayClick = {
                        viewModel.handleIntent(HomeIntent.PayBill(bill.id))
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/**
 * EXPLANATION: Custom composable for the donut/pie chart
 * Uses Canvas to draw arcs. This is more advanced Compose - don't worry if it's complex!
 */
@Composable
fun DonutChart(
    data: List<Pair<Float, Color>>, // List of (percentage, color)
    modifier: Modifier = Modifier
) {
    // EXPLANATION: remember stores state across recompositions
    // animateFloatAsState animates changes smoothly
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "Chart animation"
    )

    // Trigger animation on first composition
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }

    // EXPLANATION: Canvas is a low-level drawing API
    Canvas(modifier = modifier) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2
        val strokeWidth = canvasSize * 0.25f

        var startAngle = -90f // Start from top

        data.forEach { (percentage, color) ->
            val sweepAngle = (percentage / 100f) * 360f * animatedProgress

            // Draw arc
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(canvasSize - strokeWidth, canvasSize - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            startAngle += sweepAngle
        }
    }
}

/**
 * Balance item showing label, amount, and color indicator
 */
@Composable
fun BalanceItem(
    label: String,
    amount: Double,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "%.2f".format(amount),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

/**
 * Tab indicator for filtering bills
 */
@Composable
fun TabIndicator(
    text: String,
    isSelected: Boolean
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = if (isSelected) CardBlue else TextSecondary,
        modifier = Modifier.padding(bottom = if (isSelected) 0.dp else 2.dp)
    )
}

/**
 * Unpaid bill item with company logo and pay button
 */
@Composable
fun UnpaidBillItem(
    name: String,
    description: String,
    onPayClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Logo placeholder
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFE0F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        tint = Color(0xFFE91E63),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Pay Now button
            Button(
                onClick = onPayClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CardBlue
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Pay Now",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
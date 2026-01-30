package com.example.mobile_wallet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.yourapp.ui.theme.AppTypography
import com.yourapp.ui.theme.Background
import com.yourapp.ui.theme.PrimaryGreen
import com.yourapp.ui.theme.TextPrimary

@Composable
fun AppTheme(content: @Composable () -> Unit) {

    val colorScheme = lightColorScheme(
        background = Background,
        primary = PrimaryGreen,
        onPrimary = TextPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

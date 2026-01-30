package com.yourapp.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.mobile_wallet.R

private val soraFont = GoogleFont("Sora")

private val soraFamily = FontFamily(
    Font(
        googleFont = soraFont,
        fontProvider = GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        ),
        weight = FontWeight.Normal
    )
)

val AppTypography = androidx.compose.material3.Typography(
    headlineLarge = TextStyle(
        fontFamily = soraFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = soraFamily,
        fontSize = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = soraFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    )
)

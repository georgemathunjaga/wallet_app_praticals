package com.example.mobile_wallet.routing

import android.net.Uri

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home/{customerName}/{customerId}") {
        fun createRoute(customerName: String, customerId: String): String =
            "home/${Uri.encode(customerName)}/${Uri.encode(customerId)}"
    }
}

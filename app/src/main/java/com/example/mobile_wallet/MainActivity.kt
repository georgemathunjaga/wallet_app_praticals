package com.example.mobile_wallet

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.navArgument
import com.example.mobile_wallet.routing.Screen
import com.example.mobile_wallet.screens.HomeScreenLeftPanel
import com.example.mobile_wallet.screens.LoginScreen
import com.example.mobile_wallet.ui.theme.AppTheme
import com.example.mobile_wallet.viewModel.HomeViewModel

class MainActivity : ComponentActivity() {

    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppTheme {
                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route
                    ) {

                        composable(Screen.Login.route) {
                            LoginScreen(
                                onLoginSuccess = { customerName, customerId ->
                                    navController.navigate(Screen.Home.createRoute(customerName, customerId)) {
                                        popUpTo(Screen.Login.route) {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(
                            route = Screen.Home.route,
                            arguments = listOf(
                                navArgument("customerName") { type = NavType.StringType },
                                navArgument("customerId") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val customerName = backStackEntry.arguments?.getString("customerName").orEmpty()
                            val customerId = backStackEntry.arguments?.getString("customerId").orEmpty()
                            HomeScreenLeftPanel(
                                viewModel = viewModel(),
                                customerName = customerName,
                                customerId = customerId,
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

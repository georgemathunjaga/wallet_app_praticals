package com.example.mobile_wallet.repository

import com.example.mobile_wallet.data.remote.ApiClient
import com.example.mobile_wallet.data.remote.LoginRequest
import com.example.mobile_wallet.data.remote.TransactionApiService
import com.example.mobile_wallet.models.CustomerProfile
import kotlinx.coroutines.delay

class AuthRepository(
    private val api: TransactionApiService = ApiClient.transactionApi
) {

    suspend fun login(customerId: String, pin: String): CustomerProfile {
        // delay(1500) // remove artificial delay, or keep it if desired for UX
        
        val response = api.login(LoginRequest(customerId, pin))
        
        return CustomerProfile(
            id = response.customerId,
            name = response.customerName,
            email = response.email,
            accountNo = response.accountNo,
            balance = response.balance
        )
    }
}

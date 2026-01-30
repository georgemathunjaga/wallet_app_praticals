package com.example.mobile_wallet

import android.app.Application

class MobileWalletApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}

package com.example.mobile_wallet

import android.content.Context
import com.example.mobile_wallet.data.SendMoneyRepository
import com.example.mobile_wallet.data.StatementRepository
import com.example.mobile_wallet.data.local.AppDatabase
import com.example.mobile_wallet.data.remote.ApiClient

object AppGraph {
    @Volatile
    private var initialized = false

    lateinit var database: AppDatabase
        private set

    lateinit var sendMoneyRepository: SendMoneyRepository
        private set

    lateinit var statementRepository: StatementRepository
        private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return

            database = AppDatabase.create(context.applicationContext)
            sendMoneyRepository = SendMoneyRepository(
                context = context.applicationContext,
                db = database,
                api = ApiClient.transactionApi
            )

            statementRepository = StatementRepository(
                api = ApiClient.transactionApi
            )

            initialized = true
        }
    }
}

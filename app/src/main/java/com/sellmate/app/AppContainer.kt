package com.sellmate.app

import android.content.Context
import com.sellmate.app.data.local.AppDatabase
import com.sellmate.app.data.repository.SellmateRepository

interface AppContainer {
    val repository: SellmateRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database: AppDatabase = AppDatabase.getInstance(context)
    override val repository: SellmateRepository = SellmateRepository(database)
}

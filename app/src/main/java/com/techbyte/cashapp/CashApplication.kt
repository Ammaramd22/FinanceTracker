package com.techbyte.cashapp

import android.app.Application
import com.techbyte.cashapp.data.local.AppDatabase
import com.techbyte.cashapp.data.prefs.SettingsStore
import com.techbyte.cashapp.data.repo.FinanceRepository

class CashApplication : Application() {
    lateinit var repository: FinanceRepository
        private set
    lateinit var settingsStore: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        repository = FinanceRepository(AppDatabase.get(this))
        settingsStore = SettingsStore(this)
    }
}

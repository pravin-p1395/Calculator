package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.repository.HistoryRepository
import com.example.data.repository.SettingsRepository

class ZyndxApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val historyRepository: HistoryRepository by lazy { HistoryRepository(database.historyDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
}

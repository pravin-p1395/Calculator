package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val hapticsEnabled: Boolean = true,
    val decimalPrecision: Int = 4
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "zyndx_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.LIGHT)
        val haptics = prefs[Keys.HAPTICS_ENABLED] ?: true
        val precision = (prefs[Keys.DECIMAL_PRECISION] ?: 4).coerceIn(2, 8)
        UserSettings(
            themeMode = themeMode,
            hapticsEnabled = haptics,
            decimalPrecision = precision
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DECIMAL_PRECISION] = precision.coerceIn(2, 8)
        }
    }
}

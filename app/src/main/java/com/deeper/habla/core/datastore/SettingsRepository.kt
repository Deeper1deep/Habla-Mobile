package com.deeper.habla.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "habla_settings")

class SettingsRepository(private val context: Context) {
    private val dailyGoalEnabledKey = booleanPreferencesKey("daily_goal_enabled")
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val dailyGoalEnabled: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[dailyGoalEnabledKey] ?: true }

    val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { prefs ->
            ThemeMode.entries.firstOrNull { it.name == prefs[themeModeKey] } ?: ThemeMode.SYSTEM
        }

    suspend fun setDailyGoalEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[dailyGoalEnabledKey] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeModeKey] = mode.name }
    }
}

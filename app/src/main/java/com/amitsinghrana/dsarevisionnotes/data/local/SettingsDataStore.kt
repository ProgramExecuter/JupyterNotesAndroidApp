package com.amitsinghrana.dsarevisionnotes.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.amitsinghrana.dsarevisionnotes.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { preferences ->
        AppSettings(
            darkTheme = preferences[DARK_THEME] ?: true,
            defaultRandomCount = preferences[DEFAULT_RANDOM_COUNT] ?: 10,
            autoRefreshOnStartup = preferences[AUTO_REFRESH_ON_STARTUP] ?: true
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsDataStore.edit { it[DARK_THEME] = enabled }
    }

    suspend fun setDefaultRandomCount(count: Int) {
        context.settingsDataStore.edit { it[DEFAULT_RANDOM_COUNT] = count.coerceIn(1, 30) }
    }

    suspend fun setAutoRefreshOnStartup(enabled: Boolean) {
        context.settingsDataStore.edit { it[AUTO_REFRESH_ON_STARTUP] = enabled }
    }

    private companion object {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val DEFAULT_RANDOM_COUNT = intPreferencesKey("default_random_count")
        val AUTO_REFRESH_ON_STARTUP = booleanPreferencesKey("auto_refresh_on_startup")
    }
}

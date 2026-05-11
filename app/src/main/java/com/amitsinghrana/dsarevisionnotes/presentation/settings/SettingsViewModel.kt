package com.amitsinghrana.dsarevisionnotes.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amitsinghrana.dsarevisionnotes.data.local.SettingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = settingsDataStore.settings
        .map {
            SettingsUiState(
                darkTheme = it.darkTheme,
                defaultRandomCount = it.defaultRandomCount,
                autoRefreshOnStartup = it.autoRefreshOnStartup
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setDarkTheme(enabled) }
    }

    fun setDefaultRandomCount(count: Int) {
        viewModelScope.launch { settingsDataStore.setDefaultRandomCount(count) }
    }

    fun setAutoRefreshOnStartup(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setAutoRefreshOnStartup(enabled) }
    }
}

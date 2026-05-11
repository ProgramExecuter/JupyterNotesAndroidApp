package com.amitsinghrana.dsarevisionnotes.presentation.settings

data class SettingsUiState(
    val darkTheme: Boolean = true,
    val defaultRandomCount: Int = 10,
    val autoRefreshOnStartup: Boolean = true
)

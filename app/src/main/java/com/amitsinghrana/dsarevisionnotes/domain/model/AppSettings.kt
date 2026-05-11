package com.amitsinghrana.dsarevisionnotes.domain.model

data class AppSettings(
    val darkTheme: Boolean = true,
    val defaultRandomCount: Int = 10,
    val autoRefreshOnStartup: Boolean = true
)

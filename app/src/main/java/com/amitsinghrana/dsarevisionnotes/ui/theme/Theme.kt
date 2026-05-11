package com.amitsinghrana.dsarevisionnotes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Mint,
    secondary = Sky,
    tertiary = Coral,
    background = Ink,
    surface = Color(0xFF151A1F),
    surfaceContainer = Color(0xFF1D242A),
    surfaceVariant = Color(0xFF283038),
    onPrimary = Color(0xFF002117),
    onBackground = Color(0xFFE4E8E3),
    onSurface = Color(0xFFE4E8E3),
    onSurfaceVariant = Color(0xFFB9C4BE)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF007A5E),
    secondary = Color(0xFF246AA8),
    tertiary = Color(0xFFB44C2F),
    background = Paper,
    surface = Color.White,
    surfaceContainer = Color(0xFFECEFEB),
    surfaceVariant = Color(0xFFDDE5DF),
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF59645E)
)

@Composable
fun DsaRevisionNotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

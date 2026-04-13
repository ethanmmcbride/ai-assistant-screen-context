package com.screencontext.android.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Matches desktop app colors exactly
val Purple = Color(0xFF7C6AF7)
val Background = Color(0xFF0F0F13)
val Surface = Color(0xFF1A1A22)
val OnBackground = Color(0xFFE8E8F0)
val OnSurface = Color(0xFFB0B0C8)
val Divider = Color(0xFF2A2A38)
val Muted = Color(0xFF55556A)

private val DarkColorScheme = darkColorScheme(
    primary = Purple,
    background = Background,
    surface = Surface,
    onBackground = OnBackground,
    onSurface = OnSurface,
)

@Composable
fun ScreenContextTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}

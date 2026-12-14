package com.example.pulsoapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PulsoColorScheme = lightColorScheme(
    primary = LimePrimary,
    onPrimary = TextPrimary,
    secondary = NavyDark,
    onSecondary = CardWhite,
    background = CanvasLight,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    outline = BorderSubtle,
)

@Composable
fun PulsoAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PulsoColorScheme,
        typography = Typography,
        content = content,
    )
}

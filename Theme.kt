package com.j2assistant.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = J2PrimaryCyan,
    onPrimary = J2DarkBackground,
    secondary = J2GlowBlue,
    onSecondary = J2TextPrimary,
    background = J2DarkBackground,
    onBackground = J2TextPrimary,
    surface = J2Surface,
    onSurface = J2TextPrimary,
    surfaceVariant = J2SurfaceVariant,
    onSurfaceVariant = J2TextSecondary
)

@Composable
fun J2AssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}

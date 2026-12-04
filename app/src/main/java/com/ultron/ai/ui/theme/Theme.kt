package com.ultron.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val UltronColorScheme = darkColorScheme(
    primary = UltronCyan,
    secondary = UltronRed,
    background = UltronBlack,
    surface = UltronSurface,
    surfaceVariant = UltronSurfaceVariant,
    onPrimary = UltronBlack,
    onSecondary = UltronBlack,
    onBackground = UltronSilver,
    onSurface = UltronSilver,
    onSurfaceVariant = UltronDimText
)

@Composable
fun UltronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = UltronColorScheme,
        typography = UltronTypography,
        content = content
    )
}

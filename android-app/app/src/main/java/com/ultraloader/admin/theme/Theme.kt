package com.ultraloader.admin.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = DeepNavyBg,
    secondary = IndigoAccent,
    onSecondary = TextPrimary,
    tertiary = VioletAccent,
    background = DeepNavyBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = ElevatedBorder,
    error = DangerRed,
    onError = TextPrimary
)

@Composable
fun UltraLoaderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = UltraTypography,
        content = content
    )
}

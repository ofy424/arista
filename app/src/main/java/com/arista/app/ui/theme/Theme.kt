package com.arista.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AristaDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = GoldOnPrimary,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldOnContainer,
    secondary = GoldPrimary,
    onSecondary = GoldOnPrimary,
    secondaryContainer = CharcoalSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = CharcoalOutline,
    error = ErrorRed,
    onError = ErrorOnRed,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorOnContainer
)

@Composable
fun AristaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AristaDarkColorScheme,
        typography = AristaTypography,
        content = content
    )
}

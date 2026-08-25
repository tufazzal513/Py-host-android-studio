package com.pymobile.ide.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = IdeAccentLight,
    onPrimary = IdeTextPrimary,
    primaryContainer = IdeAccent,
    onPrimaryContainer = IdeTextPrimary,
    secondary = IdeKeyword,
    onSecondary = IdeTextPrimary,
    background = IdeBackground,
    onBackground = IdeTextPrimary,
    surface = IdeSurface,
    onSurface = IdeTextPrimary,
    surfaceVariant = IdeSurfaceVariant,
    onSurfaceVariant = IdeTextSecondary,
    error = IdeRed,
    onError = IdeTextPrimary
)

@Composable
fun PyMobileIDETheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

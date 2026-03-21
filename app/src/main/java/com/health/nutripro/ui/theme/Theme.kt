package com.health.nutripro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NutriProColorScheme = darkColorScheme(
    primary           = Primary,
    onPrimary         = OnPrimary,
    background        = BackgroundDark,
    onBackground      = OnBackground,
    surface           = SurfaceDark,
    onSurface         = OnSurface,
    surfaceVariant    = SurfaceVariant,
    error             = ErrorColor,
    onError           = OnError,
    secondary         = Gold,
    onSecondary       = OnPrimary,
    tertiary          = PrimaryVariant,
)

@Composable
fun NutriProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NutriProColorScheme,
        typography  = Typography,
        content     = content
    )
}
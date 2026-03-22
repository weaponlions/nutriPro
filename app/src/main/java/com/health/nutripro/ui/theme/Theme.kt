package com.health.nutripro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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

@Composable
fun nutriTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark.copy(alpha = 0.5f),
    focusedBorderColor     = Primary,
    unfocusedBorderColor   = SurfaceVariant.copy(alpha = 0.2f),
    focusedTextColor       = OnBackground,
    unfocusedTextColor     = OnBackground,
    cursorColor            = Primary
)
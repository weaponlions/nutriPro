package com.health.nutripro.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun NutriProTheme(
    mode: ThemeMode = ThemeMode.NEON_NIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (mode) {
        ThemeMode.NEON_NIGHT -> darkColorScheme(
            primary          = Color(0xFF22C55E), // Neon Green
            secondary        = Color(0xFFF59E0B), // Gold
            tertiary         = Color(0xFF38BDF8), // Sky Blue
            background       = Color(0xFF0F172A),
            surface          = Color(0xFF1E293B),
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFF8FAFC),
            onSurface        = Color(0xFFCBD5E1),
            surfaceVariant   = Color(0xFF334155),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.OCEAN_DEPTH -> darkColorScheme(
            primary          = Color(0xFF06B6D4), // Cyan
            secondary        = Color(0xFF38BDF8), // Sky Blue
            tertiary         = Color(0xFF94A3B8), // Slate
            background       = Color(0xFF020617),
            surface          = Color(0xFF0F172A),
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFF8FAFC),
            onSurface        = Color(0xFFCBD5E1),
            surfaceVariant   = Color(0xFF1E293B),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.MIDNIGHT_ORCHID -> darkColorScheme(
            primary          = Color(0xFFD946EF), // Fuchsia
            secondary        = Color(0xFFC084FC), // Lavender
            tertiary         = Color(0xFFF472B6), // Pink
            background       = Color(0xFF0F0716),
            surface          = Color(0xFF1E0E2C),
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFF8FAFC),
            onSurface        = Color(0xFFCBD5E1),
            surfaceVariant   = Color(0xFF2D1444),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.AMOLED_RED -> darkColorScheme(
            primary          = Color(0xFFEF4444), // Vivid Red
            secondary        = Color(0xFFFFFFFF), // White
            tertiary         = Color(0xFF71717A), // Zinc/Gray
            background       = Color(0xFF000000),
            surface          = Color(0xFF111111),
            onPrimary        = Color.Black,
            onBackground     = Color.White,
            onSurface        = Color.LightGray,
            surfaceVariant   = Color(0xFF222222),
            error            = Color(0xFFEF4444)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}

@Composable
fun nutriTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor   = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
    focusedBorderColor      = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor    = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
    focusedTextColor        = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor      = MaterialTheme.colorScheme.onBackground,
    cursorColor             = MaterialTheme.colorScheme.primary
)
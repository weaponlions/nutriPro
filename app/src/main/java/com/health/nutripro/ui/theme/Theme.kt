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
        ThemeMode.FOREST_WHISPER -> darkColorScheme(
            primary          = Color(0xFF34D399), // Emerald 400
            secondary        = Color(0xFFBEF264), // Lime 300
            tertiary         = Color(0xFF6EE7B7), // Emerald 300
            background       = Color(0xFF064E3B), // Emerald 900
            surface          = Color(0xFF065F46), // Emerald 800
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFECFDF5),
            onSurface        = Color(0xFFD1FAE5),
            surfaceVariant   = Color(0xFF134E4A),
            error            = Color(0xFFFCA5A5)
        )
        ThemeMode.CYBER_SUNSET -> darkColorScheme(
            primary          = Color(0xFFFB923C), // Orange 400
            secondary        = Color(0xFFFFD93D), // Gold/Yellow
            tertiary         = Color(0xFFF43F5E), // Rose 500
            background       = Color(0xFF180828), // Deep Violet/Black
            surface          = Color(0xFF2D1B4E), // Deep Purple
            onPrimary        = Color.Black,
            onBackground     = Color.White,
            onSurface        = Color(0xFFE9D5FF),
            surfaceVariant   = Color(0xFF4C1D95),
            error            = Color(0xFFFB7185)
        )
        ThemeMode.SILVER_FROST -> darkColorScheme(
            primary          = Color(0xFFF1F5F9), // Slate 100 (Silver)
            secondary        = Color(0xFF94A3B8), // Slate 400
            tertiary         = Color(0xFF60A5FA), // Blue 400
            background       = Color(0xFF0F172A), // Slate 900
            surface          = Color(0xFF1E293B), // Slate 800
            onPrimary        = Color.Black,
            onBackground     = Color.White,
            onSurface        = Color(0xFFCBD5E1),
            surfaceVariant   = Color(0xFF334155),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.GOLDEN_DUST -> darkColorScheme(
            primary          = Color(0xFFFDE047), // Yellow 300 (Gold)
            secondary        = Color(0xFFD6D3D1), // Stone 300 (Sand)
            tertiary         = Color(0xFFEAB308), // Yellow 600 (Amber)
            background       = Color(0xFF1C1917), // Stone 900
            surface          = Color(0xFF292524), // Stone 800
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFFAFAF9),
            onSurface        = Color(0xFFD6D3D1),
            surfaceVariant   = Color(0xFF44403C),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.DEEP_BERRY -> darkColorScheme(
            primary          = Color(0xFFF472B6), // Pink 400
            secondary        = Color(0xFFFB7185), // Rose 400
            tertiary         = Color(0xFFFDA4AF), // Rose 300
            background       = Color(0xFF450A0A), // Red 950 (Wine)
            surface          = Color(0xFF7F1D1D), // Red 900
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFFEF2F2),
            onSurface        = Color(0xFFFECACA),
            surfaceVariant   = Color(0xFF991B1B),
            error            = Color(0xFFFCA5A5)
        )
        ThemeMode.POLAR_NIGHT -> darkColorScheme(
            primary          = Color(0xFFE2E8F0), // Slate 200 (Ice)
            secondary        = Color(0xFF38BDF8), // Sky 400
            tertiary         = Color(0xFF7DD3FC), // Sky 300
            background       = Color(0xFF020617), // Navy 950
            surface          = Color(0xFF0F172A), // Navy 900
            onPrimary        = Color.Black,
            onBackground     = Color.White,
            onSurface        = Color(0xFF94A3B8),
            surfaceVariant   = Color(0xFF1E293B),
            error            = Color(0xFFFCA5A5)
        )
        ThemeMode.TOXIC_GLOW -> darkColorScheme(
            primary          = Color(0xFFA855F7), // Purple 500 (Violet)
            secondary        = Color(0xFF84CC16), // Lime 500
            tertiary         = Color(0xFFD8B4FE), // Purple 300
            background       = Color(0xFF000000), // True Black
            surface          = Color(0xFF111111),
            onPrimary        = Color.White,
            onBackground     = Color.White,
            onSurface        = Color.LightGray,
            surfaceVariant   = Color(0xFF222222),
            error            = Color(0xFFEF4444)
        )
        ThemeMode.COFFEE_MOCHA -> darkColorScheme(
            primary          = Color(0xFFD4A373), // Coffee / Bronze
            secondary        = Color(0xFFFAEDCD), // Cream
            tertiary         = Color(0xFFCCD5AE), // Sage / Matcha
            background       = Color(0xFF1A0F0A), // Coffee Black
            surface          = Color(0xFF2C1810), // Mocha
            onPrimary        = Color.Black,
            onBackground     = Color(0xFFFEF8F2),
            onSurface        = Color(0xFFE6D2C1),
            surfaceVariant   = Color(0xFF3D2B1F),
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
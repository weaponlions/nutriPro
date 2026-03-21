package com.health.nutripro.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp, color = OnBackground),
    displaySmall  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 24.sp, color = Primary),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 22.sp, color = OnBackground),
    titleLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = OnBackground),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 16.sp, color = OnBackground),
    titleSmall    = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 14.sp, color = OnSurface),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 15.sp, color = OnSurface),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal,  fontSize = 13.sp, color = OnSurface),
    labelLarge    = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = OnBackground),
    labelMedium   = TextStyle(fontWeight = FontWeight.Medium,  fontSize = 12.sp, color = OnSurface),
    labelSmall    = TextStyle(fontWeight = FontWeight.Light,   fontSize = 11.sp, color = OnSurface),
)
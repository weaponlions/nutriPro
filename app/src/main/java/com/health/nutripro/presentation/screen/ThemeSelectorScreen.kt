package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.presentation.viewmodel.ThemeViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectorScreen(
    viewModel: ThemeViewModel,
    onBack: () -> Unit
) {
    val currentMode by viewModel.themeMode.collectAsState()
    val modes = ThemeMode.values()
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Appearance", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
            )
        },
        containerColor = colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                "Choose a visual pattern that fits your style. All themes are optimized for low-light environments.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(modes) { mode ->
                    ThemePreviewCard(
                        mode = mode,
                        isSelected = mode == currentMode,
                        onClick = { viewModel.setTheme(mode) }
                    )
                }
            }
        }
    }
}

@Composable
fun ThemePreviewCard(
    mode: ThemeMode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Definitive palette colors for the preview (hardcoded purpose-fully to represent the selection)
    val (bg, prim, acc) = when (mode) {
        ThemeMode.NEON_NIGHT     -> Triple(Color(0xFF0F172A), Color(0xFF22C55E), Color(0xFFF59E0B))
        ThemeMode.OCEAN_DEPTH    -> Triple(Color(0xFF020617), Color(0xFF06B6D4), Color(0xFF38BDF8))
        ThemeMode.MIDNIGHT_ORCHID -> Triple(Color(0xFF0F0716), Color(0xFFD946EF), Color(0xFFC084FC))
        ThemeMode.AMOLED_RED     -> Triple(Color(0xFF000000), Color(0xFFEF4444), Color(0xFFFFFFFF))
        ThemeMode.FOREST_WHISPER -> Triple(Color(0xFF064E3B), Color(0xFF34D399), Color(0xFFBEF264))
        ThemeMode.CYBER_SUNSET    -> Triple(Color(0xFF180828), Color(0xFFFB923C), Color(0xFFFFD93D))
        ThemeMode.SILVER_FROST    -> Triple(Color(0xFF0F172A), Color(0xFFF1F5F9), Color(0xFF94A3B8))
        ThemeMode.GOLDEN_DUST     -> Triple(Color(0xFF1C1917), Color(0xFFFDE047), Color(0xFFD6D3D1))
        ThemeMode.DEEP_BERRY      -> Triple(Color(0xFF450A0A), Color(0xFFF472B6), Color(0xFFFB7185))
        ThemeMode.POLAR_NIGHT     -> Triple(Color(0xFF020617), Color(0xFFE2E8F0), Color(0xFF38BDF8))
        ThemeMode.TOXIC_GLOW      -> Triple(Color(0xFF000000), Color(0xFFA855F7), Color(0xFF84CC16))
        ThemeMode.COFFEE_MOCHA     -> Triple(Color(0xFF1A0F0A), Color(0xFFD4A373), Color(0xFFFAEDCD))
    }

    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.8f)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) prim.copy(alpha = 0.1f) else colorScheme.surface.copy(alpha = 0.4f)
        ),
        border = if (isSelected) {
            CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(prim, acc)))
        } else {
            CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(colorScheme.surfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Palette Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(1.dp, colorScheme.surfaceVariant.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(prim))
                        Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(acc))
                    }
                }

                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) prim else colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selected",
                    tint = prim,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(24.dp)
                )
            }
        }
    }
}

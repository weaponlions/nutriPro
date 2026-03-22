package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.domain.model.Nutrition
import com.health.nutripro.presentation.components.CircularMacroProgress
import com.health.nutripro.presentation.components.MacroProgressBar
import com.health.nutripro.presentation.components.NavCard
import com.health.nutripro.presentation.viewmodel.DashboardViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel      : DashboardViewModel,
    onFoodDb       : () -> Unit,
    onMealPlan     : () -> Unit,
    onOptimize     : () -> Unit,
    onGoalSettings : () -> Unit,
    onHistory      : () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "NutriPro", 
                        color = Primary, 
                        fontWeight = FontWeight.Black,
                        style = MaterialTheme.typography.headlineMedium
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark),
                windowInsets = TopAppBarDefaults.windowInsets // Handles status bar
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                "Welcome back, track your health today",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // --- Main Calorie Tracker ---
            CircularMacroProgress(
                current = state.todayTotals.calories,
                target  = state.goal.calorie,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // --- Macro Breakdown Card ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = MaterialTheme.shapes.extraLarge,
                colors   = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.5f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SurfaceVariant.copy(alpha = 0.1f), Color.Transparent)))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Daily Progress", style = MaterialTheme.typography.titleMedium, color = OnBackground)
                    MacroProgressBar(label = "Protein", current = state.todayTotals.protein, target = state.goal.protein, color = Color(0xFF38BDF8))
                    MacroProgressBar(label = "Fat",     current = state.todayTotals.fat,     target = state.goal.fat,     color = Gold)
                    MacroProgressBar(label = "Fibre",   current = state.todayTotals.fibre,   target = state.goal.fiber,   color = Color(0xFF4ADE80))
                }
            }

            // --- Feature Navigation Grid ---
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Discover Features", style = MaterialTheme.typography.titleSmall, color = OnSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NavCard(
                        title = "Database",
                        description = "Manage food",
                        icon = "🥦",
                        color = Primary,
                        onClick = onFoodDb,
                        modifier = Modifier.weight(1f)
                    )
                    NavCard(
                        title = "Planner",
                        description = "Track meals",
                        icon = "🍽️",
                        color = Gold,
                        onClick = onMealPlan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NavCard(
                        title = "Analytics",
                        description = "View history",
                        icon = "📈",
                        color = Color(0xFF38BDF8),
                        onClick = onHistory,
                        modifier = Modifier.weight(1f)
                    )
                    NavCard(
                        title = "Settings",
                        description = "Set goals",
                        icon = "🎯",
                        color = Color(0xFFA855F7), // Purple
                        onClick = onGoalSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
                NavCard(
                    title = "Optimize",
                    description = "Best value foods",
                    icon = "💸",
                    color = Color(0xFF4ADE80), // Green
                    onClick = onOptimize
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

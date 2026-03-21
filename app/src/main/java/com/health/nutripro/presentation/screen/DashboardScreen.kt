package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.domain.model.Nutrition
import com.health.nutripro.presentation.viewmodel.DashboardViewModel
import com.health.nutripro.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel  : DashboardViewModel,
    onFoodDb   : () -> Unit,
    onMealPlan : () -> Unit,
    onOptimize : () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text("NutriPro", style = MaterialTheme.typography.headlineMedium, color = Primary)
        Text("Today's Overview", style = MaterialTheme.typography.bodyMedium)

        // Macro card
        MacroCard(totals = state.todayTotals)

        Spacer(Modifier.weight(1f))

        // Navigation buttons
        NutriButton(label = "🥦 Food Database", onClick = onFoodDb)
        NutriButton(label = "🍽️ Meal Planner",  onClick = onMealPlan)
        NutriButton(label = "💸 Optimization",  onClick = onOptimize)

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MacroCard(totals: Nutrition) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier            = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text       = "${totals.calories.toInt()} kcal",
                fontSize   = 40.sp,
                fontWeight = FontWeight.Bold,
                color      = Primary
            )
            MacroRow(label = "Protein", value = totals.protein, unit = "g", color = Color(0xFF38BDF8))
            MacroRow(label = "Fat",     value = totals.fat,     unit = "g", color = Gold)
            MacroRow(label = "Fibre",   value = totals.fibre,   unit = "g", color = Color(0xFF4ADE80))
        }
    }
}

@Composable
private fun MacroRow(label: String, value: Double, unit: String, color: Color) {
    Row(
        modifier          = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            text       = "%.1f $unit".format(value),
            fontWeight = FontWeight.SemiBold,
            color      = color
        )
    }
}

@Composable
fun NutriButton(label: String, onClick: () -> Unit) {
    Button(
        onClick  = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape  = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant)
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = OnBackground)
    }
}

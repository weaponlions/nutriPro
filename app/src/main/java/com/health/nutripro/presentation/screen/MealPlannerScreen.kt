package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.health.nutripro.presentation.viewmodel.MealViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    viewModel : MealViewModel,
    onBack    : () -> Unit
) {
    val foods   by viewModel.foods.collectAsState()
    val state   by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Meal Planner", color = OnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier            = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Food dropdown
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded         = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value         = state.selectedFood?.name ?: "Select a food...",
                    onValueChange = {},
                    readOnly      = true,
                    label         = { Text("Food", color = OnSurface) },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier      = Modifier.fillMaxWidth().menuAnchor(),
                    colors        = nutriTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded         = expanded,
                    onDismissRequest = { expanded = false },
                    modifier         = Modifier.background(SurfaceVariant)
                ) {
                    foods.forEach { food ->
                        DropdownMenuItem(
                            text    = { Text("${food.name} (${food.unit})", color = OnBackground) },
                            onClick = { viewModel.selectFood(food); expanded = false }
                        )
                    }
                }
            }

            // Quantity input
            OutlinedTextField(
                value         = state.quantityInput,
                onValueChange = viewModel::onQuantityChange,
                label         = { Text("Quantity (units)", color = OnSurface) },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors        = nutriTextFieldColors()
            )

            // Live preview card
            if (state.selectedFood != null && state.quantityInput.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(containerColor = SurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Live Preview", style = MaterialTheme.typography.labelMedium, color = Primary)
                        Text("Calories: ${state.liveNutrition.calories.toInt()} kcal", color = OnBackground, fontWeight = FontWeight.SemiBold)
                        Text("Protein: %.1fg  |  Fat: %.1fg  |  Fibre: %.1fg".format(
                            state.liveNutrition.protein, state.liveNutrition.fat, state.liveNutrition.fibre
                        ), color = OnSurface)
                    }
                }
            }

            if (state.error != null) {
                Text(state.error!!, color = ErrorColor, style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick  = viewModel::addMeal,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.Black)
            ) {
                Text("Add to Meal", fontWeight = FontWeight.Bold)
            }

            Divider(color = Divider, thickness = 1.dp)

            // Today's totals
            Text("Today's Totals", style = MaterialTheme.typography.titleMedium, color = Primary)
            Text(
                "Calories: ${state.totals.calories.toInt()} kcal  |  " +
                "P: %.1fg  |  F: %.1fg  |  Fb: %.1fg".format(
                    state.totals.protein, state.totals.fat, state.totals.fibre
                ),
                color = OnSurface
            )

            Divider(color = Divider, thickness = 1.dp)
            Text("Today's Items", style = MaterialTheme.typography.titleMedium, color = OnBackground)

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.meals) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = CardDefaults.cardColors(containerColor = SurfaceDark)
                    ) {
                        Row(
                            modifier          = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.food.name, color = OnBackground, fontWeight = FontWeight.Medium)
                                Text("x${item.quantity} units — ${(item.food.calories * item.quantity).toInt()} kcal", color = OnSurface, style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(onClick = { viewModel.deleteMealItem(item) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = ErrorColor)
                            }
                        }
                    }
                }
                if (state.meals.isEmpty()) {
                    item { Text("No meals logged today.", color = OnSurface) }
                }
            }
        }
    }
}

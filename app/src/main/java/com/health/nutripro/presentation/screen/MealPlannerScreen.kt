package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.presentation.components.MacroProgressBar
import com.health.nutripro.presentation.viewmodel.MealViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlannerScreen(
    viewModel : MealViewModel,
    onBack    : () -> Unit
) {
    val foods   by viewModel.foods.collectAsState()
    val state   by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Daily Planner", color = OnBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
            )
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // --- Mini Macro Dashboard ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.5f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SurfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Current Progress", style = MaterialTheme.typography.titleSmall, color = Primary)
                        Text("${state.totals.calories.toInt()} / ${state.goal.calorie.toInt()} kcal", style = MaterialTheme.typography.labelSmall, color = OnSurface)
                    }
                    MacroProgressBar(label = "Protein", current = state.totals.protein, target = state.goal.protein, color = Color(0xFF38BDF8))
                    MacroProgressBar(label = "Fat",     current = state.totals.fat,     target = state.goal.fat,     color = Gold)
                    MacroProgressBar(label = "Fibre",   current = state.totals.fibre,   target = state.goal.fiber,   color = Color(0xFF4ADE80))
                }
            }

            // --- Food Entry Section ---
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Log Food", style = MaterialTheme.typography.titleSmall, color = OnSurface)
                
                // Food selection dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded         = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value         = state.selectedFood?.name ?: "Search & select food...",
                        onValueChange = {},
                        readOnly      = true,
                        placeholder   = { Text("Pick from your library", color = OnSurface.copy(alpha = 0.4f)) },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier      = Modifier.fillMaxWidth().menuAnchor(),
                        shape         = RoundedCornerShape(16.dp),
                        colors        = nutriTextFieldColors()
                    )
                    ExposedDropdownMenu(
                        expanded         = expanded,
                        onDismissRequest = { expanded = false },
                        modifier         = Modifier.background(SurfaceDark)
                    ) {
                        foods.forEach { food ->
                            DropdownMenuItem(
                                text    = { Text("${food.name} (${food.unit})", color = OnBackground) },
                                onClick = { viewModel.selectFood(food); expanded = false }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value         = state.quantityInput,
                        onValueChange = viewModel::onQuantityChange,
                        label         = { Text("Quantity", color = OnSurface.copy(alpha = 0.6f)) },
                        modifier      = Modifier.weight(1f),
                        singleLine    = true,
                        shape         = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors        = nutriTextFieldColors()
                    )
                    
                    Button(
                        onClick  = viewModel::addMeal,
                        modifier = Modifier.height(56.dp).weight(1f),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.Black),
                        enabled  = state.selectedFood != null && state.quantityInput.isNotEmpty()
                    ) {
                        Text("Save Meal", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // --- Projected Impact (Live Preview) ---
            if (state.selectedFood != null && state.quantityInput.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(16.dp),
                    colors   = CardDefaults.cardColors(containerColor = Primary.copy(alpha = 0.1f)),
                    border   = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(Primary.copy(alpha = 0.2f), Color.Transparent)))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Projected Impact", style = MaterialTheme.typography.labelSmall, color = Primary)
                            Text("+${state.liveNutrition.calories.toInt()} kcal", style = MaterialTheme.typography.titleMedium, color = OnBackground, fontWeight = FontWeight.Bold)
                        }
                        VerticalDivider(Modifier.height(30.dp).padding(horizontal = 12.dp), color = Primary.copy(alpha = 0.2f))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniMacroTag("P", "${state.liveNutrition.protein.toInt()}g", Color(0xFF38BDF8))
                            MiniMacroTag("F", "${state.liveNutrition.fat.toInt()}g", Gold)
                            MiniMacroTag("Fb", "${state.liveNutrition.fibre.toInt()}g", Color(0xFF4ADE80))
                        }
                    }
                }
            }

            if (state.error != null) {
                Text(state.error!!, color = ErrorColor, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 4.dp))
            }

            // --- Today's Log ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Today's Log", style = MaterialTheme.typography.titleLarge, color = OnBackground, fontWeight = FontWeight.Black)
                Text("${state.meals.size} items", style = MaterialTheme.typography.labelSmall, color = OnSurface.copy(alpha = 0.6f))
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(state.meals) { item ->
                    MealItemCard(item = item, onDelete = { viewModel.deleteMealItem(item) })
                }
                if (state.meals.isEmpty()) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🍽️", fontSize = 48.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("Hungry? Start logging!", color = OnSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealItemCard(item: MealItem, onDelete: () -> Unit) {
    val totalCals = (item.food.calories * item.quantity).toInt()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(SurfaceVariant.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🥗", fontSize = 20.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.food.name, style = MaterialTheme.typography.bodyLarge, color = OnBackground, fontWeight = FontWeight.Bold)
                Text("${item.quantity} ${item.food.unit} • $totalCals kcal", style = MaterialTheme.typography.labelSmall, color = OnSurface.copy(alpha = 0.7f))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = ErrorColor.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun MiniMacroTag(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurface.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

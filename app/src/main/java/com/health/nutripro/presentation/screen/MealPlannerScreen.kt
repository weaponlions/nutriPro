package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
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
import com.health.nutripro.domain.logic.calculateNutrition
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

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurface = MaterialTheme.colorScheme.onSurface
    val background = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Daily Planner", color = onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        },
        containerColor = background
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
                colors = CardDefaults.cardColors(containerColor = surface.copy(alpha = 0.5f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(surfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Current Progress", style = MaterialTheme.typography.titleSmall, color = primary)
                        Text("${state.totals.calories.toInt()} / ${state.goal.calorie.toInt()} kcal", style = MaterialTheme.typography.labelSmall, color = onSurface)
                    }
                    MacroProgressBar(label = "Protein", current = state.totals.protein, target = state.goal.protein, color = tertiary)
                    MacroProgressBar(label = "Fat",     current = state.totals.fat,     target = state.goal.fat,     color = secondary)
                    MacroProgressBar(label = "Fibre",   current = state.totals.fibre,   target = state.goal.fiber,   color = primary)
                }
            }

            // --- Food Entry Section ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(primary.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(primary))
                }
                Spacer(Modifier.width(12.dp))
                Text("Food Item", style = MaterialTheme.typography.titleMedium, color = onBackground, fontWeight = FontWeight.Black)
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                
                // Food selection dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded         = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier         = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value         = if (state.selectedFood != null) "${state.selectedFood!!.name}" else "",
                        onValueChange = {},
                        readOnly      = true,
                        placeholder   = { Text("Pick from your library", color = onSurface.copy(alpha = 0.4f)) },
                        leadingIcon   = { 
                            Box(modifier = Modifier.size(32.dp).background(primary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Search, 
                                    contentDescription = null, 
                                    modifier = Modifier.size(18.dp), 
                                    tint = primary
                                )
                            }
                        },
                        trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier      = Modifier.fillMaxWidth().menuAnchor(),
                        shape         = RoundedCornerShape(20.dp),
                        colors        = nutriTextFieldColors()
                    )
                    
                    ExposedDropdownMenu(
                        expanded         = expanded,
                        onDismissRequest = { expanded = false },
                        modifier         = Modifier
                            .background(surface)
                            .border(1.dp, surfaceVariant.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    ) {
                        foods.forEach { food ->
                            DropdownMenuItem(
                                text    = {
                                    Row(
                                        modifier          = Modifier.fillMaxWidth(), 
                                        horizontalArrangement = Arrangement.spacedBy(12.dp), 
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(32.dp).background(surfaceVariant.copy(alpha = 0.3f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(if (food.unit == "piece") "🥚" else "🥗", fontSize = 14.sp)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(food.name, color = onBackground, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text("${food.calories.toInt()} kcal", style = MaterialTheme.typography.labelSmall, color = primary)
                                                Box(modifier = Modifier.size(2.dp).background(onSurface.copy(alpha = 0.3f), CircleShape))
                                                Text("${food.unit}", style = MaterialTheme.typography.labelSmall, color = onSurface.copy(alpha = 0.5f))
                                            }
                                        }
                                        if (food.protein > 0.15 * food.calories || food.protein > 5) { // Macro-smart badge
                                            Surface(
                                                color = tertiary.copy(alpha = 0.15f),
                                                shape = CircleShape
                                            ) {
                                                Text(
                                                    "HIGH P", 
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    fontSize = 8.sp, 
                                                    color = tertiary, 
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                },
                                onClick = { viewModel.selectFood(food); expanded = false },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                            )
                            if (foods.indexOf(food) < foods.size - 1) {
                                Divider(modifier = Modifier.padding(horizontal = 16.dp), color = surfaceVariant.copy(alpha = 0.1f))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value         = state.quantityInput,
                        onValueChange = viewModel::onQuantityChange,
                        label         = { Text("Qty", color = onSurface.copy(alpha = 0.6f)) },
                        modifier      = Modifier.weight(0.4f),
                        singleLine    = true,
                        shape         = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors        = nutriTextFieldColors()
                    )
                    
                    Button(
                        onClick  = viewModel::addMeal,
                        modifier = Modifier.height(56.dp).weight(0.6f),
                        shape    = RoundedCornerShape(16.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color.Black),
                        enabled  = state.selectedFood != null && state.quantityInput.isNotEmpty()
                    ) {
                        Text("Save", fontWeight = FontWeight.Black)
                    }
                }
            }

            // --- Projected Impact (Live Preview) ---
            if (state.selectedFood != null && state.quantityInput.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(16.dp),
                    colors   = CardDefaults.cardColors(containerColor = primary.copy(alpha = 0.1f)),
                    border   = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(primary.copy(alpha = 0.2f), Color.Transparent)))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Projected Impact", style = MaterialTheme.typography.labelSmall, color = primary)
                            Text("+${state.liveNutrition.calories.toInt()} kcal", style = MaterialTheme.typography.titleMedium, color = onBackground, fontWeight = FontWeight.Bold)
                        }
                        VerticalDivider(Modifier.height(30.dp).padding(horizontal = 12.dp), color = primary.copy(alpha = 0.2f))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MiniMacroTag("P", "${state.liveNutrition.protein.toInt()}g", tertiary)
                            MiniMacroTag("F", "${state.liveNutrition.fat.toInt()}g", secondary)
                            MiniMacroTag("Fb", "${state.liveNutrition.fibre.toInt()}g", primary)
                        }
                    }
                }
            }

            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 4.dp))
            }

            // --- Today's Log ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Today's Log", style = MaterialTheme.typography.titleLarge, color = onBackground, fontWeight = FontWeight.Black)
                    Text("${state.meals.size} items tracked", style = MaterialTheme.typography.labelSmall, color = onSurface.copy(alpha = 0.6f))
                }
                if (state.meals.isNotEmpty()) {
                    TextButton(onClick = viewModel::clearAllMeals) {
                        Text("Clear All", color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                    }
                }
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
                            Text("Hungry? Start logging!", color = onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MealItemCard(item: MealItem, onDelete: () -> Unit) {
    val nutrition = calculateNutrition(item.food, item.quantity)
    val totalCals = nutrition.calories.toInt()
    
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surface = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val error = MaterialTheme.colorScheme.error

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(24.dp),
        colors   = CardDefaults.cardColors(containerColor = surface.copy(alpha = 0.4f)),
        border   = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(surfaceVariant.copy(alpha = 0.1f), Color.Transparent)))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(surfaceVariant.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (item.food.unit == "piece") "🥚" else "🥗", fontSize = 22.sp)
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.food.name, style = MaterialTheme.typography.titleMedium, color = onBackground, fontWeight = FontWeight.Black, maxLines = 1)
                    Text("${if (item.quantity % 1.0 == 0.0) item.quantity.toInt() else item.quantity} ${item.food.unit}", style = MaterialTheme.typography.labelSmall, color = onSurface.copy(alpha = 0.6f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$totalCals", style = MaterialTheme.typography.titleLarge, color = primary, fontWeight = FontWeight.Black)
                    Text("kcal", style = MaterialTheme.typography.labelSmall, color = onSurface.copy(alpha = 0.4f))
                }
                Spacer(Modifier.width(12.dp))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = error.copy(alpha = 0.4f), modifier = Modifier.size(18.dp))
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().background(surfaceVariant.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).padding(8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MiniMacroInfo("Prot", "${nutrition.protein.toInt()}g", tertiary)
                MiniMacroInfo("Fat",  "${nutrition.fat.toInt()}g", secondary)
                MiniMacroInfo("Fib",  "${nutrition.fibre.toInt()}g", primary)
            }
        }
    }
}

@Composable
fun MiniMacroInfo(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
        Spacer(Modifier.width(4.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MiniMacroTag(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
    }
}

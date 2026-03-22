package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.health.nutripro.domain.model.Food
import com.health.nutripro.presentation.viewmodel.FoodViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodDatabaseScreen(
    viewModel : FoodViewModel,
    onBack    : () -> Unit
) {
    val foods by viewModel.foods.collectAsState()
    val form  by viewModel.form.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val units = listOf("g", "ml", "piece")

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Food Library", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick           = { viewModel.resetForm(); showSheet = true },
                containerColor    = colorScheme.primary,
                contentColor      = Color.Black,
                shape             = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add food")
            }
        },
        containerColor = colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // --- Search Bar ---
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearchChange,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                placeholder = { Text("Search foods...", color = colorScheme.onSurface.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colorScheme.primary) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface,
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    focusedTextColor = colorScheme.onBackground,
                    unfocusedTextColor = colorScheme.onBackground
                )
            )

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                modifier            = Modifier.fillMaxSize(),
                contentPadding      = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(foods) { food ->
                    FoodCard(
                        food     = food,
                        onEdit   = { viewModel.startEdit(food); showSheet = true },
                        onDelete = { viewModel.deleteFood(food) }
                    )
                }
                if (foods.isEmpty()) {
                    item {
                        Column(
                            modifier         = Modifier.fillParentMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🥦", fontSize = 48.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No foods found", color = colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
                            Text("Try a different search or add one!", color = colorScheme.onSurface.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false; viewModel.resetForm() },
            sheetState = sheetState,
            containerColor = colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colorScheme.surfaceVariant) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (form.isEditing) "Edit Food Item" else "New Food Item",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                NutriTextField(value = form.name, label = "Food Name", onValueChange = viewModel::onNameChange)
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded         = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier         = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value         = form.unit,
                            onValueChange = {},
                            readOnly      = true,
                            label         = { Text("Unit", color = colorScheme.onSurface) },
                            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier      = Modifier.fillMaxWidth().menuAnchor(),
                            shape         = RoundedCornerShape(12.dp),
                            colors        = nutriTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded         = expanded,
                            onDismissRequest = { expanded = false },
                            modifier         = Modifier.background(colorScheme.surface)
                        ) {
                            units.forEach { unit ->
                                DropdownMenuItem(
                                    text    = { Text(unit, color = colorScheme.onBackground) },
                                    onClick = { viewModel.onUnitChange(unit); expanded = false }
                                )
                            }
                        }
                    }
                    NutriTextField(
                        value = form.quantity, 
                        label = "Base Qty",   
                        onValueChange = viewModel::onQuantityChange, 
                        isNumeric = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NutriTextField(value = form.calories, label = "Calories", onValueChange = viewModel::onCaloriesChange, isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.price,    label = "Price (₹)", onValueChange = viewModel::onPriceChange,    isNumeric = true, modifier = Modifier.weight(1f))
                }

                Text("Nutritional Breakdown (per base qty)", style = MaterialTheme.typography.labelMedium, color = colorScheme.primary)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NutriTextField(value = form.protein,  label = "Prot (g)", onValueChange = viewModel::onProteinChange,  isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fat,      label = "Fat (g)",  onValueChange = viewModel::onFatChange,      isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fibre,    label = "Fib (g)",  onValueChange = viewModel::onFibreChange,    isNumeric = true, modifier = Modifier.weight(1f))
                }

                if (form.error != null) {
                    Text(form.error!!, color = colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        viewModel.saveFood()
                        if (viewModel.form.value.error == null) showSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary, contentColor = Color.Black)
                ) {
                    Text("Save Food Item", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun FoodCard(food: Food, onEdit: () -> Unit, onDelete: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = colorScheme.surface.copy(alpha = 0.5f)),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(colorScheme.surfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (food.unit == "piece") "🥚" else "🥗", fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(food.name, style = MaterialTheme.typography.titleMedium, color = colorScheme.onBackground, fontWeight = FontWeight.Bold)
                    Text("${food.quantity}${food.unit} Base", style = MaterialTheme.typography.labelSmall, color = colorScheme.onSurface.copy(alpha = 0.6f))
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = colorScheme.error.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroTag("Cal", "${food.calories.toInt()}", colorScheme.primary)
                MacroTag("P", "${food.protein}g", colorScheme.tertiary)
                MacroTag("F", "${food.fat}g", colorScheme.secondary)
                MacroTag("Fb", "${food.fibre}g", colorScheme.primary)
                Text("₹${food.price}", style = MaterialTheme.typography.titleMedium, color = colorScheme.onBackground, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun MacroTag(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NutriTextField(
    value         : String,
    label         : String,
    onValueChange : (String) -> Unit,
    isNumeric     : Boolean = false,
    modifier      : Modifier = Modifier
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)) },
        modifier      = modifier.fillMaxWidth(),
        singleLine    = true,
        shape         = RoundedCornerShape(12.dp),
        keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        colors        = nutriTextFieldColors()
    )
}

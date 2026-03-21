package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    var showForm by remember { mutableStateOf(false) }

    val units = listOf("g", "ml", "piece")

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Food Database", color = OnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick           = { viewModel.resetForm(); showForm = true },
                containerColor    = Primary,
                contentColor      = Color.Black
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add food")
            }
        },
        containerColor = BackgroundDark
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            LazyColumn(
                modifier            = Modifier.fillMaxSize(),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(foods) { food ->
                    FoodCard(
                        food     = food,
                        onEdit   = { viewModel.startEdit(food); showForm = true },
                        onDelete = { viewModel.deleteFood(food) }
                    )
                }
                if (foods.isEmpty()) {
                    item {
                        Box(
                            modifier         = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No foods yet. Tap + to add one.", color = OnSurface)
                        }
                    }
                }
            }
        }
    }

    // Bottom-sheet style form dialog
    if (showForm) {
        AlertDialog(
            onDismissRequest  = { showForm = false; viewModel.resetForm() },
            containerColor    = SurfaceDark,
            title             = { Text(if (form.isEditing) "Edit Food" else "Add Food", color = OnBackground) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NutriTextField(value = form.name,     label = "Name",     onValueChange = viewModel::onNameChange)
                    // Unit dropdown
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded         = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value         = form.unit,
                            onValueChange = {},
                            readOnly      = true,
                            label         = { Text("Unit", color = OnSurface) },
                            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier      = Modifier.fillMaxWidth().menuAnchor(),
                            colors        = nutriTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded         = expanded,
                            onDismissRequest = { expanded = false },
                            modifier         = Modifier.background(SurfaceVariant)
                        ) {
                            units.forEach { unit ->
                                DropdownMenuItem(
                                    text    = { Text(unit, color = OnBackground) },
                                    onClick = { viewModel.onUnitChange(unit); expanded = false }
                                )
                            }
                        }
                    }
                    NutriTextField(value = form.quantity, label = "Base Quantity",   onValueChange = viewModel::onQuantityChange, isNumeric = true)
                    NutriTextField(value = form.calories, label = "Calories (kcal)", onValueChange = viewModel::onCaloriesChange, isNumeric = true)
                    NutriTextField(value = form.protein,  label = "Protein (g)",     onValueChange = viewModel::onProteinChange,  isNumeric = true)
                    NutriTextField(value = form.fat,      label = "Fat (g)",         onValueChange = viewModel::onFatChange,      isNumeric = true)
                    NutriTextField(value = form.fibre,    label = "Fibre (g)",       onValueChange = viewModel::onFibreChange,    isNumeric = true)
                    NutriTextField(value = form.price,    label = "Price (₹)",       onValueChange = viewModel::onPriceChange,    isNumeric = true)
                    if (form.error != null) {
                        Text(form.error!!, color = ErrorColor, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveFood()
                    if (viewModel.form.value.error == null) showForm = false
                }) {
                    Text("Save", color = Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false; viewModel.resetForm() }) {
                    Text("Cancel", color = OnSurface)
                }
            }
        )
    }
}

@Composable
private fun FoodCard(food: Food, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name,   style = MaterialTheme.typography.titleMedium, color = OnBackground)
                Text("${food.quantity}${food.unit} | ${food.calories.toInt()} kcal | P:${food.protein}g | ₹${food.price}", style = MaterialTheme.typography.labelMedium)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorColor)
            }
        }
    }
}

@Composable
fun NutriTextField(
    value         : String,
    label         : String,
    onValueChange : (String) -> Unit,
    isNumeric     : Boolean = false
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, color = OnSurface) },
        modifier      = Modifier.fillMaxWidth(),
        singleLine    = true,
        keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        colors        = nutriTextFieldColors()
    )
}

@Composable
fun nutriTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor     = Primary,
    unfocusedBorderColor   = SurfaceVariant,
    focusedTextColor       = OnBackground,
    unfocusedTextColor     = OnBackground,
    cursorColor            = Primary
)

package com.health.nutripro.presentation.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.window.DialogProperties
import com.health.nutripro.domain.model.Food
import com.health.nutripro.presentation.viewmodel.FoodViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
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
    
    // Safety States
    var foodToDelete by remember { mutableStateOf<Food?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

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
                shape             = RoundedCornerShape(20.dp),
                elevation         = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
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
            // --- Premium Search Bar ---
            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                color = colorScheme.surface.copy(alpha = 0.4f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.surfaceVariant.copy(alpha = 0.2f))
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = viewModel::onSearchChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search your ingredients...", color = colorScheme.onSurface.copy(alpha = 0.4f), fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(20.dp)) },
                    trailingIcon = { if(query.isNotEmpty()) IconButton(onClick = { viewModel.onSearchChange("") }) { Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp)) } },
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = colorScheme.onBackground,
                        unfocusedTextColor = colorScheme.onBackground
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier            = Modifier.fillMaxSize(),
                contentPadding      = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(foods, key = { it.id }) { food ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(500)) + expandVertically(tween(500)),
                        modifier = Modifier.animateItemPlacement()
                    ) {
                        FoodCard(
                            food     = food,
                            onEdit   = { viewModel.startEdit(food); showSheet = true },
                            onDelete = { foodToDelete = food }
                        )
                    }
                }
                
                if (foods.isEmpty()) {
                    item {
                        Column(
                            modifier         = Modifier.fillParentMaxSize().padding(bottom = 100.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                modifier = Modifier.size(80.dp),
                                color = colorScheme.primary.copy(alpha = 0.05f),
                                shape = CircleShape
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🥑", fontSize = 32.sp)
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                            Text("Library Empty", color = colorScheme.onBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                            Text("Track your custom ingredients by\nadding them to your library.", 
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = colorScheme.onSurface.copy(alpha = 0.5f), 
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Safety: Delete Confirmation ---
    foodToDelete?.let { food ->
        AlertDialog(
            onDismissRequest = { foodToDelete = null },
            title = { Text("Delete Ingredient?", fontWeight = FontWeight.Black) },
            text = { Text("Are you sure you want to remove '${food.name}'? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteFood(food); foodToDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.error)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { foodToDelete = null }) {
                    Text("Cancel", color = colorScheme.onSurface)
                }
            },
            containerColor = colorScheme.surface,
            shape = RoundedCornerShape(28.dp),
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
        )
    }

    // --- Safety: Save Success Alert ---
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = { Icon(Icons.Default.CheckCircle, null, tint = colorScheme.tertiary, modifier = Modifier.size(48.dp)) },
            title = { Text("Food Saved", fontWeight = FontWeight.Black) },
            text = { Text("Your ingredient has been successfully updated in the library.") },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.tertiary)
                ) {
                    Text("Great!", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false; viewModel.resetForm() },
            sheetState = sheetState,
            containerColor = colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = colorScheme.surfaceVariant.copy(alpha = 0.5f)) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (form.isEditing) "Refine Ingredient" else "Add New Ingredient",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )

                NutriTextField(value = form.name, label = "Identify Food (e.g. Avocado)", onValueChange = viewModel::onNameChange)
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded         = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier         = Modifier.weight(1.2f)
                    ) {
                        OutlinedTextField(
                            value         = form.unit,
                            onValueChange = {},
                            readOnly      = true,
                            label         = { Text("Unit", color = colorScheme.onSurface.copy(alpha = 0.5f)) },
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
                    NutriTextField(value = form.calories, label = "Kcal / Base", onValueChange = viewModel::onCaloriesChange, isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.price,    label = "Price (₹)", onValueChange = viewModel::onPriceChange,    isNumeric = true, modifier = Modifier.weight(1f))
                }

                Text("Nutritional Matrix", style = MaterialTheme.typography.labelLarge, color = colorScheme.primary, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NutriTextField(value = form.protein,  label = "P (g)", onValueChange = viewModel::onProteinChange,  isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fat,      label = "F (g)",  onValueChange = viewModel::onFatChange,      isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fibre,    label = "Fb (g)",  onValueChange = viewModel::onFibreChange,    isNumeric = true, modifier = Modifier.weight(1f))
                }

                if (form.error != null) {
                    Text(form.error!!, color = colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp))
                }

                Button(
                    onClick = {
                        viewModel.saveFood()
                        if (viewModel.form.value.error == null) {
                            showSheet = false
                            showSuccessDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary, contentColor = Color.Black)
                ) {
                    Text(if (form.isEditing) "Apply Changes" else "Save Food", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun FoodCard(food: Food, onEdit: () -> Unit, onDelete: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val isHighProtein = food.protein > 15.0 // Expertise rule: >15g per unit is high
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(24.dp),
        colors   = CardDefaults.cardColors(containerColor = colorScheme.surface.copy(alpha = 0.5f)),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(colorScheme.surfaceVariant.copy(alpha = 0.3f), Color.Transparent))
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    color = colorScheme.primary.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (food.unit == "piece") "🥚" else if(food.unit == "ml") "🥛" else "🥗", fontSize = 24.sp)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium, color = colorScheme.onBackground, fontWeight = FontWeight.Black)
                        if (isHighProtein) {
                            Surface(color = colorScheme.tertiary.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
                                Text("HIGH P", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = colorScheme.tertiary, fontWeight = FontWeight.Black, fontSize = 9.sp)
                            }
                        }
                    }
                    Text("${food.quantity}${food.unit} Serving", style = MaterialTheme.typography.labelSmall, color = colorScheme.onSurface.copy(alpha = 0.5f))
                }
                
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = colorScheme.error.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MacroSubTag("${food.calories.toInt()}", "kcal", colorScheme.onBackground)
                    MacroSubTag("${food.protein}g", "Protein", colorScheme.tertiary)
                    MacroSubTag("${food.fat}g", "Fat", colorScheme.secondary)
                }
                
                Text(
                    "₹${food.price}", 
                    style = MaterialTheme.typography.titleLarge, 
                    color = colorScheme.primary, 
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun MacroSubTag(value: String, label: String, color: Color) {
    Column {
        Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Black)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), fontSize = 10.sp)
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
        label         = { Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)) },
        modifier      = modifier.fillMaxWidth(),
        singleLine    = true,
        shape         = RoundedCornerShape(14.dp),
        keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        colors        = nutriTextFieldColors()
    )
}

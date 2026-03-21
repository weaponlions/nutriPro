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

    val units = listOf("g", "ml", "piece")

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Food Library", color = OnBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick           = { viewModel.resetForm(); showSheet = true },
                containerColor    = Primary,
                contentColor      = Color.Black,
                shape             = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add food")
            }
        },
        containerColor = BackgroundDark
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
                placeholder = { Text("Search foods...", color = OnSurface.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = Primary) }, // Use a search icon if available, using Edit as placeholder if Search not imported
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = SurfaceVariant.copy(alpha = 0.3f),
                    focusedTextColor = OnBackground,
                    unfocusedTextColor = OnBackground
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
                        Box(
                            modifier         = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🥦", fontSize = 48.sp)
                                Spacer(Modifier.height(16.dp))
                                Text("No foods found", color = OnSurface, style = MaterialTheme.typography.titleMedium)
                                Text("Try a different search or add one!", color = OnSurface.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                            }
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
            containerColor = SurfaceDark,
            dragHandle = { BottomSheetDefaults.DragHandle(color = SurfaceVariant) }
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
                    color = OnBackground,
                    fontWeight = FontWeight.Bold
                )

                NutriTextField(value = form.name, label = "Food Name", onValueChange = viewModel::onNameChange)
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Unit dropdown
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
                            label         = { Text("Unit", color = OnSurface) },
                            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier      = Modifier.fillMaxWidth().menuAnchor(),
                            shape         = RoundedCornerShape(12.dp),
                            colors        = nutriTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded         = expanded,
                            onDismissRequest = { expanded = false },
                            modifier         = Modifier.background(SurfaceDark)
                        ) {
                            units.forEach { unit ->
                                DropdownMenuItem(
                                    text    = { Text(unit, color = OnBackground) },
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

                Text("Nutritional Breakdown (per base qty)", style = MaterialTheme.typography.labelMedium, color = Primary)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NutriTextField(value = form.protein,  label = "Prot (g)", onValueChange = viewModel::onProteinChange,  isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fat,      label = "Fat (g)",  onValueChange = viewModel::onFatChange,      isNumeric = true, modifier = Modifier.weight(1f))
                    NutriTextField(value = form.fibre,    label = "Fib (g)",  onValueChange = viewModel::onFibreChange,    isNumeric = true, modifier = Modifier.weight(1f))
                }

                if (form.error != null) {
                    Text(form.error!!, color = ErrorColor, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        viewModel.saveFood()
                        if (viewModel.form.value.error == null) showSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.Black)
                ) {
                    Text("Save Food Item", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun FoodCard(food: Food, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        colors   = CardDefaults.cardColors(containerColor = SurfaceDark.copy(alpha = 0.5f)),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SurfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🍎", fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(food.name, style = MaterialTheme.typography.titleMedium, color = OnBackground, fontWeight = FontWeight.Bold)
                    Text("${food.quantity}${food.unit} Base", style = MaterialTheme.typography.labelSmall, color = OnSurface.copy(alpha = 0.6f))
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = OnSurface.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorColor.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MacroTag("Cal", "${food.calories.toInt()}", Primary)
                MacroTag("P", "${food.protein}g", Color(0xFF38BDF8))
                MacroTag("F", "${food.fat}g", Gold)
                MacroTag("Fb", "${food.fibre}g", Color(0xFF4ADE80))
                Text("₹${food.price}", style = MaterialTheme.typography.titleMedium, color = OnBackground, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun MacroTag(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurface.copy(alpha = 0.5f))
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
        label         = { Text(label, color = OnSurface.copy(alpha = 0.7f)) },
        modifier      = modifier.fillMaxWidth(),
        singleLine    = true,
        shape         = RoundedCornerShape(12.dp),
        keyboardOptions = if (isNumeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions.Default,
        colors        = nutriTextFieldColors()
    )
}

@Composable
fun nutriTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark.copy(alpha = 0.5f),
    focusedBorderColor     = Primary,
    unfocusedBorderColor   = SurfaceVariant.copy(alpha = 0.2f),
    focusedTextColor       = OnBackground,
    unfocusedTextColor     = OnBackground,
    cursorColor            = Primary
)

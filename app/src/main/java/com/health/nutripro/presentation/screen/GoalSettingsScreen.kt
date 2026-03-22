package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.health.nutripro.presentation.viewmodel.GoalViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingsScreen(
    viewModel: GoalViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colorScheme = MaterialTheme.colorScheme
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Goals", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Customize your nutritional targets to see them on the dashboard.",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            NutriTextField(value = state.calorie, label = "Calorie Goal (kcal)", onValueChange = viewModel::onCalorieChange, isNumeric = true)
            NutriTextField(value = state.protein, label = "Protein Goal (g)",    onValueChange = viewModel::onProteinChange, isNumeric = true)
            NutriTextField(value = state.fat,     label = "Fat Goal (g)",        onValueChange = viewModel::onFatChange,     isNumeric = true)
            NutriTextField(value = state.fiber,   label = "Fiber Goal (g)",      onValueChange = viewModel::onFiberChange,   isNumeric = true)

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.saveGoals()
                    showDialog = true
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary, contentColor = Color.Black)
            ) {
                Text("Save Goals", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { /* Prevent dismissal on outside touch */ },
            confirmButton = {
                TextButton(onClick = { 
                    showDialog = false
                    onBack() // Navigate back to Dashboard (Home)
                }) {
                    Text("OK", color = colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = { Text("Goals Updated", fontWeight = FontWeight.Black) },
            text = { Text("Your daily nutritional targets have been saved successfully.") },
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

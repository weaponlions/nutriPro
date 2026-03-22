package com.health.nutripro.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.presentation.viewmodel.DashboardViewModel
import com.health.nutripro.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptimizationScreen(
    viewModel : DashboardViewModel,
    onBack    : () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val ranked = state.optimizedFoods
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Cost Optimization", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.surface)
            )
        },
        containerColor = colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Protein / ₹ Ranking", style = MaterialTheme.typography.titleLarge, color = colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("Best protein per rupee at the top.", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurface.copy(alpha = 0.7f))
            Spacer(Modifier.height(4.dp))

            if (ranked.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Add foods in the Food Database to see rankings.", color = colorScheme.onSurface)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(ranked) { index, (food, ratio) ->
                        val medalColor = when (index) {
                            0    -> colorScheme.secondary // Gold equivalent for #1
                            1    -> Color(0xFFCBD5E1) // Silver
                            2    -> Color(0xFFCD7F32) // Bronze
                            else -> colorScheme.onSurface.copy(alpha = 0.5f)
                        }
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(20.dp),
                            colors   = CardDefaults.cardColors(containerColor = colorScheme.surface.copy(alpha = 0.5f)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(colorScheme.surfaceVariant.copy(alpha = 0.2f), Color.Transparent)))
                        ) {
                            Row(
                                modifier          = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text       = "#${index + 1}",
                                    fontSize   = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color      = medalColor
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name,  color = colorScheme.onBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("${food.quantity}${food.unit} | P: ${food.protein}g | ₹${food.price}", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text       = "%.2f".format(ratio),
                                        color      = colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize   = 18.sp
                                    )
                                    Text("P / ₹", style = MaterialTheme.typography.labelSmall, color = colorScheme.primary.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

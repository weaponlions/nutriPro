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

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Cost Optimization", color = OnBackground) },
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
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Protein / ₹ Ranking", style = MaterialTheme.typography.titleLarge, color = Primary)
            Text("Best protein per rupee at the top.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))

            if (ranked.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Add foods in the Food Database to see rankings.", color = OnSurface)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(ranked) { index, (food, ratio) ->
                        val medalColor = when (index) {
                            0    -> Gold
                            1    -> Color(0xFFCBD5E1) // silver
                            2    -> Color(0xFFCD7F32) // bronze
                            else -> OnSurface
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape    = RoundedCornerShape(12.dp),
                            colors   = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Row(
                                modifier          = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text       = "#${index + 1}",
                                    fontSize   = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = medalColor
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name,  color = OnBackground, fontWeight = FontWeight.Medium)
                                    Text("${food.unit} | P: ${food.protein}g | ₹${food.price}", style = MaterialTheme.typography.labelMedium)
                                }
                                Text(
                                    text       = "%.2f P/₹".format(ratio),
                                    color      = Primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize   = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

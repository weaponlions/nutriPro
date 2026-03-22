package com.health.nutripro.presentation.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.presentation.components.NutriBarChart
import com.health.nutripro.presentation.viewmodel.HistoryRange
import com.health.nutripro.presentation.viewmodel.HistoryViewModel
import com.health.nutripro.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Analytics", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Range Selector (Premium High-Contrast)
            HistoryRangeSelector(
                selectedRange = state.range,
                onRangeSelect  = viewModel::setRange
            )

            // Dynamic Analytics Card with Premium Border & Glow
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(28.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(colorScheme.surfaceVariant.copy(alpha = 0.3f), Color.Transparent))
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = if (state.range == HistoryRange.D7 || state.range == HistoryRange.D30) "Daily Calorie Flow" else "Monthly Consistency",
                            style      = MaterialTheme.typography.titleMedium,
                            color      = colorScheme.onBackground,
                            fontWeight = FontWeight.Black
                        )
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = colorScheme.onSurface.copy(alpha = 0.3f))
                    }
                    
                    Spacer(Modifier.height(20.dp))
                    
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                        if (state.isLoading) {
                            CircularProgressIndicator(color = colorScheme.primary, modifier = Modifier.align(Alignment.Center).size(32.dp))
                        } else {
                            // Goal Line Reference
                            val goalLabel = if (state.displayData.isNotEmpty()) state.displayData.last().goal.calorie.toInt().toString() else "0"
                            Column {
                                Box(modifier = Modifier.weight(1f)) {
                                    // Target Line Overlay
                                    Divider(
                                        modifier = Modifier.padding(top = 40.dp).fillMaxWidth(),
                                        color = colorScheme.onSurface.copy(alpha = 0.05f),
                                        thickness = 1.dp
                                    )
                                    
                                    val chartScrollState = rememberScrollState()
                                    Row(modifier = Modifier.horizontalScroll(chartScrollState).fillMaxSize()) {
                                        NutriBarChart(
                                            history = state.displayData,
                                            selectedDate = state.selectedDay?.date ?: "",
                                            onDateSelect = viewModel::selectDay,
                                            modifier = when(state.range) {
                                                HistoryRange.D30 -> Modifier.width(900.dp)
                                                HistoryRange.M6, HistoryRange.Y1, HistoryRange.ALL -> Modifier.fillMaxWidth()
                                                else -> Modifier.fillMaxWidth()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Context-Aware Metadata with Advanced Transitions
            AnimatedContent(
                targetState = state.selectedDay to state.isLoading,
                transitionSpec = { fadeIn() with fadeOut() }
            ) { (day, loading) ->
                if (!loading) {
                    DailySnapshotDetail(day, state.range, colorScheme)
                }
            }
        }
    }
}

@Composable
fun HistoryRangeSelector(
    selectedRange: HistoryRange,
    onRangeSelect : (HistoryRange) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    
    Row(
        modifier = Modifier.fillMaxWidth().background(colorScheme.surface.copy(alpha = 0.3f), RoundedCornerShape(16.dp)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HistoryRange.values().forEach { range ->
            val isSelected = selectedRange == range
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onRangeSelect(range) },
                color = if (isSelected) colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.height(36.dp)) {
                    Text(
                        text = range.title,
                        color = if (isSelected) Color.Black else colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun DailySnapshotDetail(day: com.health.nutripro.domain.model.DailyHistory?, range: HistoryRange, colorScheme: ColorScheme) {
    if (day == null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surface.copy(alpha = 0.2f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(40.dp).background(colorScheme.primary.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Tap a ${if (range == HistoryRange.D7 || range == HistoryRange.D30) "bar" else "month"} to see precise macro breakdown.", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        return
    }

    val formattedDate = remember(day.date) {
        try {
            if (day.date.length == 7) { // Month format YYYY-MM
                val date = LocalDate.parse(day.date + "-01")
                date.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH))
            } else { // Day format YYYY-MM-DD
                val date = LocalDate.parse(day.date)
                date.format(DateTimeFormatter.ofPattern("EEE, dd MMM", Locale.ENGLISH))
            }
        } catch (e: Exception) { day.date }
    }

    val isOverGoal = day.totals.calories > day.goal.calorie + 100
    val isOnTarget = day.totals.calories in (day.goal.calorie - 200)..(day.goal.calorie + 100)

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(formattedDate, style = MaterialTheme.typography.titleLarge, color = colorScheme.onBackground, fontWeight = FontWeight.Black)
                Text(
                    if (range == HistoryRange.D7 || range == HistoryRange.D30) "Daily Performance" else "Monthly Average",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            
            Surface(
                color = when {
                    isOnTarget -> colorScheme.tertiary.copy(alpha = 0.1f)
                    isOverGoal -> colorScheme.error.copy(alpha = 0.1f)
                    else -> colorScheme.primary.copy(alpha = 0.1f)
                },
                shape = CircleShape
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (isOnTarget) Icons.Default.CheckCircle else if (isOverGoal) Icons.Default.Warning else Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = if (isOnTarget) colorScheme.tertiary else if (isOverGoal) colorScheme.error else colorScheme.primary
                    )
                    Text(
                        if (isOnTarget) "ON TARGET" else if (isOverGoal) "SURPLUS" else "DEFICIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnTarget) colorScheme.tertiary else if (isOverGoal) colorScheme.error else colorScheme.primary,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatChip("Protein", "${day.totals.protein.toInt()}g", colorScheme.tertiary, Modifier.weight(1f))
            StatChip("Fat", "${day.totals.fat.toInt()}g", colorScheme.secondary, Modifier.weight(1f))
            StatChip("Fiber", "${day.totals.fibre.toInt()}g", colorScheme.primary, Modifier.weight(1f))
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${day.totals.calories.toInt()}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )
                Text(" kcal", style = MaterialTheme.typography.bodyMedium, color = colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.weight(1f))
                Text("of ${day.goal.calorie.toInt()} kcal goal", style = MaterialTheme.typography.labelMedium, color = colorScheme.onSurface.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.15f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.8f), fontWeight = FontWeight.Bold, fontSize = 10.sp)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Black)
        }
    }
}

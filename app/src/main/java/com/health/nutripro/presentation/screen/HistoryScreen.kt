package com.health.nutripro.presentation.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.health.nutripro.presentation.components.NutriLineChart
import com.health.nutripro.presentation.components.NutriPieChart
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
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val selectedDate = java.time.Instant.ofEpochMilli(ms)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                        viewModel.setCustomDateRange(selectedDate, LocalDate.now())
                    }
                    showDatePicker = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Analytics", color = colorScheme.onBackground, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = colorScheme.onBackground)
                    }
                },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Filter by Date", tint = colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
            )
        },
        containerColor = colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
        ) {
            item {
                // Range Selector (Premium High-Contrast)
                HistoryRangeSelector(
                    selectedRange = state.range,
                    onRangeSelect  = { range ->
                        if (range == HistoryRange.CUSTOM) showDatePicker = true
                        else viewModel.setRange(range)
                    }
                )
            }

            item {
                // Progress Report Card
                ProgressReportSection(state.aggregateStats, colorScheme)
            }

            item {
                // Charts Section (Multi-Chart View)
                AnalyticsChartCard(state, viewModel, colorScheme)
            }

            item {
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
}

@Composable
fun ProgressReportSection(stats: com.health.nutripro.presentation.viewmodel.AggregateStats, colorScheme: ColorScheme) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Progress Report", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                ReportStat("Avg Daily", "${stats.avgCalories.toInt()} kcal", colorScheme.primary)
                ReportStat("Success Rate", "${(stats.completionRate * 100).toInt()}%", colorScheme.tertiary)
                ReportStat("Active Days", "${stats.activeDays}", colorScheme.secondary)
            }
        }
    }
}

@Composable
fun ReportStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}

@Composable
fun AnalyticsChartCard(
    state: com.health.nutripro.presentation.viewmodel.HistoryState,
    viewModel: com.health.nutripro.presentation.viewmodel.HistoryViewModel,
    colorScheme: ColorScheme
) {
    var selectedChart by remember { mutableStateOf(0) } // 0: Bar, 1: Line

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
                Column {
                    Text(
                        text       = if (selectedChart == 0) "Calorie Distribution" else "Trend Analysis",
                        style      = MaterialTheme.typography.titleMedium,
                        color      = colorScheme.onBackground,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = if (state.range == HistoryRange.D7 || state.range == HistoryRange.D30) "Daily Flow" else "Monthly Consistency",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                
                // Chart Toggle
                Row(modifier = Modifier.background(colorScheme.surfaceVariant.copy(alpha = 0.3f), CircleShape).padding(4.dp)) {
                    ChartToggleIcon(isSelected = selectedChart == 0, onClick = { selectedChart = 0 }, icon = "📊")
                    ChartToggleIcon(isSelected = selectedChart == 1, onClick = { selectedChart = 1 }, icon = "📈")
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = colorScheme.primary, modifier = Modifier.align(Alignment.Center).size(32.dp))
                } else {
                    Crossfade(targetState = selectedChart) { chart ->
                        when(chart) {
                            0 -> {
                                val chartScrollState = rememberScrollState()
                                val isScrollable = state.range == HistoryRange.D30 || (state.range == HistoryRange.CUSTOM && state.displayData.size > 7)
                                Row(
                                    modifier = if (isScrollable) 
                                        Modifier.horizontalScroll(chartScrollState).fillMaxSize()
                                    else 
                                        Modifier.fillMaxSize()
                                ) {
                                    NutriBarChart(
                                        history = state.displayData,
                                        selectedDate = state.selectedDay?.date ?: "",
                                        onDateSelect = viewModel::selectDay,
                                        modifier = if (isScrollable) Modifier.width((state.displayData.size * 30).dp) else Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            1 -> {
                                NutriLineChart(history = state.displayData, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChartToggleIcon(isSelected: Boolean, onClick: () -> Unit, icon: String) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = 14.sp)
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            NutriPieChart(nutrition = day.totals, modifier = Modifier.weight(1f))
            
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MacroStatRow("Protein", "${day.totals.protein.toInt()}g", colorScheme.tertiary)
                MacroStatRow("Fat", "${day.totals.fat.toInt()}g", colorScheme.secondary)
                MacroStatRow("Fiber", "${day.totals.fibre.toInt()}g", colorScheme.primary)
            }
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
fun MacroStatRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

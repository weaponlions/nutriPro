package com.health.nutripro.presentation.components

import com.health.nutripro.domain.model.DailyHistory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.ui.theme.*

@Composable
fun CircularMacroProgress(
    current: Double,
    target: Double = 2500.0,
    size: Dp = 200.dp,
    strokeWidth: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val sweepAngle by animateFloatAsState(
        targetValue = (current / target).toFloat().coerceIn(0f, 1f) * 360f,
        animationSpec = tween(durationMillis = 1500)
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            // Background Circle
            drawCircle(
                color = SurfaceVariant.copy(alpha = 0.3f),
                style = Stroke(width = strokeWidth.toPx())
            )
            // Progress Arc
            drawArc(
                brush = Brush.sweepGradient(listOf(Primary, Color(0xFF4ADE80), Primary)),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = current.toInt().toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = OnBackground,
                fontSize = 36.sp
            )
            Text(
                text = "kcal consumed",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    current: Double,
    target: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (current / target).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1200)
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = OnBackground)
            Text(
                "%.1f / %.1f g".format(current, target),
                style = MaterialTheme.typography.labelSmall,
                color = OnSurface
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(SurfaceVariant.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun NavCard(
    title: String,
    description: String,
    icon: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SurfaceVariant, Color.Transparent)))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(icon, fontSize = 24.sp)
            Text(title, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.labelSmall, color = OnSurface, maxLines = 1)
        }
    }
}

@Composable
fun NutriBarChart(
    history: List<DailyHistory>,
    selectedDate: String,
    onDateSelect: (DailyHistory) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxCalories = (history.maxOfOrNull { it.totals.calories } ?: 2500.0).coerceAtLeast(2500.0)
    
    Row(
        modifier = modifier.fillMaxWidth().height(180.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        history.forEach { day ->
            val isSelected = day.date == selectedDate
            val barHeight by animateFloatAsState(
                targetValue = (day.totals.calories / maxCalories).toFloat().coerceIn(0.01f, 1f),
                animationSpec = tween(durationMillis = 1000)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onDateSelect(day) }
            ) {
                Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.weight(1f)) {
                    // Goal Line Shadow (Vertical Guide)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(OnSurface.copy(alpha = 0.05f))
                    )
                    
                    // The Bar
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(barHeight)
                            .width(16.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                brush = if (isSelected) 
                                    Brush.verticalGradient(listOf(Primary, Color(0xFF4ADE80)))
                                else 
                                    Brush.verticalGradient(listOf(SurfaceVariant, SurfaceVariant.copy(alpha = 0.5f)))
                            )
                    )
                }
                Text(
                    text = day.date.takeLast(2), // Just the day number
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) Primary else OnSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

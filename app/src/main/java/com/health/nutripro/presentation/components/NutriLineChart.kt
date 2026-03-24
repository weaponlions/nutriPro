package com.health.nutripro.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.health.nutripro.domain.model.DailyHistory

@Composable
fun NutriLineChart(
    history: List<DailyHistory>,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val primary = colorScheme.primary
    val surfaceVariant = colorScheme.surfaceVariant
    
    val maxCal = (history.maxOfOrNull { it.totals.calories } ?: 2500.0).coerceAtLeast(2500.0)
    val goalCal = history.lastOrNull()?.goal?.calorie ?: 2500.0

    Canvas(modifier = modifier.fillMaxWidth().height(150.dp)) {
        val width = size.width
        val height = size.height
        val spacing = width / (history.size - 1).coerceAtLeast(1)
        
        val points = history.mapIndexed { index, day ->
            Offset(
                x = index * spacing,
                y = height - (day.totals.calories / maxCal).toFloat() * height
            )
        }

        // Draw Goal Line (Dashed)
        val goalY = height - (goalCal / maxCal).toFloat() * height
        drawLine(
            color = colorScheme.onSurface.copy(alpha = 0.2f),
            start = Offset(0f, goalY),
            end = Offset(width, goalY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )

        // Draw Gradient Area
        if (points.isNotEmpty()) {
            val fillPath = Path().apply {
                moveTo(points.first().x, height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.3f), Color.Transparent)
                )
            )

            // Draw Line
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = strokePath,
                color = primary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            
            // Draw Points
            points.forEach { point ->
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = point
                )
                drawCircle(
                    color = primary,
                    radius = 4.dp.toPx(),
                    center = point,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

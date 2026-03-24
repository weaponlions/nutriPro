package com.health.nutripro.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.domain.model.Nutrition

@Composable
fun NutriPieChart(
    nutrition: Nutrition,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    strokeWidth: Dp = 16.dp
) {
    val totalMacros = (nutrition.protein + nutrition.fat + nutrition.fibre).coerceAtLeast(1.0)
    
    val proteinAngle = (nutrition.protein / totalMacros).toFloat() * 360f
    val fatAngle = (nutrition.fat / totalMacros).toFloat() * 360f
    val fiberAngle = (nutrition.fibre / totalMacros).toFloat() * 360f

    val animProtein by animateFloatAsState(targetValue = proteinAngle, animationSpec = tween(1000))
    val animFat by animateFloatAsState(targetValue = fatAngle, animationSpec = tween(1000))
    val animFiber by animateFloatAsState(targetValue = fiberAngle, animationSpec = tween(1000))

    val colorScheme = MaterialTheme.colorScheme
    
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val innerRadius = (size.toPx() - strokeWidth.toPx()) / 2
            
            // Protein
            drawArc(
                color = colorScheme.tertiary,
                startAngle = -90f,
                sweepAngle = animProtein,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            
            // Fat
            drawArc(
                color = colorScheme.secondary,
                startAngle = -90f + animProtein,
                sweepAngle = animFat,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
            
            // Fiber
            drawArc(
                color = colorScheme.primary,
                startAngle = -90f + animProtein + animFat,
                sweepAngle = animFiber,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${nutrition.calories.toInt()}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground
            )
            Text(
                text = "kcal",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

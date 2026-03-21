package com.health.nutripro.presentation.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.health.nutripro.ui.theme.BackgroundDark
import com.health.nutripro.ui.theme.Primary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var alpha by remember { mutableFloatStateOf(0f) }
    val animatedAlpha by animateFloatAsState(
        targetValue   = alpha,
        animationSpec = tween(durationMillis = 900),
        label         = "splashFade"
    )

    LaunchedEffect(Unit) {
        alpha = 1f
        delay(2000)
        onFinished()
    }

    Box(
        modifier          = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment  = Alignment.Center
    ) {
        Column(
            modifier            = Modifier.alpha(animatedAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo icon placeholder — bold "N" letter mark
            Box(
                modifier         = Modifier
                    .size(96.dp)
                    .background(Primary, shape = androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "N",
                    color      = Color.Black,
                    fontSize   = 52.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text      = "NutriPro",
                style     = MaterialTheme.typography.displayLarge,
                color     = Primary
            )
            Text(
                text  = "Your Offline Nutrition Tracker",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

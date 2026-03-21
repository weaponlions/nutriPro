package com.health.nutripro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.health.nutripro.presentation.navigation.AppNavigation
import com.health.nutripro.ui.theme.NutriProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriProTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
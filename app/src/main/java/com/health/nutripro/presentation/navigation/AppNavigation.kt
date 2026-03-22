package com.health.nutripro.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.health.nutripro.presentation.screen.DashboardScreen
import com.health.nutripro.presentation.screen.FoodDatabaseScreen
import com.health.nutripro.presentation.screen.MealPlannerScreen
import com.health.nutripro.presentation.screen.OptimizationScreen
import com.health.nutripro.presentation.screen.SplashScreen
import com.health.nutripro.presentation.screen.GoalSettingsScreen
import com.health.nutripro.presentation.screen.HistoryScreen
import com.health.nutripro.presentation.screen.ThemeSelectorScreen
import com.health.nutripro.presentation.viewmodel.DashboardViewModel
import com.health.nutripro.presentation.viewmodel.FoodViewModel
import com.health.nutripro.presentation.viewmodel.MealViewModel
import com.health.nutripro.presentation.viewmodel.GoalViewModel
import com.health.nutripro.presentation.viewmodel.HistoryViewModel
import com.health.nutripro.presentation.viewmodel.ThemeViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController    = navController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.DASHBOARD) {
            val vm: DashboardViewModel = viewModel()
            DashboardScreen(
                viewModel      = vm,
                onFoodDb       = { navController.navigate(Routes.FOOD_DATABASE) },
                onMealPlan     = { navController.navigate(Routes.MEAL_PLANNER) },
                onOptimize     = { navController.navigate(Routes.OPTIMIZATION) },
                onGoalSettings = { navController.navigate(Routes.GOAL_SETTINGS) },
                onHistory      = { navController.navigate(Routes.HISTORY) },
                onThemeSelect  = { navController.navigate(Routes.THEME_SELECTOR) }
            )
        }

        composable(Routes.FOOD_DATABASE) {
            val vm: FoodViewModel = viewModel()
            FoodDatabaseScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.MEAL_PLANNER) {
            val vm: MealViewModel = viewModel()
            MealPlannerScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.OPTIMIZATION) {
            val vm: DashboardViewModel = viewModel()
            OptimizationScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.GOAL_SETTINGS) {
            val vm: GoalViewModel = viewModel()
            GoalSettingsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.HISTORY) {
            val vm: HistoryViewModel = viewModel()
            HistoryScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(Routes.THEME_SELECTOR) {
            val vm: ThemeViewModel = viewModel()
            ThemeSelectorScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }
    }
}

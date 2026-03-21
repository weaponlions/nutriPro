package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.GetDailyMealItemsUseCase
import com.health.nutripro.application.usecase.GetOptimizedFoodsUseCase
import com.health.nutripro.application.usecase.GetGoalUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.FoodRepositoryImpl
import com.health.nutripro.data.repository.MealRepositoryImpl
import com.health.nutripro.data.repository.GoalRepositoryImpl
import com.health.nutripro.domain.logic.calculateNutrition
import com.health.nutripro.domain.logic.proteinPerRupee
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.model.Nutrition
import com.health.nutripro.domain.model.Goal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardState(
    val todayTotals: Nutrition    = Nutrition.ZERO,
    val goal: Goal                = Goal.DEFAULT,
    val optimizedFoods: List<Pair<Food, Double>> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db       = NutriProDatabase.getInstance(application)
    private val foodRepo = FoodRepositoryImpl(db.foodDao())
    private val mealRepo = MealRepositoryImpl(db.mealDao(), db.foodDao())
    private val goalRepo = GoalRepositoryImpl(db.goalDao())

    private val today get() = LocalDate.now().toString()

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state

    init {
        // Observe Goal
        viewModelScope.launch {
            GetGoalUseCase(goalRepo)().collect { goal ->
                _state.update { it.copy(goal = goal) }
            }
        }
        // Collect today's meals → aggregate totals
        viewModelScope.launch {
            GetDailyMealItemsUseCase(mealRepo)(today).collect { meals ->
                val totals = meals.fold(Nutrition.ZERO) { acc, item ->
                    acc + calculateNutrition(item.food, item.quantity)
                }
                _state.update { it.copy(todayTotals = totals) }
            }
        }

        // Collect optimized foods ranking
        viewModelScope.launch {
            GetOptimizedFoodsUseCase(foodRepo)().collect { foods ->
                val ranked = foods.map { it to proteinPerRupee(it) }
                _state.update { it.copy(optimizedFoods = ranked) }
            }
        }
    }
}

package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.AddMealItemUseCase
import com.health.nutripro.application.usecase.DeleteMealItemUseCase
import com.health.nutripro.application.usecase.GetAllFoodsUseCase
import com.health.nutripro.application.usecase.GetDailyMealItemsUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.FoodRepositoryImpl
import com.health.nutripro.data.repository.MealRepositoryImpl
import com.health.nutripro.domain.logic.calculateNutrition
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.domain.model.Nutrition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MealState(
    val meals: List<MealItem>     = emptyList(),
    val totals: Nutrition         = Nutrition.ZERO,
    val selectedFood: Food?       = null,
    val quantityInput: String     = "",
    val liveNutrition: Nutrition  = Nutrition.ZERO,
    val error: String?            = null
)

class MealViewModel(application: Application) : AndroidViewModel(application) {

    private val db       = NutriProDatabase.getInstance(application)
    private val foodRepo = FoodRepositoryImpl(db.foodDao())
    private val mealRepo = MealRepositoryImpl(db.mealDao(), db.foodDao())

    val foods: StateFlow<List<Food>> = GetAllFoodsUseCase(foodRepo)()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val today get() = LocalDate.now().toString()

    val state: StateFlow<MealState> = combine(
        GetDailyMealItemsUseCase(mealRepo)(today),
        MutableStateFlow(MealState())
    ) { meals, current ->
        val totals = meals.fold(Nutrition.ZERO) { acc, item ->
            acc + calculateNutrition(item.food, item.quantity)
        }
        current.copy(meals = meals, totals = totals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MealState())

    private val _uiState = MutableStateFlow(MealState())
    val uiState: StateFlow<MealState> = _uiState

    init {
        viewModelScope.launch {
            GetDailyMealItemsUseCase(mealRepo)(today).collect { meals ->
                val totals = meals.fold(Nutrition.ZERO) { acc, item ->
                    acc + calculateNutrition(item.food, item.quantity)
                }
                _uiState.update { it.copy(meals = meals, totals = totals) }
            }
        }
    }

    fun selectFood(food: Food) {
        _uiState.update { it.copy(selectedFood = food, liveNutrition = Nutrition.ZERO, error = null) }
    }

    fun onQuantityChange(value: String) {
        val qty = value.toDoubleOrNull() ?: 0.0
        val food = _uiState.value.selectedFood
        // Math: (nutrient / food.base_quantity) * consumed_quantity
        // But in our model, consumed_quantity is a multiplier of food.base_quantity.
        // Rule: if unit is piece, qty must be integer.
        val live = if (food != null && qty > 0) calculateNutrition(food, qty) else Nutrition.ZERO
        _uiState.update { it.copy(quantityInput = value, liveNutrition = live, error = null) }
    }

    fun addMeal() {
        val food = _uiState.value.selectedFood ?: return
        val qty  = _uiState.value.quantityInput.toDoubleOrNull() ?: 0.0
        val item  = MealItem(food = food, quantity = qty, date = today)
        viewModelScope.launch {
            val error = AddMealItemUseCase(mealRepo)(item)
            if (error != null) {
                _uiState.update { it.copy(error = error) }
            } else {
                _uiState.update { it.copy(selectedFood = null, quantityInput = "", liveNutrition = Nutrition.ZERO, error = null) }
            }
        }
    }

    fun deleteMealItem(mealItem: MealItem) {
        viewModelScope.launch { DeleteMealItemUseCase(mealRepo)(mealItem) }
    }
}

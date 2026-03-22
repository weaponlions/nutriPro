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
import com.health.nutripro.application.usecase.GetGoalUseCase
import com.health.nutripro.data.repository.GoalRepositoryImpl
import com.health.nutripro.data.repository.MealRepositoryImpl
import com.health.nutripro.application.usecase.ClearDailyMealsUseCase
import com.health.nutripro.domain.logic.calculateNutrition
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.model.Goal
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
    val goal: Goal                = Goal.DEFAULT,
    val selectedFood: Food?       = null,
    val quantityInput: String     = "",
    val liveNutrition: Nutrition  = Nutrition.ZERO,
    val error: String?            = null
)

class MealViewModel(application: Application) : AndroidViewModel(application) {

    private val db       = NutriProDatabase.getInstance(application)
    private val foodRepo = FoodRepositoryImpl(db.foodDao())
    private val mealRepo = MealRepositoryImpl(db.mealDao(), db.foodDao())
    private val goalRepo = GoalRepositoryImpl(db.goalDao())

    private val getGoalUseCase = GetGoalUseCase(goalRepo)
    private val getAllFoodsUseCase = GetAllFoodsUseCase(foodRepo)
    private val getDailyMealsUseCase = GetDailyMealItemsUseCase(mealRepo)
    private val addMealItemUseCase = AddMealItemUseCase(mealRepo)
    private val deleteMealItemUseCase = DeleteMealItemUseCase(mealRepo)
    private val clearDailyMealsUseCase = ClearDailyMealsUseCase(mealRepo)

    val foods: StateFlow<List<Food>> = getAllFoodsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val today get() = LocalDate.now().toString()

    private val _userActions = MutableStateFlow(UserActionState())
    
    val state: StateFlow<MealState> = combine(
        getDailyMealsUseCase(today),
        getGoalUseCase(),
        _userActions
    ) { meals, goal, actions ->
        val totals = meals.fold(Nutrition.ZERO) { acc, item ->
            acc + calculateNutrition(item.food, item.quantity)
        }
        val live = if (actions.selectedFood != null && (actions.qty.toDoubleOrNull() ?: 0.0) > 0) {
            calculateNutrition(actions.selectedFood, actions.qty.toDoubleOrNull() ?: 0.0)
        } else Nutrition.ZERO

        MealState(
            meals = meals,
            totals = totals,
            goal = goal,
            selectedFood = actions.selectedFood,
            quantityInput = actions.qty,
            liveNutrition = live,
            error = actions.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MealState())

    fun selectFood(food: Food) {
        _userActions.update { it.copy(selectedFood = food, error = null) }
    }

    fun onQuantityChange(value: String) {
        _userActions.update { it.copy(qty = value, error = null) }
    }

    fun addMeal() {
        val s = state.value
        val food = s.selectedFood ?: return
        val qty  = s.quantityInput.toDoubleOrNull() ?: 0.0
        val item = MealItem(food = food, quantity = qty, date = today)
        
        viewModelScope.launch {
            val error = addMealItemUseCase(item)
            if (error != null) {
                _userActions.update { it.copy(error = error) }
            } else {
                _userActions.update { UserActionState() }
            }
        }
    }

    fun deleteMealItem(mealItem: MealItem) {
        viewModelScope.launch { deleteMealItemUseCase(mealItem) }
    }

    fun clearAllMeals() {
        viewModelScope.launch { clearDailyMealsUseCase(today) }
    }
}

data class UserActionState(
    val selectedFood: Food? = null,
    val qty: String = "",
    val error: String? = null
)

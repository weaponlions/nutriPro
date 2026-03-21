package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.AddFoodUseCase
import com.health.nutripro.application.usecase.DeleteFoodUseCase
import com.health.nutripro.application.usecase.GetAllFoodsUseCase
import com.health.nutripro.application.usecase.UpdateFoodUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.FoodRepositoryImpl
import com.health.nutripro.domain.model.Food
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodFormState(
    val id: Int         = 0,
    val name: String    = "",
    val unit: String    = "g",
    val quantity: String = "0",
    val calories: String = "",
    val protein: String  = "",
    val fat: String      = "",
    val fibre: String    = "",
    val price: String    = "",
    val error: String?   = null,
    val isEditing: Boolean = false
)

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val db   = NutriProDatabase.getInstance(application)
    private val repo = FoodRepositoryImpl(db.foodDao())

    private val getAllFoods  = GetAllFoodsUseCase(repo)
    private val addFood      = AddFoodUseCase(repo)
    private val updateFood   = UpdateFoodUseCase(repo)
    private val deleteFood   = DeleteFoodUseCase(repo)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val foods: StateFlow<List<Food>> = combine(
        getAllFoods(),
        _searchQuery
    ) { allFoods, query ->
        if (query.isBlank()) allFoods
        else allFoods.filter { it.name.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _form = MutableStateFlow(FoodFormState())
    val form: StateFlow<FoodFormState> = _form

    fun onSearchChange(query: String) {
        _searchQuery.value = query
    }

    // ── Form field updates ────────────────────────────────────────────────────
    fun onNameChange(v: String)     = _form.update { it.copy(name = v, error = null) }
    fun onUnitChange(v: String)     = _form.update { it.copy(unit = v, error = null) }
    fun onQuantityChange(v: String) = _form.update { it.copy(quantity = v, error = null) }
    fun onCaloriesChange(v: String) = _form.update { it.copy(calories = v, error = null) }
    fun onProteinChange(v: String)  = _form.update { it.copy(protein  = v, error = null) }
    fun onFatChange(v: String)      = _form.update { it.copy(fat      = v, error = null) }
    fun onFibreChange(v: String)    = _form.update { it.copy(fibre    = v, error = null) }
    fun onPriceChange(v: String)    = _form.update { it.copy(price    = v, error = null) }

    fun startEdit(food: Food) {
        _form.value = FoodFormState(
            id        = food.id,
            name      = food.name,
            unit      = food.unit,
            quantity  = food.quantity.toString(),
            calories  = food.calories.toString(),
            protein   = food.protein.toString(),
            fat       = food.fat.toString(),
            fibre     = food.fibre.toString(),
            price     = food.price.toString(),
            isEditing = true
        )
    }

    fun resetForm() {
        _form.value = FoodFormState()
    }

    fun saveFood() {
        val s = _form.value
        val food = Food(
            id       = s.id,
            name     = s.name.trim(),
            unit     = s.unit.trim(),
            quantity = s.quantity.toDoubleOrNull() ?: -1.0,
            calories = s.calories.toDoubleOrNull() ?: -1.0,
            protein  = s.protein.toDoubleOrNull()  ?: -1.0,
            fat      = s.fat.toDoubleOrNull()      ?: -1.0,
            fibre    = s.fibre.toDoubleOrNull()    ?: -1.0,
            price    = s.price.toDoubleOrNull()    ?: -1.0
        )
        viewModelScope.launch {
            val error = if (s.isEditing) updateFood(food) else addFood(food)
            if (error != null) {
                _form.update { it.copy(error = error) }
            } else {
                resetForm()
            }
        }
    }

    fun deleteFood(food: Food) {
        viewModelScope.launch { deleteFood.invoke(food) }
    }
}

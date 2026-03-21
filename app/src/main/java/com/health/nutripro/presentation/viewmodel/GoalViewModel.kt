package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.GetGoalUseCase
import com.health.nutripro.application.usecase.UpdateGoalUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.GoalRepositoryImpl
import com.health.nutripro.domain.model.Goal
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class GoalFormState(
    val calorie: String = "2500",
    val protein: String = "150",
    val fat: String     = "70",
    val fiber: String   = "30",
    val success: Boolean = false
)

class GoalViewModel(application: Application) : AndroidViewModel(application) {
    private val db   = NutriProDatabase.getInstance(application)
    private val repo = GoalRepositoryImpl(db.goalDao())
    
    private val getGoal    = GetGoalUseCase(repo)
    private val updateGoal = UpdateGoalUseCase(repo)

    private val _state = MutableStateFlow(GoalFormState())
    val state: StateFlow<GoalFormState> = _state

    init {
        viewModelScope.launch {
            getGoal().collect { goal ->
                _state.update { it.copy(
                    calorie = goal.calorie.toInt().toString(),
                    protein = goal.protein.toInt().toString(),
                    fat     = goal.fat.toInt().toString(),
                    fiber   = goal.fiber.toInt().toString()
                ) }
            }
        }
    }

    fun onCalorieChange(v: String) = _state.update { it.copy(calorie = v, success = false) }
    fun onProteinChange(v: String) = _state.update { it.copy(protein = v, success = false) }
    fun onFatChange(v: String)     = _state.update { it.copy(fat = v, success = false) }
    fun onFiberChange(v: String)   = _state.update { it.copy(fiber = v, success = false) }

    fun saveGoals() {
        val s = _state.value
        val goal = Goal(
            calorie = s.calorie.toDoubleOrNull() ?: 2500.0,
            protein = s.protein.toDoubleOrNull() ?: 150.0,
            fat     = s.fat.toDoubleOrNull()     ?: 70.0,
            fiber   = s.fiber.toDoubleOrNull()   ?: 30.0
        )
        viewModelScope.launch {
            updateGoal(goal)
            _state.update { it.copy(success = true) }
        }
    }
}

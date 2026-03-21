package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.GetHistoryUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.GoalRepositoryImpl
import com.health.nutripro.data.repository.MealRepositoryImpl
import com.health.nutripro.domain.model.DailyHistory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HistoryState(
    val last7Days: List<DailyHistory> = emptyList(),
    val selectedDay: DailyHistory?   = null,
    val isLoading: Boolean           = true
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db       = NutriProDatabase.getInstance(application)
    private val mealRepo = MealRepositoryImpl(db.mealDao(), db.foodDao())
    private val goalRepo = GoalRepositoryImpl(db.goalDao())
    private val getHistory = GetHistoryUseCase(mealRepo, goalRepo)

    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state

    init {
        loadHistory()
    }

    private fun loadHistory() {
        val today = LocalDate.now()
        val startDate = today.minusDays(6).toString()
        val endDate   = today.toString()

        viewModelScope.launch {
            getHistory(startDate, endDate).collect { history ->
                // Ensure we have 7 days even if empty
                val fullHistory = (0..6).map { i ->
                    val date = today.minusDays(i.toLong()).toString()
                    history.find { it.date == date } ?: DailyHistory(date, com.health.nutripro.domain.model.Nutrition.ZERO, com.health.nutripro.domain.model.Goal.DEFAULT)
                }.reversed()
                
                _state.update { it.copy(
                    last7Days = fullHistory,
                    selectedDay = it.selectedDay ?: fullHistory.lastOrNull(),
                    isLoading = false
                ) }
            }
        }
    }

    fun selectDay(day: DailyHistory) {
        _state.update { it.copy(selectedDay = day) }
    }
}

package com.health.nutripro.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.health.nutripro.application.usecase.GetHistoryUseCase
import com.health.nutripro.data.local.NutriProDatabase
import com.health.nutripro.data.repository.GoalRepositoryImpl
import com.health.nutripro.data.repository.MealRepositoryImpl
import com.health.nutripro.domain.model.DailyHistory
import com.health.nutripro.domain.model.Goal
import com.health.nutripro.domain.model.Nutrition
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class HistoryRange(val title: String) {
    D7("7D"),
    D30("30D"),
    M6("6M"),
    Y1("1Y"),
    ALL("ALL")
}

data class AggregateStats(
    val totalCalories: Double = 0.0,
    val avgCalories: Double = 0.0,
    val completionRate: Float = 0f, // percentage of days meeting goal
    val peakCalories: Double = 0.0,
    val activeDays: Int = 0
)

data class HistoryState(
    val range: HistoryRange         = HistoryRange.D7,
    val displayData: List<DailyHistory> = emptyList(),
    val selectedDay: DailyHistory?   = null,
    val aggregateStats: AggregateStats = AggregateStats(),
    val isLoading: Boolean           = true,
    val dateFilter: LocalDate?      = null // For specific date filtering
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db       = NutriProDatabase.getInstance(application)
    private val mealRepo = MealRepositoryImpl(db.mealDao(), db.foodDao())
    private val goalRepo = GoalRepositoryImpl(db.goalDao())
    private val getHistory = GetHistoryUseCase(mealRepo, goalRepo)

    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state

    init {
        loadHistory(HistoryRange.D7)
    }

    fun setRange(range: HistoryRange) {
        if (_state.value.range == range) return
        _state.update { it.copy(range = range, isLoading = true) }
        loadHistory(range)
    }

    private fun loadHistory(range: HistoryRange) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val startDateStr = when (range) {
                HistoryRange.D7  -> today.minusDays(6).toString()
                HistoryRange.D30 -> today.minusDays(29).toString()
                HistoryRange.M6  -> today.minusMonths(6).toString()
                HistoryRange.Y1  -> today.minusYears(1).toString()
                HistoryRange.ALL -> mealRepo.getFirstLoggedDate() ?: today.toString()
            }
            val endDateStr = today.toString()

            getHistory(startDateStr, endDateStr).collect { history ->
                val processedData = processHistoryData(range, history, today, startDateStr)
                val stats = calculateStats(processedData)
                
                _state.update { it.copy(
                    displayData = processedData,
                    aggregateStats = stats,
                    selectedDay = if (range == HistoryRange.D7 || range == HistoryRange.D30) {
                        processedData.lastOrNull()
                    } else null,
                    isLoading = false
                ) }
            }
        }
    }

    private fun calculateStats(data: List<DailyHistory>): AggregateStats {
        if (data.isEmpty()) return AggregateStats()
        
        val total = data.sumOf { it.totals.calories }
        val avg = total / data.size
        val peak = data.maxOfOrNull { it.totals.calories } ?: 0.0
        val active = data.count { it.totals.calories > 0 }
        
        // Completion rate: days within +/- 10% of goal
        val metGoal = data.count { 
            val calories = it.totals.calories
            val goal = it.goal.calorie
            calories >= goal * 0.9 && calories <= goal * 1.1
        }
        val rate = if (data.isNotEmpty()) metGoal.toFloat() / data.size else 0f
        
        return AggregateStats(
            totalCalories = total,
            avgCalories = avg,
            completionRate = rate,
            peakCalories = peak,
            activeDays = active
        )
    }

    private fun processHistoryData(
        range: HistoryRange,
        rawHistory: List<DailyHistory>,
        today: LocalDate,
        startDateStr: String
    ): List<DailyHistory> {
        return when (range) {
            HistoryRange.D7, HistoryRange.D30 -> {
                val daysCount = if (range == HistoryRange.D7) 7 else 30
                (0 until daysCount).map { i ->
                    val date = today.minusDays(i.toLong()).toString()
                    rawHistory.find { it.date == date } ?: DailyHistory(date, Nutrition.ZERO, Goal.DEFAULT)
                }.reversed()
            }
            HistoryRange.M6, HistoryRange.Y1, HistoryRange.ALL -> {
                // Aggregate into Monthly summaries for visual clarity in long ranges
                rawHistory.groupBy { it.date.take(7) } // Group by YYYY-MM
                    .map { (month, monthlyDays) ->
                        val avgCalories = monthlyDays.map { it.totals.calories }.average()
                        val avgProtein = monthlyDays.map { it.totals.protein }.average()
                        val avgFat = monthlyDays.map { it.totals.fat }.average()
                        val avgFibre = monthlyDays.map { it.totals.fibre }.average()
                        
                        DailyHistory(
                            date = month, // Using Month as ID
                            totals = Nutrition(avgCalories, avgProtein, avgFat, avgFibre),
                            goal = monthlyDays.last().goal
                        )
                    }.sortedBy { it.date }
            }
        }
    }

    fun selectDay(day: DailyHistory) {
        _state.update { it.copy(selectedDay = day) }
    }
}

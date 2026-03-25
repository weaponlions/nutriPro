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
    ALL("ALL"),
    CUSTOM("FILTER")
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
        if (_state.value.range == range && range != HistoryRange.CUSTOM) return
        _state.update { it.copy(range = range, isLoading = true) }
        loadHistory(range)
    }

    fun setCustomDateRange(start: LocalDate, end: LocalDate) {
        _state.update { it.copy(range = HistoryRange.CUSTOM, isLoading = true) }
        loadHistory(HistoryRange.CUSTOM, start, end)
    }

    private fun loadHistory(range: HistoryRange, customStart: LocalDate? = null, customEnd: LocalDate? = null) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val startDateStr = when (range) {
                HistoryRange.D7  -> today.minusDays(6).toString()
                HistoryRange.D30 -> today.minusDays(29).toString()
                HistoryRange.ALL -> mealRepo.getFirstLoggedDate() ?: today.toString()
                HistoryRange.CUSTOM -> customStart?.toString() ?: today.toString()
            }
            val endDateStr = if (range == HistoryRange.CUSTOM) customEnd?.toString() ?: today.toString() else today.toString()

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
        val startDate = try { LocalDate.parse(startDateStr) } catch(e: Exception) { today }
        
        return when (range) {
            HistoryRange.D7, HistoryRange.D30, HistoryRange.CUSTOM -> {
                val daysCount = ChronoUnit.DAYS.between(startDate, LocalDate.parse(rawHistory.lastOrNull()?.date ?: today.toString()).plusDays(1)).toInt().coerceAtLeast(1)
                // Actually, let's just use the range from startDate to endDate
                val endDate = if (range == HistoryRange.CUSTOM) _state.value.displayData.lastOrNull()?.date?.let { LocalDate.parse(it) } ?: today else today
                
                // For simplicity and correctness, recalculate days between startDate and today (or customEnd)
                val diff = ChronoUnit.DAYS.between(startDate, today).toInt().coerceAtMost(100) // cap at 100 for safety
                val finalDays = if (range == HistoryRange.CUSTOM) {
                    ChronoUnit.DAYS.between(startDate, today).toInt() // Simplified for now
                } else diff
                
                val count = if (range == HistoryRange.D7) 7 else if (range == HistoryRange.D30) 30 else finalDays.coerceAtLeast(1)

                (0 until count).map { i ->
                    val date = if (range == HistoryRange.CUSTOM) startDate.plusDays(i.toLong()).toString() else today.minusDays(i.toLong()).toString()
                    rawHistory.find { it.date == date } ?: DailyHistory(date, Nutrition.ZERO, Goal.DEFAULT)
                }.let { if (range == HistoryRange.CUSTOM) it else it.reversed() }
            }
            HistoryRange.ALL -> {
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

package com.health.nutripro.application.usecase

import com.health.nutripro.domain.logic.calculateNutrition
import com.health.nutripro.domain.model.DailyHistory
import com.health.nutripro.domain.model.Nutrition
import com.health.nutripro.domain.repository.GoalRepository
import com.health.nutripro.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class GetHistoryUseCase(
    private val mealRepo: MealRepository,
    private val goalRepo: GoalRepository
) {
    operator fun invoke(startDate: String, endDate: String): Flow<List<DailyHistory>> {
        return combine(
            mealRepo.getMealItemsBetweenDates(startDate, endDate),
            goalRepo.getGoal()
        ) { meals, goal ->
            // Group meals by date and calculate totals for each day
            meals.groupBy { it.date }.map { (date, dailyMeals) ->
                val dailyTotals = dailyMeals.fold(Nutrition.ZERO) { acc, item ->
                    acc + calculateNutrition(item.food, item.quantity)
                }
                DailyHistory(date, dailyTotals, goal)
            }.sortedByDescending { it.date }
        }
    }
}

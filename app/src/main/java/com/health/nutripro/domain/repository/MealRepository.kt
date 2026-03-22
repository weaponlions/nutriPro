package com.health.nutripro.domain.repository

import com.health.nutripro.domain.model.MealItem
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    fun getMealItemsByDate(date: String): Flow<List<MealItem>>
    fun getMealItemsBetweenDates(startDate: String, endDate: String): Flow<List<MealItem>>
    suspend fun addMealItem(mealItem: MealItem)
    suspend fun deleteMealItem(mealItem: MealItem)
    suspend fun clearDailyMeals(date: String)
    suspend fun getFirstLoggedDate(): String?
}

package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow

class GetDailyMealItemsUseCase(private val repo: MealRepository) {
    operator fun invoke(date: String): Flow<List<MealItem>> = repo.getMealItemsByDate(date)
}

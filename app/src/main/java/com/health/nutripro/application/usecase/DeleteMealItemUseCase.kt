package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.domain.repository.MealRepository

class DeleteMealItemUseCase(private val repo: MealRepository) {
    suspend operator fun invoke(mealItem: MealItem) {
        repo.deleteMealItem(mealItem)
    }
}

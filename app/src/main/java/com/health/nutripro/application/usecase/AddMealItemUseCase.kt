package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.domain.repository.MealRepository
import com.health.nutripro.domain.validation.validateMealItemQuantity

class AddMealItemUseCase(private val repo: MealRepository) {
    suspend operator fun invoke(mealItem: MealItem): String? {
        val error = validateMealItemQuantity(mealItem.food, mealItem.quantity)
        if (error != null) return error
        repo.addMealItem(mealItem)
        return null
    }
}

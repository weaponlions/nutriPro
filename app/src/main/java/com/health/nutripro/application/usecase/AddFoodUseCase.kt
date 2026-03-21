package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository
import com.health.nutripro.domain.validation.validateFood

class AddFoodUseCase(private val repo: FoodRepository) {
    /**
     * Returns an error message if validation fails, or null on success.
     */
    suspend operator fun invoke(food: Food): String? {
        val error = validateFood(food)
        if (error != null) return error
        repo.addFood(food)
        return null
    }
}

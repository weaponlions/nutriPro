package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository
import com.health.nutripro.domain.validation.validateFood

class UpdateFoodUseCase(private val repo: FoodRepository) {
    suspend operator fun invoke(food: Food): String? {
        val error = validateFood(food)
        if (error != null) return error
        repo.updateFood(food)
        return null
    }
}

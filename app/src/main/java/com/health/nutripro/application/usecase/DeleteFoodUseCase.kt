package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository

class DeleteFoodUseCase(private val repo: FoodRepository) {
    suspend operator fun invoke(food: Food) {
        repo.deleteFood(food)
    }
}

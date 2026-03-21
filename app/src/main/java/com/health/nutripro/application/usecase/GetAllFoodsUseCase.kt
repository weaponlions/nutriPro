package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow

class GetAllFoodsUseCase(private val repo: FoodRepository) {
    operator fun invoke(): Flow<List<Food>> = repo.getAllFoods()
}

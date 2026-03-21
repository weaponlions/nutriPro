package com.health.nutripro.application.usecase

import com.health.nutripro.domain.logic.proteinPerRupee
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetOptimizedFoodsUseCase(private val repo: FoodRepository) {
    /**
     * Returns foods sorted by protein/₹ descending.
     */
    operator fun invoke(): Flow<List<Food>> =
        repo.getAllFoods().map { foods ->
            foods.sortedByDescending { proteinPerRupee(it) }
        }
}

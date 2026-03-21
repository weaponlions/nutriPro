package com.health.nutripro.domain.repository

import com.health.nutripro.domain.model.Food
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun getAllFoods(): Flow<List<Food>>
    suspend fun getFoodById(id: Int): Food?
    suspend fun addFood(food: Food)
    suspend fun updateFood(food: Food)
    suspend fun deleteFood(food: Food)
}

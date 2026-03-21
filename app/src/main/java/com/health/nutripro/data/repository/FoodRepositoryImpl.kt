package com.health.nutripro.data.repository

import com.health.nutripro.data.local.dao.FoodDao
import com.health.nutripro.domain.mapper.toDomain
import com.health.nutripro.domain.mapper.toEntity
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.repository.FoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FoodRepositoryImpl(
    private val foodDao: FoodDao
) : FoodRepository {

    override fun getAllFoods(): Flow<List<Food>> =
        foodDao.getAllFoods().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getFoodById(id: Int): Food? =
        foodDao.getFoodById(id)?.toDomain()

    override suspend fun addFood(food: Food) {
        foodDao.insertFood(food.toEntity())
    }

    override suspend fun updateFood(food: Food) {
        foodDao.updateFood(food.toEntity())
    }

    override suspend fun deleteFood(food: Food) {
        foodDao.deleteFood(food.toEntity())
    }
}

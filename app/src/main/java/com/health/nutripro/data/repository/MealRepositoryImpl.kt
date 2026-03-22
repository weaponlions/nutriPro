package com.health.nutripro.data.repository

import com.health.nutripro.data.local.dao.FoodDao
import com.health.nutripro.data.local.dao.MealDao
import com.health.nutripro.domain.mapper.toDomain
import com.health.nutripro.domain.mapper.toEntity
import com.health.nutripro.domain.model.MealItem
import com.health.nutripro.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MealRepositoryImpl(
    private val mealDao: MealDao,
    private val foodDao: FoodDao
) : MealRepository {

    override fun getMealItemsByDate(date: String): Flow<List<MealItem>> =
        mealDao.getMealItemsByDate(date).map { entities ->
            entities.mapNotNull { entity ->
                val foodEntity = foodDao.getFoodById(entity.foodId) ?: return@mapNotNull null
                entity.toDomain(foodEntity.toDomain())
            }
        }

    override fun getMealItemsBetweenDates(startDate: String, endDate: String): Flow<List<MealItem>> =
        mealDao.getMealItemsBetweenDates(startDate, endDate).map { entities ->
            entities.mapNotNull { entity ->
                val foodEntity = foodDao.getFoodById(entity.foodId) ?: return@mapNotNull null
                entity.toDomain(foodEntity.toDomain())
            }
        }

    override suspend fun addMealItem(mealItem: MealItem) {
        mealDao.insertMealItem(mealItem.toEntity())
    }

    override suspend fun deleteMealItem(mealItem: MealItem) {
        mealDao.deleteMealItem(mealItem.toEntity())
    }

    override suspend fun clearDailyMeals(date: String) {
        mealDao.clearMealItemsForDate(date)
    }

    override suspend fun getFirstLoggedDate(): String? {
        return mealDao.getFirstMealDate()
    }
}

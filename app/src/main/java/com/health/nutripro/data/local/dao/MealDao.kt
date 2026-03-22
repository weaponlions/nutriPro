package com.health.nutripro.data.local.dao

import androidx.room.*
import com.health.nutripro.data.local.entity.MealItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Query("SELECT * FROM meal_items WHERE date = :date")
    fun getMealItemsByDate(date: String): Flow<List<MealItemEntity>>

    @Query("SELECT * FROM meal_items WHERE date BETWEEN :startDate AND :endDate")
    fun getMealItemsBetweenDates(startDate: String, endDate: String): Flow<List<MealItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealItem(mealItem: MealItemEntity): Long

    @Delete
    suspend fun deleteMealItem(mealItem: MealItemEntity)

    @Query("SELECT MIN(date) FROM meal_items")
    suspend fun getFirstMealDate(): String?

    @Query("DELETE FROM meal_items WHERE date = :date")
    suspend fun clearMealItemsForDate(date: String)
}

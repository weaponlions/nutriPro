package com.health.nutripro.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.health.nutripro.data.local.dao.FoodDao
import com.health.nutripro.data.local.dao.MealDao
import com.health.nutripro.data.local.entity.FoodEntity
import com.health.nutripro.data.local.entity.MealItemEntity

@Database(
    entities  = [FoodEntity::class, MealItemEntity::class],
    version   = 1,
    exportSchema = false
)
abstract class NutriProDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun mealDao(): MealDao

    companion object {
        @Volatile
        private var INSTANCE: NutriProDatabase? = null

        fun getInstance(context: Context): NutriProDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    NutriProDatabase::class.java,
                    "nutripro_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

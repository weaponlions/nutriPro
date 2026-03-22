package com.health.nutripro.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.health.nutripro.data.local.dao.FoodDao
import com.health.nutripro.data.local.dao.MealDao
import com.health.nutripro.data.local.dao.GoalDao
import com.health.nutripro.data.local.dao.SettingsDao
import com.health.nutripro.data.local.entity.FoodEntity
import com.health.nutripro.data.local.entity.MealItemEntity
import com.health.nutripro.data.local.entity.GoalEntity
import com.health.nutripro.data.local.entity.SettingsEntity
import kotlinx.coroutines.launch

@Database(
    entities  = [FoodEntity::class, MealItemEntity::class, GoalEntity::class, SettingsEntity::class],
    version   = 5,
    exportSchema = false
)
abstract class NutriProDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun mealDao(): MealDao
    abstract fun goalDao(): GoalDao
    abstract fun settingsDao(): SettingsDao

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
                    .addCallback(PrepopulateCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    private class PrepopulateCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            super.onOpen(db)
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                try {
                    val dao = getInstance(context).foodDao()
                    // Only seed if empty to avoid overriding user changes or duplicating
                    // Using a simple check on all foods
                    val existing = getInstance(context).foodDao().getFoodById(101) 
                    if (existing == null) {
                        presetFoods.forEach { dao.insertFood(it) }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}

private val presetFoods = listOf(
    FoodEntity(id = 101, name = "Chickpea (Kabuli)", unit = "g",     calories = 3.64,  quantity = 1.0, protein = 0.19,   fat = 0.06,   fibre = 0.17,   price = 0.12),
    FoodEntity(id = 102, name = "Black Chickpea",    unit = "g",     calories = 3.64,  quantity = 1.0, protein = 0.2,    fat = 0.06,   fibre = 0.17,   price = 0.12),
    FoodEntity(id = 103, name = "Paneer",            unit = "g",     calories = 3.12,  quantity = 1.0, protein = 0.2,    fat = 0.24,   fibre = 0.0,    price = 0.45),
    FoodEntity(id = 104, name = "Egg",               unit = "piece", calories = 70.0,  quantity = 1.0, protein = 5.0,    fat = 5.0,    fibre = 0.0,    price = 6.0),
    FoodEntity(id = 105, name = "Milk",              unit = "ml",    calories = 0.35,  quantity = 1.0, protein = 0.035,  fat = 0.03,   fibre = 0.0,    price = 0.075),
    FoodEntity(id = 106, name = "Oats",              unit = "g",     calories = 4.07,  quantity = 1.0, protein = 0.118,  fat = 0.095,  fibre = 0.1,    price = 0.165),
    FoodEntity(id = 107, name = "Peanut Butter",     unit = "g",     calories = 6.346, quantity = 1.0, protein = 0.268,  fat = 0.481,  fibre = 0.06,   price = 0.36),
    FoodEntity(id = 108, name = "Lentils / Mix Dal", unit = "g",     calories = 3.53,  quantity = 1.0, protein = 0.25,   fat = 0.01,   fibre = 0.11,   price = 0.15),
    FoodEntity(id = 109, name = "Potato",            unit = "g",     calories = 0.77,  quantity = 1.0, protein = 0.02,   fat = 0.001,  fibre = 0.022,  price = 0.025),
    FoodEntity(id = 110, name = "Bread",             unit = "g",     calories = 2.314, quantity = 1.0, protein = 0.1341, fat = 0.0132, fibre = 0.0631, price = 0.171),
    FoodEntity(id = 111, name = "Banana",            unit = "g",     calories = 0.89,  quantity = 1.0, protein = 0.011,  fat = 0.003,  fibre = 0.026,  price = 0.056),
    FoodEntity(id = 112, name = "Soya Chunks",       unit = "g",     calories = 3.155, quantity = 1.0, protein = 0.529,  fat = 0.009,  fibre = 0.153,  price = 0.017),
    FoodEntity(id = 113, name = "Besan",             unit = "g",     calories = 3.708, quantity = 1.0, protein = 0.21,   fat = 0.06,   fibre = 0.1,    price = 0.016),
    FoodEntity(id = 114, name = "Semolina Macaroni", unit = "g",     calories = 3.615, quantity = 1.0, protein = 0.086,  fat = 0.004,  fibre = 0.03,   price = 0.013),
    FoodEntity(id = 115, name = "Dahi",              unit = "g",     calories = 0.62,  quantity = 1.0, protein = 0.037,  fat = 0.03,   fibre = 0.0,    price = 0.125),
    FoodEntity(id = 116, name = "Whey",              unit = "piece", calories = 146.3, quantity = 1.0, protein = 24.0,   fat = 1.9,    fibre = 1.72,   price = 88.0)
)

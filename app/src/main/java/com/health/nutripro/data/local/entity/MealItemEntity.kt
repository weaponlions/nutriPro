package com.health.nutripro.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(
            entity        = FoodEntity::class,
            parentColumns = ["id"],
            childColumns  = ["foodId"],
            onDelete      = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["foodId"])]
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val foodId: Int,
    val quantity: Double,   // unit multiples (e.g. 1.5 means 150g if unit=100g)
    val date: String        // ISO date string: "2024-03-22"
)

package com.health.nutripro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val unit: String,
    val calories: Double,
    val quantity: Double,
    val protein: Double,
    val fat: Double,
    val fibre: Double,
    val price: Double
)

package com.health.nutripro.domain.model

data class MealItem(
    val id: Int = 0,
    val food: Food,
    val quantity: Double,   // multiples of Food.unit
    val date: String        // "2024-03-22"
)

package com.health.nutripro.domain.model

data class Food(
    val id: Int = 0,
    val name: String,
    val unit: String,       // "g" | "ml" | "piece"
    val quantity: Double,       // "100g" | "100ml" | "1piece"
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val fibre: Double,
    val price: Double
)

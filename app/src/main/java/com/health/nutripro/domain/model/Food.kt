package com.health.nutripro.domain.model

data class Food(
    val id: Int = 0,
    val name: String,
    val unit: String,       // "100g" | "ml" | "piece"
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val fibre: Double,
    val price: Double
)

package com.health.nutripro.domain.model

data class Goal(
    val calorie: Double = 2500.0,
    val protein: Double = 150.0,
    val fat: Double     = 70.0,
    val fiber: Double   = 30.0
) {
    companion object {
        val DEFAULT = Goal()
    }
}

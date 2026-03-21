package com.health.nutripro.domain.model

data class Nutrition(
    val calories: Double = 0.0,
    val protein: Double  = 0.0,
    val fat: Double      = 0.0,
    val fibre: Double    = 0.0
) {
    operator fun plus(other: Nutrition): Nutrition = Nutrition(
        calories = this.calories + other.calories,
        protein  = this.protein  + other.protein,
        fat      = this.fat      + other.fat,
        fibre    = this.fibre    + other.fibre
    )

    companion object {
        val ZERO = Nutrition()
    }
}

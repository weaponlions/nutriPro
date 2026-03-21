package com.health.nutripro.domain.logic

import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.model.Nutrition

/**
 * Calculates total Nutrition for a given Food consumed at a specific quantity.
 * Quantity = number of units (e.g. quantity=2 means 200g if unit is per 100g)
 */
fun calculateNutrition(food: Food, quantity: Double): Nutrition {
    val q = if (food.quantity <= 0.0) 1.0 else food.quantity
    return Nutrition(
        calories = (food.calories / q) * quantity,
        protein  = (food.protein  / q) * quantity,
        fat      = (food.fat      / q) * quantity,
        fibre    = (food.fibre    / q) * quantity
    )
}

/**
 * Calculates protein value per rupee for cost optimization ranking.
 */
fun proteinPerRupee(food: Food): Double {
    if (food.price <= 0) return 0.0
    return food.protein / food.price
}

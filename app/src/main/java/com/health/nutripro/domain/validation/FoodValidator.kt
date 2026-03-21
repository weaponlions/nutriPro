package com.health.nutripro.domain.validation

import com.health.nutripro.domain.model.Food

/**
 * Returns an error message string, or null if the food is valid.
 */
fun validateFood(food: Food): String? {
    if (food.name.trim().length < 2)   return "Name must be at least 2 characters"
    if (food.unit.isBlank())           return "Unit is required (e.g. g, ml, piece)"
    if (food.quantity <= 0)           return "Base quantity must be > 0"
    
    // Rule: piece cannot be float
    if (food.unit.equals("piece", ignoreCase = true)) {
        if (food.quantity != food.quantity.toInt().toDouble()) {
            return "Quantity for 'piece' must be a whole number"
        }
    }
    
    if (food.calories < 0)             return "Calories must be ≥ 0"
    if (food.protein  < 0)             return "Protein must be ≥ 0"
    if (food.fat      < 0)             return "Fat must be ≥ 0"
    if (food.fibre    < 0)             return "Fibre must be ≥ 0"
    if (food.price    < 0)             return "Price must be ≥ 0"
    return null
}

fun validateMealItemQuantity(food: Food, quantity: Double): String? {
    if (quantity <= 0) return "Quantity must be > 0"
    
    if (food.unit.equals("piece", ignoreCase = true)) {
        if (quantity != quantity.toInt().toDouble()) {
            return "Amount for 'piece' must be a whole number"
        }
    }
    return null
}

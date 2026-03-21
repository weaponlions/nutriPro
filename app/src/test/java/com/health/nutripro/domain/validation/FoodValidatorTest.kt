package com.health.nutripro.domain.validation

import com.health.nutripro.domain.logic.calculateNutrition
import com.health.nutripro.domain.model.Food
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FoodValidatorTest {

    @Test
    fun `validateFood returns error for fractional quantity when unit is piece`() {
        val food = Food(
            name     = "Egg",
            unit     = "piece",
            quantity = 1.5,
            calories = 70.0,
            protein  = 6.0,
            fat      = 5.0,
            fibre    = 0.0,
            price    = 10.0
        )
        val error = validateFood(food)
        assertNotNull("Should return error for fractional piece", error)
        assertEquals("Quantity for 'piece' must be a whole number", error)
    }

    @Test
    fun `validateFood returns null for whole quantity when unit is piece`() {
        val food = Food(
            name     = "Egg",
            unit     = "piece",
            quantity = 1.0,
            calories = 70.0,
            protein  = 6.0,
            fat      = 5.0,
            fibre    = 0.0,
            price    = 10.0
        )
        val error = validateFood(food)
        assertNull("Should be valid for whole piece", error)
    }

    @Test
    fun `validateFood returns null for fractional quantity when unit is g`() {
        val food = Food(
            name     = "Chicken",
            unit     = "g",
            quantity = 100.5,
            calories = 200.0,
            protein  = 25.0,
            fat      = 10.0,
            fibre    = 0.0,
            price    = 50.0
        )
        val error = validateFood(food)
        assertNull("Should be valid for fractional grams", error)
    }

    @Test
    fun `validateMealItemQuantity returns error for fractional piece`() {
        val food = Food(name = "Egg", unit = "piece", quantity = 1.0, calories = 70.0, protein = 6.0, fat = 5.0, fibre = 0.0, price = 10.0)
        val error = validateMealItemQuantity(food, 1.2)
        assertNotNull(error)
        assertEquals("Amount for 'piece' must be a whole number", error)
    }

    @Test
    fun `calculateNutrition returns correct values based on base quantity`() {
        val food = Food(
            name     = "Chicken",
            unit     = "g",
            quantity = 100.0,
            calories = 200.0,
            protein  = 25.0,
            fat      = 10.0,
            fibre    = 0.0,
            price    = 50.0
        )
        // Eating 150g
        val result = calculateNutrition(food, 150.0)
        assertEquals(300.0, result.calories, 0.01)
        assertEquals(37.5, result.protein, 0.01)
        assertEquals(15.0, result.fat, 0.01)
    }
}

package com.health.nutripro.application.usecase

import com.health.nutripro.domain.repository.MealRepository

class ClearDailyMealsUseCase(private val repository: MealRepository) {
    suspend operator fun invoke(date: String) {
        repository.clearDailyMeals(date)
    }
}

package com.health.nutripro.domain.model

data class DailyHistory(
    val date: String,
    val totals: Nutrition,
    val goal: Goal
)

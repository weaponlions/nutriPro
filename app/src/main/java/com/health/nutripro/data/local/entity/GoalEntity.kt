package com.health.nutripro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: Int = 1, // Single record for user preferences
    val calorieGoal: Double = 2500.0,
    val proteinGoal: Double = 150.0,
    val fatGoal: Double     = 70.0,
    val fiberGoal: Double   = 30.0
)

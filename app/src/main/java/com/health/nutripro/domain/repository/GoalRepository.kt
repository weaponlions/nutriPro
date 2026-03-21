package com.health.nutripro.domain.repository

import com.health.nutripro.domain.model.Goal
import kotlinx.coroutines.flow.Flow

interface GoalRepository {
    fun getGoal(): Flow<Goal>
    suspend fun updateGoal(goal: Goal)
}

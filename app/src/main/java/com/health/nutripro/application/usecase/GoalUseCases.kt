package com.health.nutripro.application.usecase

import com.health.nutripro.domain.model.Goal
import com.health.nutripro.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow

class GetGoalUseCase(private val repo: GoalRepository) {
    operator fun invoke(): Flow<Goal> = repo.getGoal()
}

class UpdateGoalUseCase(private val repo: GoalRepository) {
    suspend operator fun invoke(goal: Goal) = repo.updateGoal(goal)
}

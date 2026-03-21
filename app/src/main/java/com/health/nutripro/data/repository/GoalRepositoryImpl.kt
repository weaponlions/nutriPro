package com.health.nutripro.data.repository

import com.health.nutripro.data.local.dao.GoalDao
import com.health.nutripro.data.local.entity.GoalEntity
import com.health.nutripro.domain.model.Goal
import com.health.nutripro.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GoalRepositoryImpl(private val dao: GoalDao) : GoalRepository {
    override fun getGoal(): Flow<Goal> = dao.getGoal().map { entity ->
        entity?.let {
            Goal(it.calorieGoal, it.proteinGoal, it.fatGoal, it.fiberGoal)
        } ?: Goal.DEFAULT
    }

    override suspend fun updateGoal(goal: Goal) {
        dao.upsertGoal(GoalEntity(1, goal.calorie, goal.protein, goal.fat, goal.fiber))
    }
}

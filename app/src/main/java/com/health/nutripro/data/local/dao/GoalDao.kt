package com.health.nutripro.data.local.dao

import androidx.room.*
import com.health.nutripro.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE id = 1")
    fun getGoal(): Flow<GoalEntity?>

    @Upsert
    suspend fun upsertGoal(goal: GoalEntity)
}

// Queries the app needs over the tasks table.
package com.gamenotif.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE deleted = 0 ORDER BY next_fire_at IS NULL, next_fire_at")
    fun observeVisible(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun get(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE deleted = 0 AND state = 'active'")
    suspend fun active(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE updated_at > :since")
    suspend fun changedSince(since: Long): List<TaskEntity>

    @Upsert
    suspend fun upsert(task: TaskEntity)
}

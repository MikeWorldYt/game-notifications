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

    @Query("SELECT image_path FROM tasks WHERE id = :id")
    suspend fun imagePath(id: String): String?

    @Query("UPDATE tasks SET image_path = :path WHERE id = :id")
    suspend fun setImagePath(id: String, path: String?)

    @Query("SELECT id, image_path FROM tasks WHERE deleted = 0 AND image_path IS NOT NULL")
    fun observeImages(): Flow<List<TaskImageRow>>

    @Query("SELECT id FROM tasks WHERE deleted = 0 AND skipped = 1")
    fun observeSkipped(): Flow<List<String>>

    @Query("SELECT skipped FROM tasks WHERE id = :id")
    suspend fun skipped(id: String): Boolean?

    @Query("UPDATE tasks SET skipped = :skipped WHERE id = :id")
    suspend fun setSkipped(id: String, skipped: Boolean)

    @Upsert
    suspend fun upsert(task: TaskEntity)
}

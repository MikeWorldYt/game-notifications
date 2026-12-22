// Room row for the tasks table; same shape as the server table, times as UTC epoch millis.
package com.gamenotif.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val name: String,
    val game: String,
    val type: String,
    val params: String,
    val state: String,
    @ColumnInfo(name = "next_fire_at") val nextFireAt: Long?,
    @ColumnInfo(name = "last_completed_at") val lastCompletedAt: Long?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    val deleted: Boolean,
    @ColumnInfo(name = "image_path") val imagePath: String? = null,
    @ColumnInfo(defaultValue = "0") val skipped: Boolean = false,
)

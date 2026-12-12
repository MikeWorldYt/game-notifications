// Wire format of a task for sync, field for field the server's TaskDto; kept apart from the Room row.
package com.gamenotif.app.sync

import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskType

data class TaskDto(
    val id: String,
    val name: String,
    val game: String,
    val type: TaskType,
    // JSON object text in the TaskParamsCodec shape.
    val params: String,
    val state: TaskState,
    val nextFireAt: Long?,
    val lastCompletedAt: Long?,
    val updatedAt: Long,
    val deleted: Boolean,
)

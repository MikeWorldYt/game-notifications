// Converts between Room rows and the core Task model.
package com.gamenotif.app.data

import com.gamenotif.core.Task
import com.gamenotif.core.TaskParamsCodec
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskType
import java.time.Instant

fun TaskEntity.toTask(): Task = Task(
    id = id,
    name = name,
    game = game,
    params = TaskParamsCodec.decode(TaskType.fromKey(type), params),
    state = TaskState.fromKey(state),
    nextFireAt = nextFireAt?.let(Instant::ofEpochMilli),
    lastCompletedAt = lastCompletedAt?.let(Instant::ofEpochMilli),
    updatedAt = Instant.ofEpochMilli(updatedAt),
    deleted = deleted,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    name = name,
    game = game,
    type = TaskType.of(params).key,
    params = TaskParamsCodec.encode(params),
    state = state.key,
    nextFireAt = nextFireAt?.toEpochMilli(),
    lastCompletedAt = lastCompletedAt?.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
    deleted = deleted,
)

// Maps the core Task to the sync DTO and the DTO to the server's camelCase task JSON.
package com.gamenotif.app.sync

import com.gamenotif.core.Task
import com.gamenotif.core.TaskParamsCodec
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskType
import org.json.JSONObject
import java.time.Instant

fun Task.toDto(): TaskDto = TaskDto(
    id = id,
    name = name,
    game = game,
    type = TaskType.of(params),
    params = TaskParamsCodec.encode(params),
    state = state,
    nextFireAt = nextFireAt?.toEpochMilli(),
    lastCompletedAt = lastCompletedAt?.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
    deleted = deleted,
)

fun TaskDto.toTask(): Task = Task(
    id = id,
    name = name,
    game = game,
    params = TaskParamsCodec.decode(type, params),
    state = state,
    nextFireAt = nextFireAt?.let(Instant::ofEpochMilli),
    lastCompletedAt = lastCompletedAt?.let(Instant::ofEpochMilli),
    updatedAt = Instant.ofEpochMilli(updatedAt),
    deleted = deleted,
)

fun TaskDto.toJson(): JSONObject = JSONObject()
    .put("id", id)
    .put("name", name)
    .put("game", game)
    .put("type", type.key)
    .put("params", JSONObject(params))
    .put("state", state.key)
    .put("nextFireAt", nextFireAt ?: JSONObject.NULL)
    .put("lastCompletedAt", lastCompletedAt ?: JSONObject.NULL)
    .put("updatedAt", updatedAt)
    .put("deleted", deleted)

// The server omits default values, so nullable and boolean fields are read leniently.
fun JSONObject.toTaskDto(): TaskDto = TaskDto(
    id = getString("id"),
    name = getString("name"),
    game = getString("game"),
    type = TaskType.fromKey(getString("type")),
    params = getJSONObject("params").toString(),
    state = TaskState.fromKey(getString("state")),
    nextFireAt = optLongOrNull("nextFireAt"),
    lastCompletedAt = optLongOrNull("lastCompletedAt"),
    updatedAt = getLong("updatedAt"),
    deleted = optBoolean("deleted", false),
)

private fun JSONObject.optLongOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)

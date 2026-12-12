// JDBC binding between the tasks table and TaskDto, kept apart from the sync rules.
package com.gamenotif.server.db

import com.gamenotif.server.model.TaskDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.Types
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

internal const val TASK_COLUMNS =
    "id, name, game, type, params, state, next_fire_at, last_completed_at, updated_at, deleted"

internal fun ResultSet.toTask(): TaskDto = TaskDto(
    id = getObject("id", UUID::class.java),
    name = getString("name"),
    game = getString("game"),
    type = getString("type"),
    params = Json.parseToJsonElement(getString("params")).jsonObject,
    state = getString("state"),
    nextFireAt = getMillis("next_fire_at"),
    lastCompletedAt = getMillis("last_completed_at"),
    updatedAt = requireNotNull(getMillis("updated_at")) { "updated_at is NOT NULL" },
    deleted = getBoolean("deleted"),
)

// Binds every column except id, in TASK_COLUMNS order, starting at the given index.
internal fun PreparedStatement.bindFields(task: TaskDto, start: Int) {
    setString(start, task.name)
    setString(start + 1, task.game)
    setString(start + 2, task.type)
    setString(start + 3, task.params.toString())
    setString(start + 4, task.state)
    setMillis(start + 5, task.nextFireAt)
    setMillis(start + 6, task.lastCompletedAt)
    setMillis(start + 7, task.updatedAt)
    setBoolean(start + 8, task.deleted)
}

internal fun PreparedStatement.setMillis(index: Int, millis: Long?) {
    if (millis == null) {
        setNull(index, Types.TIMESTAMP_WITH_TIMEZONE)
    } else {
        setObject(index, OffsetDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC))
    }
}

private fun ResultSet.getMillis(column: String): Long? =
    getObject(column, OffsetDateTime::class.java)?.toInstant()?.toEpochMilli()

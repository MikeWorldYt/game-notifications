// Wire format of a task for sync; instants are UTC epoch millis and params stay opaque JSON.
package com.gamenotif.server.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.util.UUID

@Serializable
data class TaskDto(
    @Serializable(with = UuidSerializer::class) val id: UUID,
    val name: String,
    val game: String,
    val type: String,
    val params: JsonObject,
    val state: String,
    val nextFireAt: Long? = null,
    val lastCompletedAt: Long? = null,
    val updatedAt: Long,
    val deleted: Boolean = false,
)

@Serializable
data class SyncPayload(val tasks: List<TaskDto>)

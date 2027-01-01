// Shared task model so app and server compute the same next fire instant.
package com.gamenotif.core

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

enum class TaskState(val key: String) {
    ACTIVE("active"),
    WAITING("waiting"),
    COMPLETED("completed");

    companion object {
        fun fromKey(key: String): TaskState =
            entries.firstOrNull { it.key == key } ?: throw IllegalArgumentException("Unknown task state: $key")
    }
}

sealed interface TaskParams {
    // Lead times of the optional "coming up" alerts before each fire; empty means none.
    val preAlerts: List<Duration> get() = emptyList()

    data class Reset(
        val time: LocalTime,
        val zone: ZoneId,
        override val preAlerts: List<Duration> = emptyList(),
    ) : TaskParams

    data class Cooldown(val duration: Duration, override val preAlerts: List<Duration> = emptyList()) : TaskParams

    data class Deadline(
        val deadline: Instant,
        val alertsBefore: List<Duration> = DEFAULT_ALERTS,
    ) : TaskParams {
        companion object {
            val DEFAULT_ALERTS = listOf(Duration.ofDays(3), Duration.ofDays(1), Duration.ofHours(3))
        }
    }

    data class Recharge(
        val cap: Long,
        val secondsPerUnit: Long,
        val current: Long,
        val currentAt: Instant,
        val target: Long,
        override val preAlerts: List<Duration> = emptyList(),
    ) : TaskParams
}

data class Task(
    val id: String,
    val name: String,
    val game: String,
    val params: TaskParams,
    val state: TaskState,
    val nextFireAt: Instant?,
    val lastCompletedAt: Instant?,
    val updatedAt: Instant,
    val deleted: Boolean = false,
)

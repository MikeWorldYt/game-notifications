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
    // Lead time of the optional "coming up" alert before each fire; zero means none.
    val preAlert: Duration get() = Duration.ZERO

    data class Reset(
        val time: LocalTime,
        val zone: ZoneId,
        override val preAlert: Duration = Duration.ZERO,
    ) : TaskParams

    data class Cooldown(val duration: Duration, override val preAlert: Duration = Duration.ZERO) : TaskParams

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
        override val preAlert: Duration = Duration.ZERO,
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

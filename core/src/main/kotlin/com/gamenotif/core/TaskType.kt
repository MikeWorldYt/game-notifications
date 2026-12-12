// Stable keys for the task type column, shared by the app database and the server schema.
package com.gamenotif.core

enum class TaskType(val key: String) {
    RESET("reset"),
    COOLDOWN("cooldown"),
    DEADLINE("deadline"),
    RECHARGE("recharge");

    companion object {
        fun of(params: TaskParams): TaskType = when (params) {
            is TaskParams.Reset -> RESET
            is TaskParams.Cooldown -> COOLDOWN
            is TaskParams.Deadline -> DEADLINE
            is TaskParams.Recharge -> RECHARGE
        }

        fun fromKey(key: String): TaskType =
            entries.firstOrNull { it.key == key } ?: throw IllegalArgumentException("Unknown task type: $key")
    }
}

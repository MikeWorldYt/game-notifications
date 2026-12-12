// User-facing names for task types, shared by the UI and notifications.
package com.gamenotif.app.ui

import com.gamenotif.core.TaskType

fun TaskType.label(): String = when (this) {
    TaskType.RESET -> "Daily reset"
    TaskType.COOLDOWN -> "Cooldown"
    TaskType.DEADLINE -> "Deadline"
    TaskType.RECHARGE -> "Recharge"
}

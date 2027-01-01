// User-facing names for task types, shared by the UI and notifications.
package com.gamenotif.app.ui

import androidx.annotation.StringRes
import com.gamenotif.app.R
import com.gamenotif.core.TaskType

@StringRes
fun TaskType.labelRes(): Int = when (this) {
    TaskType.RESET -> R.string.type_reset
    TaskType.COOLDOWN -> R.string.type_cooldown
    TaskType.DEADLINE -> R.string.type_deadline
    TaskType.RECHARGE -> R.string.type_recharge
}

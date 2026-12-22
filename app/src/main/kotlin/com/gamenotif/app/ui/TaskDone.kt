// Single definition of "done" and "hidden", shared by the home list and the Done screen.
package com.gamenotif.app.ui

import com.gamenotif.core.Task
import com.gamenotif.core.TaskCycle
import com.gamenotif.core.TaskState
import java.time.Instant

fun isDone(task: Task, now: Instant): Boolean = task.state == TaskState.COMPLETED || TaskCycle.isDone(task, now)

// Recurring tasks always keep their live card for the next cycle; only finished one-off tasks leave home.
fun isHidden(task: Task, skipped: Set<String>): Boolean = task.id in skipped && task.state == TaskState.COMPLETED

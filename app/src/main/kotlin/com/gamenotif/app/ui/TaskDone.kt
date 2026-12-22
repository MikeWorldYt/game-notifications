// Single definition of "done" and "hidden", shared by the home list and the Done screen.
package com.gamenotif.app.ui

import com.gamenotif.core.Task
import com.gamenotif.core.TaskCycle
import com.gamenotif.core.TaskState
import java.time.Instant

fun isDone(task: Task, now: Instant): Boolean = task.state == TaskState.COMPLETED || TaskCycle.isDone(task, now)

fun isHidden(task: Task, skipped: Set<String>, now: Instant): Boolean = task.id in skipped && isDone(task, now)

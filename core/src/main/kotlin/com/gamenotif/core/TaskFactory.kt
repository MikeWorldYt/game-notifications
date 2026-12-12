// Builds a new task already scheduled, so app and server start it the same way.
package com.gamenotif.core

import java.time.Instant

object TaskFactory {
    fun create(id: String, name: String, game: String, params: TaskParams, now: Instant): Task = TaskActions.schedule(
        Task(
            id = id,
            name = name,
            game = game,
            params = params,
            state = TaskState.ACTIVE,
            nextFireAt = null,
            // A new cooldown counts as just claimed so its timer starts right away.
            lastCompletedAt = if (params is TaskParams.Cooldown) now else null,
            updatedAt = now,
        ),
        now,
    )
}

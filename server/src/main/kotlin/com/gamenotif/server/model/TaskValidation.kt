// Rejects tasks whose type, state or params core cannot parse, before they reach the database.
package com.gamenotif.server.model

import com.gamenotif.core.TaskParamsCodec
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskType

const val MAX_TASKS_PER_SYNC = 500
private const val MAX_TEXT_LENGTH = 100
private const val MAX_PARAMS_LENGTH = 4096
private const val MAX_CLOCK_SKEW_MS = 5 * 60 * 1000L

fun TaskDto.validate(nowMillis: Long = System.currentTimeMillis()) {
    require(name.length <= MAX_TEXT_LENGTH) { "Task name too long" }
    require(game.length <= MAX_TEXT_LENGTH) { "Task game too long" }
    val rawParams = params.toString()
    require(rawParams.length <= MAX_PARAMS_LENGTH) { "Task params too long" }
    require(updatedAt <= nowMillis + MAX_CLOCK_SKEW_MS) { "Task updatedAt is in the future" }
    val taskType = TaskType.fromKey(type)
    TaskState.fromKey(state)
    TaskParamsCodec.decode(taskType, rawParams)
}

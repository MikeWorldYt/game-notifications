// Rejects tasks whose type, state or params core cannot parse, before they reach the database.
package com.gamenotif.server.model

import com.gamenotif.core.TaskParamsCodec
import com.gamenotif.core.TaskState
import com.gamenotif.core.TaskType

fun TaskDto.validate() {
    val taskType = TaskType.fromKey(type)
    TaskState.fromKey(state)
    TaskParamsCodec.decode(taskType, params.toString())
}

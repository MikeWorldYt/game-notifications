// Typed per-game defaults; a template has no current value or start instant, so recharge keeps a percent target.
package com.gamenotif.app.data

import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskParamsCodec
import com.gamenotif.core.TaskType
import org.json.JSONObject

sealed interface TemplateParams {
    val type: TaskType

    data class Reset(val params: TaskParams.Reset) : TemplateParams {
        override val type = TaskType.RESET
    }

    data class Cooldown(val params: TaskParams.Cooldown) : TemplateParams {
        override val type = TaskType.COOLDOWN
    }

    data class Recharge(val cap: Long, val secondsPerUnit: Long, val targetPercent: Int) : TemplateParams {
        override val type = TaskType.RECHARGE

        init {
            require(cap > 0 && secondsPerUnit > 0) { "cap and secondsPerUnit must be positive" }
            require(targetPercent in 0..100) { "targetPercent must be within 0..100" }
        }
    }
}

object TemplateParamsCodec {
    // Reset and cooldown reuse the task params JSON so both tables share one shape.
    fun encode(params: TemplateParams): String = when (params) {
        is TemplateParams.Reset -> TaskParamsCodec.encode(params.params)
        is TemplateParams.Cooldown -> TaskParamsCodec.encode(params.params)
        is TemplateParams.Recharge -> JSONObject()
            .put("cap", params.cap)
            .put("secondsPerUnit", params.secondsPerUnit)
            .put("targetPercent", params.targetPercent)
            .toString()
    }

    fun decode(type: TaskType, raw: String): TemplateParams = when (type) {
        TaskType.RESET -> TemplateParams.Reset(TaskParamsCodec.decode(type, raw) as TaskParams.Reset)
        TaskType.COOLDOWN -> TemplateParams.Cooldown(TaskParamsCodec.decode(type, raw) as TaskParams.Cooldown)
        TaskType.RECHARGE -> JSONObject(raw).let {
            TemplateParams.Recharge(it.getLong("cap"), it.getLong("secondsPerUnit"), it.getInt("targetPercent"))
        }
        TaskType.DEADLINE -> throw IllegalArgumentException("Deadline templates are not supported")
    }
}

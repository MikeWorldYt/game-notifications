// JSON shape of per-type params as stored in tasks.params on the app and the server.
package com.gamenotif.core

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.DateTimeException
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

object TaskParamsCodec {
    private val json = Json

    fun encode(params: TaskParams): String = when (params) {
        is TaskParams.Reset -> json.encodeToString(
            ResetJson.serializer(),
            ResetJson(params.time.toString(), params.zone.id, params.preAlert.seconds),
        )
        is TaskParams.Cooldown -> json.encodeToString(
            CooldownJson.serializer(),
            CooldownJson(params.duration.seconds, params.preAlert.seconds),
        )
        is TaskParams.Deadline -> json.encodeToString(
            DeadlineJson.serializer(),
            DeadlineJson(params.deadline.toString(), params.alertsBefore.map { it.seconds }),
        )
        is TaskParams.Recharge -> json.encodeToString(
            RechargeJson.serializer(),
            RechargeJson(
                params.cap,
                params.secondsPerUnit,
                params.current,
                params.currentAt.toString(),
                params.target,
                params.preAlert.seconds,
            ),
        )
    }

    fun decode(type: TaskType, raw: String): TaskParams = try {
        when (type) {
            TaskType.RESET -> parse(ResetJson.serializer(), raw).let {
                TaskParams.Reset(LocalTime.parse(it.time), ZoneId.of(it.zone), preAlert(it.preAlertSeconds))
            }
            TaskType.COOLDOWN -> parse(CooldownJson.serializer(), raw).let {
                TaskParams.Cooldown(Duration.ofSeconds(it.durationSeconds), preAlert(it.preAlertSeconds))
            }
            TaskType.DEADLINE -> parse(DeadlineJson.serializer(), raw).let { d ->
                TaskParams.Deadline(Instant.parse(d.deadline), d.alertsBeforeSeconds.map(Duration::ofSeconds))
            }
            TaskType.RECHARGE -> parse(RechargeJson.serializer(), raw).let {
                TaskParams.Recharge(
                    it.cap,
                    it.secondsPerUnit,
                    it.current,
                    Instant.parse(it.currentAt),
                    it.target,
                    preAlert(it.preAlertSeconds),
                )
            }
        }
    } catch (e: SerializationException) {
        throw IllegalArgumentException("Malformed ${type.key} params: ${e.message}", e)
    } catch (e: DateTimeException) {
        throw IllegalArgumentException("Malformed ${type.key} params: ${e.message}", e)
    }

    private fun preAlert(seconds: Long): Duration {
        require(seconds >= 0) { "preAlertSeconds must not be negative" }
        return Duration.ofSeconds(seconds)
    }

    private fun <T> parse(serializer: KSerializer<T>, raw: String): T = json.decodeFromString(serializer, raw)

    // Json omits default values, so preAlertSeconds is absent when zero and older rows keep the same shape.
    @Serializable
    private data class ResetJson(val time: String, val zone: String, val preAlertSeconds: Long = 0)

    @Serializable
    private data class CooldownJson(val durationSeconds: Long, val preAlertSeconds: Long = 0)

    @Serializable
    private data class DeadlineJson(val deadline: String, val alertsBeforeSeconds: List<Long>)

    @Serializable
    private data class RechargeJson(
        val cap: Long,
        val secondsPerUnit: Long,
        val current: Long,
        val currentAt: String,
        val target: Long,
        val preAlertSeconds: Long = 0,
    )
}

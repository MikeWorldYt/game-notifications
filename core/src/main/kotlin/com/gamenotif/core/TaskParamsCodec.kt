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
    private val json = Json { ignoreUnknownKeys = true }
    private val maxLeadSeconds = Duration.ofDays(365).seconds

    fun encode(params: TaskParams): String = when (params) {
        is TaskParams.Reset -> json.encodeToString(
            ResetJson.serializer(),
            ResetJson(params.time.toString(), params.zone.id, single(params.preAlerts), many(params.preAlerts)),
        )
        is TaskParams.Cooldown -> json.encodeToString(
            CooldownJson.serializer(),
            CooldownJson(params.duration.seconds, single(params.preAlerts), many(params.preAlerts)),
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
                single(params.preAlerts),
                many(params.preAlerts),
            ),
        )
    }

    fun decode(type: TaskType, raw: String): TaskParams = try {
        when (type) {
            TaskType.RESET -> parse(ResetJson.serializer(), raw).let {
                TaskParams.Reset(LocalTime.parse(it.time), ZoneId.of(it.zone), preAlerts(it.preAlertSeconds, it.preAlertsSeconds))
            }
            TaskType.COOLDOWN -> parse(CooldownJson.serializer(), raw).let {
                TaskParams.Cooldown(Duration.ofSeconds(it.durationSeconds), preAlerts(it.preAlertSeconds, it.preAlertsSeconds))
            }
            TaskType.DEADLINE -> parse(DeadlineJson.serializer(), raw).let { d ->
                TaskParams.Deadline(Instant.parse(d.deadline), d.alertsBeforeSeconds.map(::lead))
            }
            TaskType.RECHARGE -> parse(RechargeJson.serializer(), raw).let {
                TaskParams.Recharge(
                    it.cap,
                    it.secondsPerUnit,
                    it.current,
                    Instant.parse(it.currentAt),
                    it.target,
                    preAlerts(it.preAlertSeconds, it.preAlertsSeconds),
                )
            }
        }
    } catch (e: SerializationException) {
        throw IllegalArgumentException("Malformed ${type.key} params: ${e.message}", e)
    } catch (e: DateTimeException) {
        throw IllegalArgumentException("Malformed ${type.key} params: ${e.message}", e)
    }

    // A lone pre-alert keeps the old single key; older strict readers reject rows with the list key.
    private fun single(leads: List<Duration>): Long = leads.singleOrNull()?.seconds ?: 0

    private fun many(leads: List<Duration>): List<Long> = if (leads.size > 1) leads.map { it.seconds } else emptyList()

    private fun preAlerts(single: Long, many: List<Long>): List<Duration> {
        val all = many + single
        require(all.all { it >= 0 }) { "Pre-alert seconds must not be negative" }
        return all.map(::lead).filter { it > Duration.ZERO }.distinct().sorted()
    }

    // Clamped, not rejected: a huge synced value would overflow date math, and an error would make the row unreadable.
    private fun lead(seconds: Long): Duration = Duration.ofSeconds(seconds.coerceIn(0, maxLeadSeconds))

    private fun <T> parse(serializer: KSerializer<T>, raw: String): T = json.decodeFromString(serializer, raw)

    // Json omits default values, so pre-alert keys are absent when unused and older rows keep the same shape.
    @Serializable
    private data class ResetJson(
        val time: String,
        val zone: String,
        val preAlertSeconds: Long = 0,
        val preAlertsSeconds: List<Long> = emptyList(),
    )

    @Serializable
    private data class CooldownJson(
        val durationSeconds: Long,
        val preAlertSeconds: Long = 0,
        val preAlertsSeconds: List<Long> = emptyList(),
    )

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
        val preAlertsSeconds: List<Long> = emptyList(),
    )
}

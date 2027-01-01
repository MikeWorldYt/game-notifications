package com.gamenotif.core

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class TaskContractTest {
    private val now = Instant.parse("2026-12-11T10:00:00Z")

    private fun task(params: TaskParams, updatedAt: Instant = now, name: String = "t") = Task(
        id = "id-1", name = name, game = "g", params = params, state = TaskState.ACTIVE,
        nextFireAt = null, lastCompletedAt = null, updatedAt = updatedAt,
    )

    @Test
    fun latestUpdatedAtWinsOnBothSides() {
        val older = task(TaskParams.Cooldown(Duration.ofHours(1)), now, "old")
        val newer = task(TaskParams.Cooldown(Duration.ofHours(1)), now.plusSeconds(1), "new")
        assertSame(newer, TaskSync.resolveOnServer(older, newer))
        assertSame(newer, TaskSync.resolveOnServer(newer, older))
        assertSame(newer, TaskSync.resolveOnClient(older, newer))
        assertSame(newer, TaskSync.resolveOnClient(newer, older))
        assertSame(newer, TaskSync.resolveOnClient(null, newer))
    }

    @Test
    fun serverRowWinsTies() {
        val serverRow = task(TaskParams.Cooldown(Duration.ofHours(1)), name = "server")
        val clientRow = task(TaskParams.Cooldown(Duration.ofHours(1)), name = "client")
        assertSame(serverRow, TaskSync.resolveOnServer(stored = serverRow, fromClient = clientRow))
        assertSame(serverRow, TaskSync.resolveOnClient(local = clientRow, fromServer = serverRow))
    }

    @Test
    fun codecRoundTripsEveryType() {
        val all = listOf(
            TaskParams.Reset(LocalTime.of(13, 0), ZoneId.of("America/Mexico_City")),
            TaskParams.Cooldown(Duration.ofHours(3)),
            TaskParams.Deadline(Instant.parse("2026-12-17T00:00:00Z")),
            TaskParams.Recharge(cap = 64, secondsPerUnit = 30, current = 5, currentAt = now, target = 60),
        )
        all.forEach { assertEquals(it, TaskParamsCodec.decode(TaskType.of(it), TaskParamsCodec.encode(it))) }
    }

    @Test
    fun codecReadsExistingRowShapeAndRejectsMalformed() {
        val stored = """{"deadline":"2026-12-17T00:00:00Z","alertsBeforeSeconds":[86400]}"""
        assertEquals(
            TaskParams.Deadline(Instant.parse("2026-12-17T00:00:00Z"), listOf(Duration.ofDays(1))),
            TaskParamsCodec.decode(TaskType.DEADLINE, stored),
        )
        assertFailsWith<IllegalArgumentException> { TaskParamsCodec.decode(TaskType.RESET, """{"time":"13:00"}""") }
        assertFailsWith<IllegalArgumentException> { TaskParamsCodec.decode(TaskType.RESET, """{"time":"x","zone":"UTC"}""") }
        assertFailsWith<IllegalArgumentException> { TaskType.fromKey("daily") }
        assertFailsWith<IllegalArgumentException> { TaskState.fromKey("done") }
    }

    @Test
    fun codecReadsSinglePreAlertAndKeepsItsKeyUntilThereAreSeveral() {
        val one = TaskParams.Cooldown(Duration.ofHours(3), listOf(Duration.ofMinutes(15)))
        val stored = """{"durationSeconds":10800,"preAlertSeconds":900}"""
        assertEquals(one, TaskParamsCodec.decode(TaskType.COOLDOWN, stored))
        assertEquals(stored, TaskParamsCodec.encode(one))

        val several = one.copy(preAlerts = listOf(Duration.ofMinutes(5), Duration.ofHours(1)))
        val encoded = TaskParamsCodec.encode(several)
        assertEquals("""{"durationSeconds":10800,"preAlertsSeconds":[300,3600]}""", encoded)
        assertEquals(several, TaskParamsCodec.decode(TaskType.COOLDOWN, encoded))
        assertFailsWith<IllegalArgumentException> {
            TaskParamsCodec.decode(TaskType.COOLDOWN, """{"durationSeconds":1,"preAlertsSeconds":[-1]}""")
        }
        val huge = """{"durationSeconds":10800,"preAlertSeconds":${Long.MAX_VALUE},"later":1}"""
        assertEquals(one.copy(preAlerts = listOf(Duration.ofDays(365))), TaskParamsCodec.decode(TaskType.COOLDOWN, huge))
    }

    @Test
    fun claimAppliesPerTypeRule() {
        val cooldown = TaskActions.claim(task(TaskParams.Cooldown(Duration.ofHours(3))), now)
        assertEquals(now.plus(Duration.ofHours(3)), cooldown.nextFireAt)
        assertEquals(now, cooldown.lastCompletedAt)
        assertEquals(TaskState.ACTIVE, cooldown.state)

        val recharge = TaskActions.claim(task(TaskParams.Recharge(64, 30, 40, now.minusSeconds(600), 60)), now)
        assertEquals(TaskParams.Recharge(64, 30, 0, now, 60), recharge.params)
        assertEquals(now.plusSeconds(60 * 30), recharge.nextFireAt)

        val deadline = TaskActions.claim(task(TaskParams.Deadline(now.plus(Duration.ofDays(5)))), now)
        assertEquals(TaskState.COMPLETED, deadline.state)
        assertNull(deadline.nextFireAt)
        assertEquals(now, deadline.updatedAt)
    }
}

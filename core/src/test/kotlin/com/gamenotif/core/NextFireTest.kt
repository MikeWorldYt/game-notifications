package com.gamenotif.core

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NextFireTest {
    private val mexico = ZoneId.of("America/Mexico_City")
    private val blueArchive = TaskParams.Reset(LocalTime.of(13, 0), mexico)

    private fun at(zone: ZoneId, y: Int, m: Int, d: Int, h: Int, min: Int = 0): Instant =
        ZonedDateTime.of(y, m, d, h, min, 0, 0, zone).toInstant()

    @Test
    fun resetBeforeTimeFiresToday() {
        val now = at(mexico, 2026, 12, 11, 9)
        assertEquals(at(mexico, 2026, 12, 11, 13), NextFire.resetNext(blueArchive, now))
    }

    @Test
    fun resetAfterTimeFiresTomorrow() {
        val now = at(mexico, 2026, 12, 11, 13)
        assertEquals(at(mexico, 2026, 12, 12, 13), NextFire.resetNext(blueArchive, now))
    }

    @Test
    fun resetKeepsLocalTimeAcrossDst() {
        val newYork = ZoneId.of("America/New_York")
        val p = TaskParams.Reset(LocalTime.of(9, 0), newYork)
        val now = at(newYork, 2026, 3, 7, 10)
        assertEquals(at(newYork, 2026, 3, 8, 9), NextFire.resetNext(p, now))
        assertEquals(Duration.ofHours(22), Duration.between(now, NextFire.resetNext(p, now)))
    }

    @Test
    fun cooldownIsClaimTimePlusDuration() {
        val claimed = Instant.parse("2026-12-11T10:00:00Z")
        val p = TaskParams.Cooldown(Duration.ofHours(3))
        assertEquals(Instant.parse("2026-12-11T13:00:00Z"), NextFire.cooldownNext(p, claimed))
    }

    @Test
    fun cooldownNeverClaimedHasNoFire() {
        assertNull(NextFire.cooldownNext(TaskParams.Cooldown(Duration.ofHours(3)), null))
    }

    @Test
    fun deadlinePicksEarliestFutureAlert() {
        val p = TaskParams.Deadline(Instant.parse("2026-12-17T00:00:00Z"))
        assertEquals(
            Instant.parse("2026-12-14T00:00:00Z"),
            NextFire.deadlineNext(p, Instant.parse("2026-12-11T00:00:00Z")),
        )
        assertEquals(
            Instant.parse("2026-12-16T00:00:00Z"),
            NextFire.deadlineNext(p, Instant.parse("2026-12-14T00:00:00Z")),
        )
        assertEquals(
            Instant.parse("2026-12-16T21:00:00Z"),
            NextFire.deadlineNext(p, Instant.parse("2026-12-16T00:00:00Z")),
        )
        assertNull(NextFire.deadlineNext(p, Instant.parse("2026-12-16T21:00:00Z")))
    }

    @Test
    fun rechargeWplaceExamples() {
        val start = Instant.parse("2026-12-11T00:00:00Z")
        val base = TaskParams.Recharge(cap = 12_000, secondsPerUnit = 30, current = 3_700, currentAt = start, target = 6_000)
        assertEquals(start.plus(Duration.ofHours(19).plusMinutes(10)), NextFire.rechargeNext(base))

        val pct = NextFire.targetFromPercent(12_000, 80)
        assertEquals(9_600, pct)
        assertEquals(start.plus(Duration.ofHours(49).plusMinutes(10)), NextFire.rechargeNext(base.copy(target = pct)))
    }

    @Test
    fun rechargeValueIsCappedAndNonNegative() {
        val start = Instant.parse("2026-12-11T00:00:00Z")
        val p = TaskParams.Recharge(12_000, 30, 3_700, start, 9_600)
        assertEquals(3_700 + 120, NextFire.rechargeValueAt(p, start.plusSeconds(3_600)))
        assertEquals(12_000, NextFire.rechargeValueAt(p, start.plus(Duration.ofDays(30))))
        assertEquals(3_700, NextFire.rechargeValueAt(p, start.minusSeconds(60)))
    }

    @Test
    fun preAlertsAreArmedOneAfterAnotherAndPastOnesSkipped() {
        val fireAt = Instant.parse("2026-12-11T12:00:00Z")
        val leads = listOf(Duration.ofMinutes(5), Duration.ofHours(1))
        val task = Task(
            id = "1", name = "Claim", game = "g", params = TaskParams.Cooldown(Duration.ofHours(3), leads),
            state = TaskState.ACTIVE, nextFireAt = fireAt, lastCompletedAt = null, updatedAt = Instant.EPOCH,
        )
        val hourBefore = fireAt.minus(Duration.ofHours(1))
        val fiveBefore = fireAt.minus(Duration.ofMinutes(5))

        assertEquals(hourBefore, NextFire.preAlertAt(task, fireAt.minus(Duration.ofHours(2))))
        assertEquals(fiveBefore, NextFire.preAlertAt(task, hourBefore))
        assertEquals(fiveBefore, NextFire.preAlertAt(task, fireAt.minus(Duration.ofMinutes(30))))
        assertNull(NextFire.preAlertAt(task, fiveBefore))
        assertNull(NextFire.preAlertAt(task.copy(nextFireAt = null), Instant.EPOCH))
        assertNull(NextFire.preAlertAt(task.copy(params = TaskParams.Cooldown(Duration.ofHours(3))), Instant.EPOCH))
    }

    @Test
    fun completedTaskHasNoFire() {
        val task = Task(
            id = "1", name = "Daily", game = "Blue Archive", params = blueArchive,
            state = TaskState.COMPLETED, nextFireAt = null, lastCompletedAt = null,
            updatedAt = Instant.EPOCH,
        )
        assertNull(NextFire.compute(task, Instant.now()))
        assertEquals(
            at(mexico, 2026, 12, 11, 13),
            NextFire.compute(task.copy(state = TaskState.ACTIVE), at(mexico, 2026, 12, 11, 9)),
        )
    }
}

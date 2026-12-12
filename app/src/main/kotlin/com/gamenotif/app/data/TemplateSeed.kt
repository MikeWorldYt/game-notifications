// Rows written by the 2-to-3 migration; the templates table is kept for user data but no longer read.
package com.gamenotif.app.data

import com.gamenotif.core.TaskParams
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

object TemplateSeed {
    fun defaults(now: Instant): List<TemplateEntity> = listOf(
        template(
            id = "blue-archive-reset",
            game = "Blue Archive",
            name = "Daily tasks",
            params = TemplateParams.Reset(TaskParams.Reset(LocalTime.of(13, 0), ZoneId.of("America/Mexico_City"))),
            now = now,
        ),
        template(
            id = "wplace-recharge",
            game = "Wplace",
            name = "Pixels",
            params = TemplateParams.Recharge(cap = 12_000, secondsPerUnit = 30, targetPercent = 80),
            now = now,
        ),
    )

    private fun template(id: String, game: String, name: String, params: TemplateParams, now: Instant) = TemplateEntity(
        id = id,
        game = game,
        name = name,
        type = params.type.key,
        params = TemplateParamsCodec.encode(params),
        updatedAt = now.toEpochMilli(),
    )
}

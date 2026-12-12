// Renders user title/body templates; anything unusable falls back to the built-in text so a reminder is never empty.
package com.gamenotif.app.alarm

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class TemplateInput(val game: String, val task: String, val kind: String, val fireAt: Instant?, val inText: String)

object NotificationTemplate {
    const val TITLE_MAX = 80
    const val BODY_MAX = 240

    private val TOKEN = Regex("\\{(\\w+)\\}")
    private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun values(input: TemplateInput, zone: ZoneId): Map<String, String> = mapOf(
        "game" to input.game.trim(),
        "task" to input.task.trim(),
        "kind" to input.kind,
        "time" to input.fireAt?.let { TIME_FORMAT.format(it.atZone(zone)) }.orEmpty(),
        "in" to input.inText,
    )

    // The lambda form keeps '$' and '\' in user values literal instead of group references.
    fun render(template: String, values: Map<String, String>, fallback: String, maxLength: Int): String {
        if (template.isBlank()) return fallback
        val text = TOKEN.replace(template) { values[it.groupValues[1]] ?: it.value }.trim()
        return if (text.isBlank()) fallback else text.take(maxLength)
    }
}

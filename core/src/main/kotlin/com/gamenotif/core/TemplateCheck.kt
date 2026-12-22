// Finds mistakes in notification text templates so a broken placeholder never reaches the stored template.
package com.gamenotif.core

object TemplateCheck {
    val NAMES = listOf("game", "task", "time", "in", "kind")

    fun problems(template: String): List<String> {
        val found = mutableListOf<String>()
        var i = 0
        while (i < template.length) {
            when (template[i]) {
                '}' -> {
                    found += "Unexpected } without a matching {"
                    i++
                }
                '{' -> {
                    val close = template.indexOf('}', i + 1)
                    val nextOpen = template.indexOf('{', i + 1)
                    if (close == -1 || (nextOpen != -1 && nextOpen < close)) {
                        found += "Missing } to close the { at position ${i + 1}"
                        i++
                    } else {
                        nameProblem(template.substring(i + 1, close))?.let { found += it }
                        i = close + 1
                    }
                }
                else -> i++
            }
        }
        return found
    }

    private fun nameProblem(name: String): String? {
        if (name.isEmpty()) return "Empty {} - put a name inside, like {game}"
        if (name in NAMES) return null
        val closest = NAMES.minBy { distance(name, it) }
        return if (distance(name, closest) <= 2) {
            "Unknown {$name} - did you mean {$closest}?"
        } else {
            "Unknown {$name} - use ${NAMES.joinToString(", ") { "{$it}" }}"
        }
    }

    private fun distance(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }
}

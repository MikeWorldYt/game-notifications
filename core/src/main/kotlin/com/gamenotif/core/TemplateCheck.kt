// Finds mistakes in notification text templates so a broken placeholder never reaches the stored template.
package com.gamenotif.core

sealed interface TemplateProblem {
    data object UnexpectedClose : TemplateProblem
    data class Unclosed(val position: Int) : TemplateProblem
    data object Empty : TemplateProblem
    data class Unknown(val name: String, val suggestion: String?) : TemplateProblem
}

object TemplateCheck {
    val NAMES = listOf("game", "task", "time", "in", "kind")

    fun problems(template: String): List<TemplateProblem> {
        val found = mutableListOf<TemplateProblem>()
        var i = 0
        while (i < template.length) {
            when (template[i]) {
                '}' -> {
                    found += TemplateProblem.UnexpectedClose
                    i++
                }
                '{' -> {
                    val close = template.indexOf('}', i + 1)
                    val nextOpen = template.indexOf('{', i + 1)
                    if (close == -1 || (nextOpen != -1 && nextOpen < close)) {
                        found += TemplateProblem.Unclosed(i + 1)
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

    private fun nameProblem(name: String): TemplateProblem? {
        if (name.isEmpty()) return TemplateProblem.Empty
        if (name in NAMES) return null
        val closest = NAMES.minBy { distance(name, it) }
        return TemplateProblem.Unknown(name, closest.takeIf { distance(name, it) <= 2 })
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

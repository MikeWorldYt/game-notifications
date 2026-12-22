// Ends the short "done" look after a check: recurring cards turn into the next cycle's card, finished one-off cards leave home.
package com.gamenotif.app.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val AUTO_LEAVE_DELAY_MS = 20_000L
private const val EXIT_ANIMATION_MS = 400L

class AutoLeaver(
    private val scope: CoroutineScope,
    private val canLeave: suspend (String) -> Boolean,
    private val hide: suspend (String) -> Unit,
) {
    private val jobs = mutableMapOf<String, Job>()
    private val _graced = MutableStateFlow<Set<String>>(emptySet())
    val graced: StateFlow<Set<String>> = _graced
    private val _leaving = MutableStateFlow<Set<String>>(emptySet())
    val leaving: StateFlow<Set<String>> = _leaving

    fun schedule(id: String) {
        cancel(id)
        _graced.update { it + id }
        jobs[id] = scope.launch {
            delay(AUTO_LEAVE_DELAY_MS)
            _graced.update { it - id }
            if (!canLeave(id)) return@launch
            _leaving.update { it + id }
            delay(EXIT_ANIMATION_MS)
            if (canLeave(id)) hide(id) else _leaving.update { it - id }
        }
    }

    fun cancel(id: String) {
        jobs.remove(id)?.cancel()
        _graced.update { it - id }
        _leaving.update { it - id }
    }
}

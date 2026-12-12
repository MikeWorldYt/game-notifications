// One conflict rule for app and server sync: the latest updated_at wins.
package com.gamenotif.core

import java.time.Instant

enum class TieWinner { STORED, INCOMING }

object TaskSync {
    // On equal updated_at the server's row wins: the server keeps its stored row, the app takes the server's row.
    fun resolveOnServer(stored: Task?, fromClient: Task): Task = resolve(stored, fromClient, TieWinner.STORED)

    fun resolveOnClient(local: Task?, fromServer: Task): Task = resolve(local, fromServer, TieWinner.INCOMING)

    fun resolve(stored: Task?, incoming: Task, tieWinner: TieWinner): Task {
        require(stored == null || stored.id == incoming.id) { "Cannot resolve tasks with different ids" }
        if (stored == null) return incoming
        return if (incomingWins(stored.updatedAt, incoming.updatedAt, tieWinner)) incoming else stored
    }

    fun incomingWins(storedUpdatedAt: Instant?, incomingUpdatedAt: Instant, tieWinner: TieWinner): Boolean {
        if (storedUpdatedAt == null) return true
        val order = incomingUpdatedAt.compareTo(storedUpdatedAt)
        return order > 0 || (order == 0 && tieWinner == TieWinner.INCOMING)
    }
}

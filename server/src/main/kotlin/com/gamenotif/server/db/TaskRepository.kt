// Task persistence with the sync rule: the row with the latest updated_at wins.
package com.gamenotif.server.db

import com.gamenotif.core.TaskSync
import com.gamenotif.core.TieWinner
import com.gamenotif.server.model.TaskDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.time.Instant
import java.util.UUID
import javax.sql.DataSource

class TaskRepository(private val dataSource: DataSource) {

    suspend fun changedSince(sinceMillis: Long): List<TaskDto> = withContext(Dispatchers.IO) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "SELECT $TASK_COLUMNS FROM tasks WHERE updated_at > ? ORDER BY updated_at",
            ).use { st ->
                st.setMillis(1, sinceMillis)
                st.executeQuery().use { rs -> buildList { while (rs.next()) add(rs.toTask()) } }
            }
        }
    }

    suspend fun upsertAll(tasks: List<TaskDto>): List<TaskDto> = withContext(Dispatchers.IO) {
        dataSource.inTransaction { conn -> tasks.map { upsert(conn, it) } }
    }

    private fun upsert(conn: Connection, incoming: TaskDto): TaskDto {
        val stored = findForUpdate(conn, incoming.id)
        val incomingWins = TaskSync.incomingWins(
            stored?.let { Instant.ofEpochMilli(it.updatedAt) },
            Instant.ofEpochMilli(incoming.updatedAt),
            TieWinner.STORED,
        )
        if (!incomingWins) return requireNotNull(stored)
        if (stored == null) insert(conn, incoming) else update(conn, incoming)
        return incoming
    }

    private fun findForUpdate(conn: Connection, id: UUID): TaskDto? =
        conn.prepareStatement("SELECT $TASK_COLUMNS FROM tasks WHERE id = ? FOR UPDATE").use { st ->
            st.setObject(1, id)
            st.executeQuery().use { rs -> if (rs.next()) rs.toTask() else null }
        }

    private fun insert(conn: Connection, task: TaskDto) {
        conn.prepareStatement("INSERT INTO tasks ($TASK_COLUMNS) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)").use { st ->
            st.setObject(1, task.id)
            st.bindFields(task, start = 2)
            st.executeUpdate()
        }
    }

    private fun update(conn: Connection, task: TaskDto) {
        conn.prepareStatement(
            """
            UPDATE tasks SET name = ?, game = ?, type = ?, params = ?, state = ?,
                next_fire_at = ?, last_completed_at = ?, updated_at = ?, deleted = ?
            WHERE id = ?
            """,
        ).use { st ->
            st.bindFields(task, start = 1)
            st.setObject(10, task.id)
            st.executeUpdate()
        }
    }
}

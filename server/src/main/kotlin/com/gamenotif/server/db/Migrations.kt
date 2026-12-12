// Ordered schema steps applied once each on startup; append new steps, never edit applied ones.
package com.gamenotif.server.db

import javax.sql.DataSource

object Migrations {
    private val steps = listOf(
        """
        CREATE TABLE tasks (
            id UUID PRIMARY KEY,
            name TEXT NOT NULL,
            game TEXT NOT NULL,
            type VARCHAR(16) NOT NULL,
            params TEXT NOT NULL,
            state VARCHAR(16) NOT NULL,
            next_fire_at TIMESTAMP WITH TIME ZONE,
            last_completed_at TIMESTAMP WITH TIME ZONE,
            updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
            deleted BOOLEAN NOT NULL DEFAULT FALSE
        )
        """,
        "CREATE INDEX tasks_updated_at_idx ON tasks (updated_at)",
        """
        CREATE TABLE templates (
            id UUID PRIMARY KEY,
            game TEXT NOT NULL,
            name TEXT NOT NULL,
            type VARCHAR(16) NOT NULL,
            params TEXT NOT NULL,
            updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        )
        """,
    )

    fun apply(dataSource: DataSource) {
        dataSource.inTransaction { conn ->
            conn.createStatement().use { it.execute("CREATE TABLE IF NOT EXISTS schema_version (version INT NOT NULL)") }
            val current = conn.createStatement().use { st ->
                st.executeQuery("SELECT COALESCE(MAX(version), 0) FROM schema_version").use { rs ->
                    rs.next()
                    rs.getInt(1)
                }
            }
            for (index in current until steps.size) {
                conn.createStatement().use { it.execute(steps[index]) }
                conn.prepareStatement("INSERT INTO schema_version (version) VALUES (?)").use {
                    it.setInt(1, index + 1)
                    it.executeUpdate()
                }
            }
        }
    }
}

package com.gamenotif.server

import com.gamenotif.server.db.Database
import com.gamenotif.server.db.Migrations
import com.gamenotif.server.db.TaskRepository
import com.gamenotif.server.model.SyncPayload
import com.gamenotif.server.model.TaskDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class SyncApiTest {
    private val token = "test-token"

    private fun syncTest(block: suspend ApplicationTestBuilder.(HttpClient) -> Unit) {
        val url = "jdbc:h2:mem:${UUID.randomUUID()};MODE=PostgreSQL;DB_CLOSE_DELAY=-1"
        Database.dataSource(url, "sa", "").use { dataSource ->
            Migrations.apply(dataSource)
            testApplication {
                application { module(token, TaskRepository(dataSource)) }
                block(createClient { install(ContentNegotiation) { json() } })
            }
        }
    }

    private fun task(id: UUID = UUID.randomUUID(), name: String = "Daily", updatedAt: Long) = TaskDto(
        id = id,
        name = name,
        game = "Blue Archive",
        type = "reset",
        params = buildJsonObject {
            put("time", JsonPrimitive("13:00"))
            put("zone", JsonPrimitive("America/Mexico_City"))
        },
        state = "active",
        nextFireAt = updatedAt + 60_000,
        updatedAt = updatedAt,
    )

    private suspend fun HttpClient.push(vararg tasks: TaskDto): List<TaskDto> =
        post("/sync") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(SyncPayload(tasks.toList()))
        }.body<SyncPayload>().tasks

    private suspend fun HttpClient.pull(since: Long): List<TaskDto> =
        get("/sync?since=$since") { bearerAuth(token) }.body<SyncPayload>().tasks

    @Test
    fun healthNeedsNoToken() = syncTest { client ->
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }

    @Test
    fun missingOrWrongTokenIsRejected() = syncTest { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/sync?since=0").status)
        assertEquals(HttpStatusCode.Unauthorized, client.get("/sync?since=0") { bearerAuth("wrong") }.status)
    }

    @Test
    fun upsertInsertsAndReturnsRows() = syncTest { client ->
        val sent = task(updatedAt = 1_000)
        assertEquals(listOf(sent), client.push(sent))
        assertEquals(listOf(sent), client.pull(since = 0))
    }

    @Test
    fun newerUpdateWins() = syncTest { client ->
        val original = task(updatedAt = 1_000)
        client.push(original)
        val newer = original.copy(name = "Renamed", updatedAt = 2_000)
        assertEquals(listOf(newer), client.push(newer))
        assertEquals(listOf(newer), client.pull(since = 0))
    }

    @Test
    fun staleUpdateIsIgnored() = syncTest { client ->
        val current = task(updatedAt = 2_000)
        client.push(current)
        val stale = current.copy(name = "Old name", updatedAt = 1_000)
        assertEquals(listOf(current), client.push(stale))
        assertEquals(listOf(current), client.pull(since = 0))
    }

    @Test
    fun sinceReturnsOnlyLaterChanges() = syncTest { client ->
        val early = task(updatedAt = 1_000)
        val late = task(updatedAt = 3_000)
        client.push(early, late)
        assertEquals(listOf(late), client.pull(since = 2_000))
        assertEquals(emptyList(), client.pull(since = 3_000))
    }

    @Test
    fun invalidTypeIsBadRequest() = syncTest { client ->
        val response = client.post("/sync") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(SyncPayload(listOf(task(updatedAt = 1_000).copy(type = "bogus"))))
        }
        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(emptyList(), client.pull(since = 0))
    }

    @Test
    fun invalidSinceIsBadRequest() = syncTest { client ->
        assertEquals(HttpStatusCode.BadRequest, client.get("/sync?since=abc") { bearerAuth(token) }.status)
    }
}

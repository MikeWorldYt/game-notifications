package com.gamenotif.server.routes

import com.gamenotif.server.db.TaskRepository
import com.gamenotif.server.model.MAX_TASKS_PER_SYNC
import com.gamenotif.server.model.SyncPayload
import com.gamenotif.server.model.validate
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.log
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

private const val MAX_BODY_BYTES = 1_000_000L

fun Route.healthRoutes() {
    get("/health") { call.respondText("OK") }
}

fun Route.syncRoutes(repository: TaskRepository) {
    route("/sync") {
        get {
            val rawSince = call.request.queryParameters["since"]
            val since = if (rawSince == null) 0L else rawSince.toLongOrNull()
            if (since == null) {
                call.respondText("'since' must be epoch millis", status = HttpStatusCode.BadRequest)
                return@get
            }
            call.respond(SyncPayload(repository.changedSince(since)))
        }
        post {
            val declaredLength = call.request.headers[HttpHeaders.ContentLength]?.toLongOrNull()
            if (declaredLength != null && declaredLength > MAX_BODY_BYTES) {
                call.respondText("Request too large", status = HttpStatusCode.PayloadTooLarge)
                return@post
            }
            val payload = try {
                call.receive<SyncPayload>()
            } catch (e: Exception) {
                call.application.log.warn("Rejected malformed sync request", e)
                call.respondText("invalid request", status = HttpStatusCode.BadRequest)
                return@post
            }
            if (payload.tasks.size > MAX_TASKS_PER_SYNC) {
                call.respondText("Too many tasks", status = HttpStatusCode.BadRequest)
                return@post
            }
            try {
                payload.tasks.forEach { it.validate() }
            } catch (e: IllegalArgumentException) {
                call.respondText(e.message ?: "Invalid task", status = HttpStatusCode.BadRequest)
                return@post
            }
            call.respond(SyncPayload(repository.upsertAll(payload.tasks)))
        }
    }
}

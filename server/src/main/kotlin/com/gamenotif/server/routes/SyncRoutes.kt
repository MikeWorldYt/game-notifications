package com.gamenotif.server.routes

import com.gamenotif.server.db.TaskRepository
import com.gamenotif.server.model.SyncPayload
import com.gamenotif.server.model.validate
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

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
            val payload = call.receive<SyncPayload>()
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

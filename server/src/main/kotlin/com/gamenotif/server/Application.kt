// Server entry point: loads config, prepares the database and wires the HTTP module.
package com.gamenotif.server

import com.gamenotif.server.db.Database
import com.gamenotif.server.db.Migrations
import com.gamenotif.server.db.TaskRepository
import com.gamenotif.server.routes.healthRoutes
import com.gamenotif.server.routes.syncRoutes
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing
import java.security.MessageDigest
import kotlin.system.exitProcess

private const val AUTH_BEARER = "bearer"

fun main() {
    val config = try {
        Config.fromEnv(System.getenv())
    } catch (e: ConfigException) {
        System.err.println(e.message)
        exitProcess(1)
    }
    val dataSource = Database.dataSource(config.dbUrl, config.dbUser, config.dbPassword)
    Migrations.apply(dataSource)
    embeddedServer(Netty, port = config.port) {
        monitor.subscribe(ApplicationStopped) { dataSource.close() }
        module(config.accessToken, TaskRepository(dataSource))
    }.start(wait = true)
}

fun Application.module(accessToken: String, repository: TaskRepository) {
    val expected = accessToken.toByteArray()
    install(ContentNegotiation) { json() }
    install(Authentication) {
        bearer(AUTH_BEARER) {
            authenticate { credential ->
                // Constant-time compare so the token can't be guessed byte by byte from timing.
                if (MessageDigest.isEqual(credential.token.toByteArray(), expected)) UserIdPrincipal("owner") else null
            }
        }
    }
    routing {
        healthRoutes()
        authenticate(AUTH_BEARER) {
            syncRoutes(repository)
        }
    }
}

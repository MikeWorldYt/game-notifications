// Reads server settings from the environment so the same jar runs locally and in Docker.
package com.gamenotif.server

class ConfigException(message: String) : RuntimeException(message)

data class Config(
    val dbUrl: String,
    val dbUser: String,
    val dbPassword: String,
    val accessToken: String,
    val port: Int,
) {
    companion object {
        private const val DEFAULT_PORT = 8080
        private val REQUIRED = listOf("DB_URL", "DB_USER", "DB_PASSWORD", "ACCESS_TOKEN")

        fun fromEnv(env: Map<String, String>): Config {
            val missing = REQUIRED.filter { env[it].isNullOrBlank() }
            if (missing.isNotEmpty()) {
                throw ConfigException("Missing required environment variables: ${missing.joinToString()}")
            }
            val rawPort = env["PORT"]
            val port = if (rawPort.isNullOrBlank()) DEFAULT_PORT else rawPort.toIntOrNull()
                ?.takeIf { it in 1..65535 }
                ?: throw ConfigException("PORT must be a number between 1 and 65535, got '$rawPort'")
            return Config(
                dbUrl = env.getValue("DB_URL"),
                dbUser = env.getValue("DB_USER"),
                dbPassword = env.getValue("DB_PASSWORD"),
                accessToken = env.getValue("ACCESS_TOKEN"),
                port = port,
            )
        }
    }
}

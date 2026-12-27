package dev.corium.server

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String)

fun Application.module() {
    Db.connect()
    install(ContentNegotiation) { json() }
    install(CORS) {
        anyHost() // прототип локальный; ограничим перед деплоем
    }
    routing {
        get("/health") {
            call.respond(HealthResponse("ok", "corium-server"))
        }
        get("/health/db") {
            call.respondText(if (Db.ping()) "db ok" else "db fail")
        }
        get("/") {
            call.respondText("Corium server")
        }
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}
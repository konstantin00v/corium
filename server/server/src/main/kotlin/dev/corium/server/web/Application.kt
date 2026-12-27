package dev.corium.server.web

import dev.corium.server.application.MaterialService
import dev.corium.server.infrastructure.db.Db
import dev.corium.server.infrastructure.db.ExposedMaterialRepository
import dev.corium.server.web.http.materialRoutes
import io.ktor.http.HttpMethod
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String)

fun Application.module() {
    Db.connect()

    // Composition root: единственное место, где собираются все слои.
    val materialRepository = ExposedMaterialRepository().apply { initSchema() }
    val materialService = MaterialService(materialRepository)

    install(ContentNegotiation) { json() }
    install(CORS) {
        anyHost() // прототип локальный; ограничим перед деплоем
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
        allowHeader(HttpHeaders.ContentType)
    }
    install(StatusPages) {
        // Инварианты домена бросятся IllegalArgumentException — это 400, не 500.
        exception<IllegalArgumentException> { call, cause ->
            call.respondText(cause.message ?: "bad request", status = HttpStatusCode.BadRequest)
        }
    }
    routing {
        get("/health") {
            call.respond(HealthResponse("ok", "corium-server"))
        }
        get("/health/db") {
            call.respondText(if (Db.ping()) "db ok" else "db fail")
        }
        materialRoutes(materialService)
        get("/") {
            call.respondText("Corium server")
        }
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}
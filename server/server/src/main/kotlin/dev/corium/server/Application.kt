package dev.corium.server

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpMethod
import io.ktor.http.HttpHeaders
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String, val service: String)

fun Application.module() {
    Db.connect()
    MaterialsDao.initSchema()
    install(ContentNegotiation) { json() }
    install(CORS) {
        anyHost() // прототип локальный; ограничим перед деплоем
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
        allowHeader(HttpHeaders.ContentType)
    }
    routing {
        get("/health") {
            call.respond(HealthResponse("ok", "corium-server"))
        }
        get("/health/db") {
            call.respondText(if (Db.ping()) "db ok" else "db fail")
        }
        route("/api/materials") {
            get {
                call.respond(MaterialsDao.list())
            }
            post {
                val dto = call.receive<MaterialCreate>()
                call.respond(MaterialsDao.create(dto))
            }
            delete("{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null || !MaterialsDao.delete(id)) {
                    call.respondText("not found", status = io.ktor.http.HttpStatusCode.NotFound)
                }
            }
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
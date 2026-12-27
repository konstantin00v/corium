package dev.corium.server.web

import dev.corium.server.application.MaterialService
import dev.corium.server.infrastructure.db.Db
import dev.corium.server.infrastructure.db.ExposedMaterialRepository
import dev.corium.server.web.http.materialRoutes
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.serverConfig
import io.ktor.server.config.ApplicationConfig
import io.ktor.server.engine.applicationEnvironment
import io.ktor.server.engine.configure
import io.ktor.server.engine.connector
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

/** Настройки БД из application.yaml (секция corium.db.*). Отсутствующий ключ — ошибка старта, а не тихий дефолт. */
private fun ApplicationConfig.db() = Db(
    url = property("corium.db.url").getString(),
    user = property("corium.db.user").getString(),
    password = property("corium.db.password").getString(),
)

suspend fun Application.module() {
    // Composition root: единственное место, где собираются все слои.
    val db = environment.config.db()
    db.connect()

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
            call.respondText(if (db.ping()) "db ok" else "db fail")
        }
        materialRoutes(materialService)
        get("/") {
            call.respondText("Corium server")
        }
    }
}

fun main() {
    // Ktor 3 не читает application.yaml автоматически при embeddedServer — грузим конфиг явно.
    val environment = applicationEnvironment { configure("application.yaml") }
    val config = environment.config
    val bindHost = config.property("ktor.deployment.host").getString()
    val bindPort = config.property("ktor.deployment.port").getString().toInt()

    val rootConfig = serverConfig(environment) { module(Application::module) }
    embeddedServer(Netty, rootConfig) {
        connector { host = bindHost; port = bindPort }
    }.start(wait = true)
}
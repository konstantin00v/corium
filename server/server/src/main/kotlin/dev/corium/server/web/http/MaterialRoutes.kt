package dev.corium.server.web.http

import dev.corium.server.application.MaterialService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/** HTTP-транспорт над [MaterialService]: сериализация и коды ответов, никакой бизнес-логики. */
fun Route.materialRoutes(service: MaterialService) {
    route("/api/materials") {
        get {
            call.respond(service.list().map(MaterialDto::from))
        }
        post {
            val request = call.receive<MaterialCreateRequest>()
            call.respond(MaterialDto.from(service.create(request.toCommand())))
        }
        delete("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null || !service.delete(id)) {
                call.respondText("not found", status = HttpStatusCode.NotFound)
            }
        }
    }
}
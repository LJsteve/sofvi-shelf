package com.sofvishelf.routes

import com.sofvishelf.service.ItemService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.koin.ktor.ext.inject

fun Route.itemRoutes() {
    val service by inject<ItemService>()

    route("/items") {
        get {
            val query = call.request.queryParameters.toItemQuery()
            call.respond(ItemPageResponse.from(service.list(query)))
        }

        get("/{id}") {
            // 数値でないIDは、存在しないアイテムとして扱う
            val item = call.parameters["id"]?.toLongOrNull()?.let { service.find(it) }
            if (item == null) {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("NOT_FOUND", "アイテムが見つかりません"))
            } else {
                call.respond(ItemResponse.from(item))
            }
        }

        post {
            val request = call.receive<ItemRequest>()
            val item = service.create(request.toNewItem())
            call.respond(HttpStatusCode.Created, ItemResponse.from(item))
        }
    }
}

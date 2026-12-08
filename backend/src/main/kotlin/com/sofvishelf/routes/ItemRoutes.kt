package com.sofvishelf.routes

import com.sofvishelf.service.ItemService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import org.koin.ktor.ext.inject

fun Route.itemRoutes() {
    val service by inject<ItemService>()

    route("/items") {
        get {
            val query = call.request.queryParameters.toItemQuery()
            call.respond(ItemPageResponse.from(service.list(query)))
        }

        post {
            val request = call.receive<ItemRequest>()
            val item = service.create(request.toNewItem())
            call.respond(HttpStatusCode.Created, ItemResponse.from(item))
        }

        get("/{id}") {
            val item = call.itemId()?.let { service.find(it) }
            if (item == null) {
                call.respondNotFound()
            } else {
                call.respond(ItemResponse.from(item))
            }
        }

        put("/{id}") {
            val request = call.receive<ItemRequest>()
            val item = call.itemId()?.let { service.update(it, request.toNewItem()) }
            if (item == null) {
                call.respondNotFound()
            } else {
                call.respond(ItemResponse.from(item))
            }
        }

        delete("/{id}") {
            val deleted = call.itemId()?.let { service.delete(it) } ?: false
            if (deleted) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respondNotFound()
            }
        }
    }
}

/** 数値でないIDは null（＝存在しないアイテムとして扱う）。 */
private fun ApplicationCall.itemId(): Long? = parameters["id"]?.toLongOrNull()

private suspend fun ApplicationCall.respondNotFound() {
    respond(HttpStatusCode.NotFound, ErrorResponse("NOT_FOUND", "アイテムが見つかりません"))
}

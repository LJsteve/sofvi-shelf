package com.sofvishelf.routes

import com.sofvishelf.service.ItemService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import org.koin.ktor.ext.inject

fun Route.itemRoutes() {
    val service by inject<ItemService>()

    route("/items") {
        post {
            val request = call.receive<ItemRequest>()
            val item = service.create(request.toNewItem())
            call.respond(HttpStatusCode.Created, ItemResponse.from(item))
        }
    }
}

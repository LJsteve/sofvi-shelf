package com.sofvishelf

import com.sofvishelf.routes.installErrorHandling
import com.sofvishelf.routes.itemRoutes
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    installErrorHandling()

    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok"))
        }
        itemRoutes()
    }
}

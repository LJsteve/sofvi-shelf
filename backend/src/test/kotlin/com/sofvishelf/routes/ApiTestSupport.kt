package com.sofvishelf.routes

import com.sofvishelf.databaseModule
import com.sofvishelf.module
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import org.testcontainers.postgresql.PostgreSQLContainer

/** Testcontainers の PostgreSQL に接続するアプリを組み立てる。 */
fun ApplicationTestBuilder.setUpApp(postgres: PostgreSQLContainer) {
    environment {
        config =
            MapApplicationConfig(
                "db.url" to postgres.jdbcUrl,
                "db.user" to postgres.username,
                "db.password" to postgres.password,
            )
    }
    application {
        module()
        databaseModule()
    }
}

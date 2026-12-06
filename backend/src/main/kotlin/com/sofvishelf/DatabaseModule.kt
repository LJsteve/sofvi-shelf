package com.sofvishelf

import com.sofvishelf.db.DatabaseFactory
import com.sofvishelf.db.DbConfig
import com.sofvishelf.repository.ExposedItemRepository
import com.sofvishelf.repository.ItemRepository
import com.sofvishelf.service.ItemService
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import org.jetbrains.exposed.v1.jdbc.Database
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

/** DB接続・マイグレーション・DI（Koin）の初期化。application.yaml の modules に登録して使う。 */
fun Application.databaseModule() {
    val config = environment.config
    val dbConfig =
        DbConfig(
            url = config.property("db.url").getString(),
            user = config.property("db.user").getString(),
            password = config.property("db.password").getString(),
        )

    val dataSource = DatabaseFactory.createDataSource(dbConfig)
    DatabaseFactory.migrate(dataSource)
    val database = DatabaseFactory.connect(dataSource)
    log.info("Database ready")

    install(Koin) {
        slf4jLogger()
        modules(
            module {
                single<Database> { database }
                single<ItemRepository> { ExposedItemRepository(get()) }
                single { ItemService(get()) }
            },
        )
    }
}

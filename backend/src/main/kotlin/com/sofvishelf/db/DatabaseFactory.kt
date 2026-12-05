package com.sofvishelf.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database
import javax.sql.DataSource

data class DbConfig(
    val url: String,
    val user: String,
    val password: String,
)

object DatabaseFactory {
    fun createDataSource(config: DbConfig): HikariDataSource =
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = config.url
                username = config.user
                password = config.password
                maximumPoolSize = POOL_SIZE
            },
        )

    /** src/main/resources/db/migration のSQLを未適用分だけ実行する。 */
    fun migrate(dataSource: DataSource) {
        Flyway
            .configure()
            .dataSource(dataSource)
            .load()
            .migrate()
    }

    fun connect(dataSource: DataSource): Database = Database.connect(dataSource)

    private const val POOL_SIZE = 10
}

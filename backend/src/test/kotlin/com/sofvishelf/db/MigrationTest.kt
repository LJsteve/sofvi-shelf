package com.sofvishelf.db

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.Instant
import java.time.LocalDate

class MigrationTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")
        val dataSource =
            lazy {
                DatabaseFactory.createDataSource(
                    DbConfig(postgres.jdbcUrl, postgres.username, postgres.password),
                )
            }

        beforeSpec {
            postgres.start()
            DatabaseFactory.migrate(dataSource.value)
            DatabaseFactory.connect(dataSource.value)
        }
        afterSpec {
            if (dataSource.isInitialized()) dataSource.value.close()
            postgres.stop()
        }

        fun insertItem(
            itemName: String,
            itemStatus: String,
            price: Int? = null,
        ) = transaction {
            ItemsTable.insert {
                it[name] = itemName
                it[status] = itemStatus
                it[purchasePrice] = price
                it[purchaseDate] = LocalDate.of(2026, 1, 15)
                it[createdAt] = Instant.now()
                it[updatedAt] = Instant.now()
            }
        }

        test("マイグレーション後にitemsへ保存して読み戻せる") {
            insertItem("サンプル怪獣", "OWNED", price = 8800)

            val row =
                transaction {
                    ItemsTable.selectAll().where { ItemsTable.name eq "サンプル怪獣" }.single()
                }

            row[ItemsTable.status] shouldBe "OWNED"
            row[ItemsTable.purchasePrice] shouldBe 8800
            row[ItemsTable.purchaseDate] shouldBe LocalDate.of(2026, 1, 15)
        }

        test("不正な状態はDBの制約で拒否される") {
            shouldThrow<Exception> { insertItem("不正", "SOLD") }
        }

        test("負の購入価格はDBの制約で拒否される") {
            shouldThrow<Exception> { insertItem("不正", "OWNED", price = -1) }
        }
    })

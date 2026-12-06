package com.sofvishelf.routes

import com.sofvishelf.databaseModule
import com.sofvishelf.db.ItemsTable
import com.sofvishelf.module
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.testcontainers.postgresql.PostgreSQLContainer

private fun JsonObject.text(key: String): String = getValue(key).jsonPrimitive.content

class ItemCreateApiTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        fun ApplicationTestBuilder.setUpApp() {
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

        test("POST /items は 201 で登録したアイテムを返し、DBに保存する") {
            testApplication {
                setUpApp()

                val response =
                    client.post("/items") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            """
                            {
                              "name": "サンプル怪獣",
                              "maker": "サンプル工房",
                              "series": "第1弾",
                              "color": "蓄光グリーン",
                              "purchasePrice": 8800,
                              "purchaseDate": "2026-01-15",
                              "status": "OWNED",
                              "memo": "箱に少し傷あり"
                            }
                            """.trimIndent(),
                        )
                    }

                response.status shouldBe HttpStatusCode.Created
                val body = Json.parseToJsonElement(response.bodyAsText()).jsonObject
                val id = body.text("id").toLong()
                (id > 0) shouldBe true
                body.text("name") shouldBe "サンプル怪獣"
                body.text("maker") shouldBe "サンプル工房"
                body.text("series") shouldBe "第1弾"
                body.text("color") shouldBe "蓄光グリーン"
                body.text("purchasePrice") shouldBe "8800"
                body.text("purchaseDate") shouldBe "2026-01-15"
                body.text("status") shouldBe "OWNED"
                body.text("memo") shouldBe "箱に少し傷あり"
                body.text("createdAt") shouldMatch Regex("""\d{4}-\d{2}-\d{2}T.+Z""")
                body.text("updatedAt") shouldMatch Regex("""\d{4}-\d{2}-\d{2}T.+Z""")

                val saved =
                    transaction {
                        ItemsTable
                            .selectAll()
                            .where { ItemsTable.id eq id }
                            .single()
                    }
                saved[ItemsTable.name] shouldBe "サンプル怪獣"
                saved[ItemsTable.status] shouldBe "OWNED"
            }
        }

        test("必須項目だけでも登録でき、任意項目は null で返る") {
            testApplication {
                setUpApp()

                val response =
                    client.post("/items") {
                        contentType(ContentType.Application.Json)
                        setBody("""{"name": "名前だけ", "status": "WANTED"}""")
                    }

                response.status shouldBe HttpStatusCode.Created
                val body = Json.parseToJsonElement(response.bodyAsText()).jsonObject
                body.text("status") shouldBe "WANTED"
                listOf("maker", "series", "color", "purchasePrice", "purchaseDate", "memo").forEach {
                    body.getValue(it) shouldBe JsonNull
                }
            }
        }
    })

package com.sofvishelf.routes

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.testcontainers.postgresql.PostgreSQLContainer

private suspend fun ApplicationTestBuilder.createItem(
    name: String,
    status: String,
    maker: String,
): JsonObject {
    val response =
        client.post("/items") {
            contentType(ContentType.Application.Json)
            setBody("""{"name": "$name", "status": "$status", "maker": "$maker"}""")
        }
    return Json.parseToJsonElement(response.bodyAsText()).jsonObject
}

private suspend fun ApplicationTestBuilder.getJson(path: String): JsonObject =
    Json.parseToJsonElement(client.get(path).bodyAsText()).jsonObject

private fun JsonObject.value(key: String): String = getValue(key).jsonPrimitive.content

private fun JsonObject.names(): List<String> = getValue("items").jsonArray.map { it.jsonObject.value("name") }

class ItemReadApiTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        test("GET /items/{id} は登録したアイテムを返す") {
            testApplication {
                setUpApp(postgres)
                val id = createItem("単体取得", "OWNED", "工房A").value("id")

                getJson("/items/$id").value("name") shouldBe "単体取得"
            }
        }

        test("存在しないIDと数値でないIDは 404 と NOT_FOUND を返す") {
            testApplication {
                setUpApp(postgres)

                listOf("/items/999999", "/items/abc").forEach { path ->
                    val response = client.get(path)

                    response.status shouldBe HttpStatusCode.NotFound
                    Json.parseToJsonElement(response.bodyAsText()).jsonObject.value("code") shouldBe "NOT_FOUND"
                }
            }
        }

        test("GET /items は状態と作家で絞り込み、新しい順にページングする") {
            testApplication {
                setUpApp(postgres)
                createItem("1番目", "WANTED", "工房B")
                createItem("2番目", "WANTED", "工房B")
                createItem("3番目", "WANTED", "工房B")
                createItem("状態違い", "RESERVED", "工房B")
                createItem("作家違い", "WANTED", "工房C")

                val first = getJson("/items?status=WANTED&maker=工房B&size=2")
                first.names() shouldBe listOf("3番目", "2番目")
                first.value("page") shouldBe "1"
                first.value("size") shouldBe "2"
                first.value("totalItems") shouldBe "3"
                first.value("totalPages") shouldBe "2"

                getJson("/items?status=WANTED&maker=工房B&size=2&page=2").names() shouldBe listOf("1番目")
            }
        }

        test("該当がなければ空の一覧を返す") {
            testApplication {
                setUpApp(postgres)

                val page = getJson("/items?maker=存在しない作家")

                page.names() shouldBe emptyList()
                page.value("size") shouldBe "20"
                page.value("totalPages") shouldBe "0"
            }
        }

        test("仕様の範囲外のクエリパラメータは 400 を返す") {
            testApplication {
                setUpApp(postgres)

                listOf("status=SOLD", "page=0", "size=101", "size=abc").forEach { query ->
                    client.get("/items?$query").status shouldBe HttpStatusCode.BadRequest
                }
            }
        }
    })

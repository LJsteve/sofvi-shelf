package com.sofvishelf.routes

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.testcontainers.postgresql.PostgreSQLContainer

private suspend fun HttpResponse.json(): JsonObject = Json.parseToJsonElement(bodyAsText()).jsonObject

private fun JsonObject.field(key: String): String = getValue(key).jsonPrimitive.content

private suspend fun ApplicationTestBuilder.createSample(): JsonObject =
    client
        .post("/items") {
            contentType(ContentType.Application.Json)
            setBody("""{"name": "更新前", "maker": "工房A", "memo": "メモ", "status": "WANTED"}""")
        }.json()

private suspend fun ApplicationTestBuilder.putItem(id: String): HttpResponse =
    client.put("/items/$id") {
        contentType(ContentType.Application.Json)
        setBody("""{"name": "更新後", "status": "OWNED", "purchasePrice": 5000}""")
    }

class ItemUpdateDeleteApiTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        test("PUT は全項目を置き換え、updatedAt だけを更新する") {
            testApplication {
                setUpApp(postgres)
                val created = createSample()
                val id = created.field("id")

                val response = putItem(id)

                response.status shouldBe HttpStatusCode.OK
                val updated = response.json()
                updated.field("name") shouldBe "更新後"
                updated.field("status") shouldBe "OWNED"
                updated.field("purchasePrice") shouldBe "5000"
                // 送らなかった任意項目は null に置き換わる
                updated.getValue("maker") shouldBe JsonNull
                updated.getValue("memo") shouldBe JsonNull
                updated.field("createdAt") shouldBe created.field("createdAt")
                updated.field("updatedAt") shouldNotBe created.field("updatedAt")

                client.get("/items/$id").json() shouldBe updated
            }
        }

        test("DELETE は 204 を返し、その後の取得と削除は 404 になる") {
            testApplication {
                setUpApp(postgres)
                val id = createSample().field("id")

                client.delete("/items/$id").status shouldBe HttpStatusCode.NoContent

                client.get("/items/$id").status shouldBe HttpStatusCode.NotFound
                client.delete("/items/$id").status shouldBe HttpStatusCode.NotFound
            }
        }

        test("存在しないIDと数値でないIDの更新・削除は 404 と NOT_FOUND を返す") {
            testApplication {
                setUpApp(postgres)

                listOf("999999", "abc").forEach { id ->
                    listOf(putItem(id), client.delete("/items/$id")).forEach { response ->
                        response.status shouldBe HttpStatusCode.NotFound
                        response.json().field("code") shouldBe "NOT_FOUND"
                    }
                }
            }
        }
    })

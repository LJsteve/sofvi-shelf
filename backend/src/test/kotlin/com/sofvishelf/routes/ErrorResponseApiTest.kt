package com.sofvishelf.routes

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import org.testcontainers.postgresql.PostgreSQLContainer

private suspend fun ApplicationTestBuilder.postJson(body: String): HttpResponse =
    client.post("/items") {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

class ErrorResponseApiTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        test("POST と PUT の入力エラーは 400 と項目ごとの詳細を返す") {
            testApplication {
                setUpApp(postgres)
                val body = """{"name": "", "status": "OWNED", "purchasePrice": -1}"""
                val put =
                    client.put("/items/1") {
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }

                listOf(postJson(body), put).forEach {
                    it.status shouldBe HttpStatusCode.BadRequest
                    it.bodyAsText() shouldBe
                        """{"code":"VALIDATION_ERROR","message":"入力内容に誤りがあります","details":[""" +
                        """{"field":"name","message":"1文字以上100文字以内で入力してください"},""" +
                        """{"field":"purchasePrice","message":"0以上で入力してください"}]}"""
                }
            }
        }

        test("読み取れないリクエストは 400 を返し、details は省略する") {
            testApplication {
                setUpApp(postgres)

                listOf(
                    """{"name": """,
                    """{"status": "OWNED"}""",
                    """{"name": "x", "status": "SOLD"}""",
                    """{"name": "x", "status": "OWNED", "purchaseDate": "2026-13-01"}""",
                ).forEach {
                    val response = postJson(it)

                    response.status shouldBe HttpStatusCode.BadRequest
                    response.bodyAsText() shouldBe
                        """{"code":"VALIDATION_ERROR","message":"リクエストの形式が正しくありません"}"""
                }
            }
        }

        test("範囲外のクエリパラメータは、どの項目かを返す") {
            testApplication {
                setUpApp(postgres)

                val response = client.get("/items?size=101")

                response.status shouldBe HttpStatusCode.BadRequest
                response.bodyAsText().contains(""""field":"size"""") shouldBe true
            }
        }

        test("JSON 以外の Content-Type は 415 を返す") {
            testApplication {
                setUpApp(postgres)

                val response =
                    client.post("/items") {
                        contentType(ContentType.Text.Plain)
                        setBody("name=x")
                    }

                response.status shouldBe HttpStatusCode.UnsupportedMediaType
            }
        }

        test("想定外の例外は 500 を返し、例外の内容は返さない") {
            testApplication {
                application {
                    install(ContentNegotiation) { json() }
                    installErrorHandling()
                    routing { get("/boom") { error("secret detail") } }
                }

                val response = client.get("/boom")

                response.status shouldBe HttpStatusCode.InternalServerError
                response.bodyAsText() shouldBe """{"code":"INTERNAL_ERROR","message":"サーバーでエラーが発生しました"}"""
            }
        }
    })

package com.sofvishelf.routes

import com.atlassian.oai.validator.OpenApiInteractionValidator
import com.atlassian.oai.validator.model.Request
import com.atlassian.oai.validator.model.SimpleResponse
import com.atlassian.oai.validator.report.LevelResolver
import com.atlassian.oai.validator.report.ValidationReport
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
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
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.testcontainers.postgresql.PostgreSQLContainer
import java.io.File

/**
 * API仕様の正（openapi/openapi.yaml）。Gradle のテストは backend/ を作業ディレクトリにして動く。
 *
 * additionalProperties の検査だけは無視する。Item は allOf で定義していて、このライブラリは allOf の各部分を
 * 「閉じたスキーマ」として扱い、正しい応答にも「追加プロパティ」と報告してしまうため（OpenAPI 3.0 では許される）。
 * 型・必須項目・enum・ステータスなど、ほかの検査はそのまま有効。
 */
private val validator: OpenApiInteractionValidator =
    OpenApiInteractionValidator
        .createFor(File("../openapi/openapi.yaml").canonicalPath)
        .withLevelResolver(
            LevelResolver
                .create()
                .withLevel("validation.schema.additionalProperties", ValidationReport.Level.IGNORE)
                .build(),
        ).build()

/** 応答（ステータス・ヘッダー・本文）が openapi.yaml の定義どおりであることを確認する。 */
private suspend fun HttpResponse.shouldConformToSpec(
    method: Request.Method,
    path: String,
    expected: HttpStatusCode,
) {
    status shouldBe expected
    val builder = SimpleResponse.Builder.status(status.value).withBody(bodyAsText())
    // 本文のない応答（204）には Content-Type がない
    contentType()?.let { builder.withContentType(it.withoutParameters().toString()) }
    val response = builder.build()

    val report = validator.validateResponse(path, method, response)

    val problems = report.messages.joinToString("\n") { "${it.key}: ${it.message}" }
    (problems to report.hasErrors()) shouldBe ("" to false)
}

private const val FULL_ITEM = """
    {
      "name": "サンプル怪獣", "maker": "サンプル工房", "series": "第1弾", "color": "蓄光グリーン",
      "purchasePrice": 8800, "purchaseDate": "2026-01-15", "status": "OWNED", "memo": "箱に少し傷あり"
    }
"""

private suspend fun ApplicationTestBuilder.postItem(body: String): HttpResponse =
    client.post("/items") {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

private suspend fun ApplicationTestBuilder.putItem(
    id: String,
    body: String,
): HttpResponse =
    client.put("/items/$id") {
        contentType(ContentType.Application.Json)
        setBody(body)
    }

class OpenApiConformanceTest :
    FunSpec({
        val postgres = PostgreSQLContainer("postgres:18")

        beforeSpec { postgres.start() }
        afterSpec { postgres.stop() }

        test("正常系の応答が仕様どおり（登録・一覧・取得・更新・削除）") {
            testApplication {
                setUpApp(postgres)

                val created = postItem(FULL_ITEM)
                created.shouldConformToSpec(Request.Method.POST, "/items", HttpStatusCode.Created)
                val id =
                    Json
                        .parseToJsonElement(created.bodyAsText())
                        .jsonObject
                        .getValue("id")
                        .jsonPrimitive.content

                postItem("""{"name": "必須のみ", "status": "WANTED"}""")
                    .shouldConformToSpec(Request.Method.POST, "/items", HttpStatusCode.Created)
                client
                    .get("/items?status=OWNED&maker=サンプル工房&page=1&size=10")
                    .shouldConformToSpec(Request.Method.GET, "/items", HttpStatusCode.OK)
                client
                    .get("/items?maker=存在しない作家")
                    .shouldConformToSpec(Request.Method.GET, "/items", HttpStatusCode.OK)
                client
                    .get("/items/$id")
                    .shouldConformToSpec(Request.Method.GET, "/items/$id", HttpStatusCode.OK)
                putItem(id, FULL_ITEM)
                    .shouldConformToSpec(Request.Method.PUT, "/items/$id", HttpStatusCode.OK)
                client
                    .delete("/items/$id")
                    .shouldConformToSpec(Request.Method.DELETE, "/items/$id", HttpStatusCode.NoContent)
            }
        }

        test("エラー応答が仕様どおり（400・404・415）") {
            testApplication {
                setUpApp(postgres)
                val invalid = """{"name": "", "status": "OWNED"}"""

                postItem(invalid)
                    .shouldConformToSpec(Request.Method.POST, "/items", HttpStatusCode.BadRequest)
                postItem("""{"name": """)
                    .shouldConformToSpec(Request.Method.POST, "/items", HttpStatusCode.BadRequest)
                putItem("1", invalid)
                    .shouldConformToSpec(Request.Method.PUT, "/items/1", HttpStatusCode.BadRequest)
                client
                    .get("/items?size=101")
                    .shouldConformToSpec(Request.Method.GET, "/items", HttpStatusCode.BadRequest)

                client
                    .get("/items/999999")
                    .shouldConformToSpec(Request.Method.GET, "/items/999999", HttpStatusCode.NotFound)
                putItem("999999", FULL_ITEM)
                    .shouldConformToSpec(Request.Method.PUT, "/items/999999", HttpStatusCode.NotFound)
                client
                    .delete("/items/999999")
                    .shouldConformToSpec(Request.Method.DELETE, "/items/999999", HttpStatusCode.NotFound)

                client
                    .post("/items") {
                        contentType(ContentType.Text.Plain)
                        setBody("name=x")
                    }.shouldConformToSpec(Request.Method.POST, "/items", HttpStatusCode.UnsupportedMediaType)
            }
        }
    })

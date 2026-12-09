package com.sofvishelf.routes

import com.sofvishelf.model.ValidationException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

private const val VALIDATION_ERROR = "VALIDATION_ERROR"

/** 例外を共通エラーレスポンスに変換する。 */
fun Application.installErrorHandling() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            val details = cause.errors.map { ErrorDetail(it.field, it.message) }
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(VALIDATION_ERROR, "入力内容に誤りがあります", details),
            )
        }
        // JSONの形式誤り、必須項目の欠落、型違いなど
        exception<BadRequestException> { call, _ ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(VALIDATION_ERROR, "リクエストの形式が正しくありません"),
            )
        }
        // Content-Type が JSON でない
        exception<ContentTransformationException> { call, _ ->
            call.respond(
                HttpStatusCode.UnsupportedMediaType,
                ErrorResponse(VALIDATION_ERROR, "Content-Type は application/json を指定してください"),
            )
        }
        // 想定外の例外は内容をログにだけ残し、クライアントには詳細を返さない
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_ERROR", "サーバーでエラーが発生しました"),
            )
        }
    }
}

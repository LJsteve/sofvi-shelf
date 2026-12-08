package com.sofvishelf.routes

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/** 共通エラーレスポンス（openapi の ErrorResponse）。 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ErrorResponse(
    val code: String,
    val message: String,
    // 仕様では null を許さないので、ないときは項目ごと省略する
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val details: List<ErrorDetail>? = null,
)

@Serializable
data class ErrorDetail(
    val field: String,
    val message: String,
)

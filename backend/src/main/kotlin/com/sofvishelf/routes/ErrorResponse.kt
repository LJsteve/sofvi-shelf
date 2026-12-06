package com.sofvishelf.routes

import kotlinx.serialization.Serializable

/** 共通エラーレスポンス（openapi の ErrorResponse）。 */
@Serializable
data class ErrorResponse(
    val code: String,
    val message: String,
)

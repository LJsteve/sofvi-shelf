package com.sofvishelf.model

data class FieldError(
    val field: String,
    val message: String,
)

/** 入力内容が仕様の制約を満たさない場合の例外。API では 400 になる。 */
class ValidationException(
    val errors: List<FieldError>,
) : RuntimeException("Validation failed: ${errors.joinToString { it.field }}")

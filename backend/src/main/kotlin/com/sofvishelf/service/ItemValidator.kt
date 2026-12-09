package com.sofvishelf.service

import com.sofvishelf.model.FieldError
import com.sofvishelf.model.NewItem
import com.sofvishelf.model.ValidationException

/** openapi.yaml の ItemInput の制約を確認する。誤りはまとめて返す。 */
object ItemValidator {
    private const val NAME_MAX = 100
    private const val MAKER_MAX = 100
    private const val SERIES_MAX = 100
    private const val COLOR_MAX = 50
    private const val MEMO_MAX = 1000

    // openapi の format: date は西暦4桁
    private val YEARS = 1..9999

    fun validate(item: NewItem) {
        val errors =
            listOfNotNull(
                checkName(item.name),
                checkLength("maker", item.maker, MAKER_MAX),
                checkLength("series", item.series, SERIES_MAX),
                checkLength("color", item.color, COLOR_MAX),
                checkLength("memo", item.memo, MEMO_MAX),
                item.purchasePrice
                    ?.takeIf { it < 0 }
                    ?.let { FieldError("purchasePrice", "0以上で入力してください") },
                item.purchaseDate
                    ?.takeIf { it.year !in YEARS }
                    ?.let { FieldError("purchaseDate", "正しい日付を入力してください") },
            )
        if (errors.isNotEmpty()) throw ValidationException(errors)
    }

    private fun checkName(name: String): FieldError? =
        if (name.isBlank() || name.characterCount() > NAME_MAX) {
            FieldError("name", "1文字以上${NAME_MAX}文字以内で入力してください")
        } else {
            null
        }

    private fun checkLength(
        field: String,
        value: String?,
        max: Int,
    ): FieldError? =
        value
            ?.takeIf { it.characterCount() > max }
            ?.let { FieldError(field, "${max}文字以内で入力してください") }

    // 絵文字などを1文字と数える（PostgreSQL の VARCHAR と同じ数え方）
    private fun String.characterCount(): Int = codePointCount(0, length)
}

package com.sofvishelf.routes

import com.sofvishelf.model.FieldError
import com.sofvishelf.model.ItemQuery
import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.ValidationException
import io.ktor.http.Parameters

private const val MAKER_MAX = 100

/** クエリパラメータを検索条件にする。仕様の範囲外は ValidationException（400）。 */
fun Parameters.toItemQuery(): ItemQuery =
    ItemQuery(
        status = this["status"]?.let { value -> parseStatus(value) },
        maker =
            this["maker"]?.also {
                if (it.codePointCount(0, it.length) > MAKER_MAX) invalid("maker", "${MAKER_MAX}文字以内で指定してください")
            },
        page = intInRange("page", 1..Int.MAX_VALUE) ?: ItemQuery.DEFAULT_PAGE,
        size = intInRange("size", 1..ItemQuery.MAX_SIZE) ?: ItemQuery.DEFAULT_SIZE,
    )

private fun parseStatus(value: String): ItemStatus =
    ItemStatus.entries.find { it.name == value }
        ?: invalid("status", "${ItemStatus.entries.joinToString("・")} のいずれかを指定してください")

private fun Parameters.intInRange(
    name: String,
    range: IntRange,
): Int? {
    val value = this[name] ?: return null
    val upper = if (range.last == Int.MAX_VALUE) "" else "${range.last}以下"
    return value.toIntOrNull()?.takeIf { it in range }
        ?: invalid(name, "${range.first}以上${upper}の整数を指定してください")
}

private fun invalid(
    field: String,
    message: String,
): Nothing = throw ValidationException(listOf(FieldError(field, message)))

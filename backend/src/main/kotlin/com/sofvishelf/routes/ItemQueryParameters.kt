package com.sofvishelf.routes

import com.sofvishelf.model.ItemQuery
import com.sofvishelf.model.ItemStatus
import io.ktor.http.Parameters
import io.ktor.server.plugins.BadRequestException

/** クエリパラメータを検索条件にする。仕様の範囲外は 400（BadRequestException）。 */
fun Parameters.toItemQuery(): ItemQuery =
    ItemQuery(
        status = this["status"]?.let { value -> parseStatus(value) },
        maker = this["maker"],
        page = intInRange("page", 1..Int.MAX_VALUE) ?: ItemQuery.DEFAULT_PAGE,
        size = intInRange("size", 1..ItemQuery.MAX_SIZE) ?: ItemQuery.DEFAULT_SIZE,
    )

private fun parseStatus(value: String): ItemStatus =
    ItemStatus.entries.find { it.name == value } ?: throw BadRequestException("Invalid status")

private fun Parameters.intInRange(
    name: String,
    range: IntRange,
): Int? {
    val value = this[name] ?: return null
    return value.toIntOrNull()?.takeIf { it in range } ?: throw BadRequestException("Invalid $name")
}

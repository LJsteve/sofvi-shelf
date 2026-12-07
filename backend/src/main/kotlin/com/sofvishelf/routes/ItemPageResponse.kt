package com.sofvishelf.routes

import com.sofvishelf.model.ItemPage
import kotlinx.serialization.Serializable

/** 一覧のレスポンス（openapi の ItemPage）。 */
@Serializable
data class ItemPageResponse(
    val items: List<ItemResponse>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
    val totalPages: Int,
) {
    companion object {
        fun from(page: ItemPage) =
            ItemPageResponse(
                items = page.items.map { ItemResponse.from(it) },
                page = page.page,
                size = page.size,
                totalItems = page.totalItems,
                totalPages = page.totalPages,
            )
    }
}

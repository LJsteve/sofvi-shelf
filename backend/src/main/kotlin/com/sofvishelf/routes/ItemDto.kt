package com.sofvishelf.routes

import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.NewItem
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate

/** 登録・更新のリクエスト（openapi の ItemInput）。 */
@Serializable
data class ItemRequest(
    val name: String,
    val maker: String? = null,
    val series: String? = null,
    val color: String? = null,
    val purchasePrice: Int? = null,
    @Serializable(with = LocalDateSerializer::class)
    val purchaseDate: LocalDate? = null,
    val status: ItemStatus,
    val memo: String? = null,
) {
    fun toNewItem() =
        NewItem(
            name = name,
            maker = maker,
            series = series,
            color = color,
            purchasePrice = purchasePrice,
            purchaseDate = purchaseDate,
            status = status,
            memo = memo,
        )
}

/** アイテムのレスポンス（openapi の Item）。 */
@Serializable
data class ItemResponse(
    val id: Long,
    val name: String,
    val maker: String?,
    val series: String?,
    val color: String?,
    val purchasePrice: Int?,
    @Serializable(with = LocalDateSerializer::class)
    val purchaseDate: LocalDate?,
    val status: ItemStatus,
    val memo: String?,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
) {
    companion object {
        fun from(item: Item) =
            ItemResponse(
                id = item.id,
                name = item.name,
                maker = item.maker,
                series = item.series,
                color = item.color,
                purchasePrice = item.purchasePrice,
                purchaseDate = item.purchaseDate,
                status = item.status,
                memo = item.memo,
                createdAt = item.createdAt,
                updatedAt = item.updatedAt,
            )
    }
}

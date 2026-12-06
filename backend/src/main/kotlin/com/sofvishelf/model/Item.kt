package com.sofvishelf.model

import java.time.Instant
import java.time.LocalDate

/** 登録するアイテム（まだIDがない）。 */
data class NewItem(
    val name: String,
    val maker: String?,
    val series: String?,
    val color: String?,
    val purchasePrice: Int?,
    val purchaseDate: LocalDate?,
    val status: ItemStatus,
    val memo: String?,
)

/** 保存済みのアイテム。サービス層・リポジトリ層で使うドメインモデル。 */
data class Item(
    val id: Long,
    val name: String,
    val maker: String?,
    val series: String?,
    val color: String?,
    val purchasePrice: Int?,
    val purchaseDate: LocalDate?,
    val status: ItemStatus,
    val memo: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

package com.sofvishelf.model

/** 一覧の絞り込み条件とページ指定。page は 1 始まり。 */
data class ItemQuery(
    val status: ItemStatus? = null,
    val maker: String? = null,
    val page: Int = DEFAULT_PAGE,
    val size: Int = DEFAULT_SIZE,
) {
    val offset: Long get() = (page - 1L) * size

    companion object {
        const val DEFAULT_PAGE = 1
        const val DEFAULT_SIZE = 20
        const val MAX_SIZE = 100
    }
}

data class ItemPage(
    val items: List<Item>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
) {
    val totalPages: Int get() = ((totalItems + size - 1) / size).toInt()
}

package com.sofvishelf.repository

import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemPage
import com.sofvishelf.model.ItemQuery
import com.sofvishelf.model.NewItem

interface ItemRepository {
    suspend fun create(newItem: NewItem): Item

    suspend fun findById(id: Long): Item?

    /** 条件に合うアイテムを、登録の新しい順で返す。 */
    suspend fun findPage(query: ItemQuery): ItemPage
}

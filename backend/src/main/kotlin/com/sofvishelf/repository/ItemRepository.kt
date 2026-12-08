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

    /** 全項目を置き換える。存在しない場合は null。 */
    suspend fun update(
        id: Long,
        newItem: NewItem,
    ): Item?

    /** 削除できた場合は true、存在しない場合は false。 */
    suspend fun delete(id: Long): Boolean
}

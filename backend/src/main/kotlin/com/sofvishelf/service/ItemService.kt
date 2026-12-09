package com.sofvishelf.service

import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemPage
import com.sofvishelf.model.ItemQuery
import com.sofvishelf.model.NewItem
import com.sofvishelf.repository.ItemRepository

class ItemService(
    private val repository: ItemRepository,
) {
    suspend fun create(newItem: NewItem): Item {
        ItemValidator.validate(newItem)
        return repository.create(newItem)
    }

    /** 存在しない場合は null。 */
    suspend fun find(id: Long): Item? = repository.findById(id)

    suspend fun list(query: ItemQuery): ItemPage = repository.findPage(query)

    /** 存在しない場合は null。 */
    suspend fun update(
        id: Long,
        newItem: NewItem,
    ): Item? {
        ItemValidator.validate(newItem)
        return repository.update(id, newItem)
    }

    /** 存在しない場合は false。 */
    suspend fun delete(id: Long): Boolean = repository.delete(id)
}

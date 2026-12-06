package com.sofvishelf.service

import com.sofvishelf.model.Item
import com.sofvishelf.model.NewItem
import com.sofvishelf.repository.ItemRepository

class ItemService(
    private val repository: ItemRepository,
) {
    suspend fun create(newItem: NewItem): Item = repository.create(newItem)
}

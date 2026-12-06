package com.sofvishelf.repository

import com.sofvishelf.model.Item
import com.sofvishelf.model.NewItem

interface ItemRepository {
    suspend fun create(newItem: NewItem): Item
}

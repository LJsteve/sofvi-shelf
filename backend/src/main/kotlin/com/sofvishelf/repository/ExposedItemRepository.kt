package com.sofvishelf.repository

import com.sofvishelf.db.ItemsTable
import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.NewItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ExposedItemRepository(
    private val database: Database,
) : ItemRepository {
    // Exposed(JDBC)はブロッキングなので、IO用のディスパッチャーで実行する
    override suspend fun create(newItem: NewItem): Item =
        withContext(Dispatchers.IO) {
            transaction(database) {
                val inserted =
                    ItemsTable.insert {
                        it[name] = newItem.name
                        it[maker] = newItem.maker
                        it[series] = newItem.series
                        it[color] = newItem.color
                        it[purchasePrice] = newItem.purchasePrice
                        it[purchaseDate] = newItem.purchaseDate
                        it[status] = newItem.status.name
                        it[memo] = newItem.memo
                    }
                inserted.resultedValues!!.single().toItem()
            }
        }

    private fun ResultRow.toItem() =
        Item(
            id = this[ItemsTable.id].value,
            name = this[ItemsTable.name],
            maker = this[ItemsTable.maker],
            series = this[ItemsTable.series],
            color = this[ItemsTable.color],
            purchasePrice = this[ItemsTable.purchasePrice],
            purchaseDate = this[ItemsTable.purchaseDate],
            status = ItemStatus.valueOf(this[ItemsTable.status]),
            memo = this[ItemsTable.memo],
            createdAt = this[ItemsTable.createdAt],
            updatedAt = this[ItemsTable.updatedAt],
        )
}

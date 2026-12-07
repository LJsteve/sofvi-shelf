package com.sofvishelf.repository

import com.sofvishelf.db.ItemsTable
import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemPage
import com.sofvishelf.model.ItemQuery
import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.NewItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ExposedItemRepository(
    private val database: Database,
) : ItemRepository {
    override suspend fun create(newItem: NewItem): Item =
        dbQuery {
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

    override suspend fun findById(id: Long): Item? =
        dbQuery {
            ItemsTable
                .selectAll()
                .where { ItemsTable.id eq id }
                .singleOrNull()
                ?.toItem()
        }

    override suspend fun findPage(query: ItemQuery): ItemPage =
        dbQuery {
            val select = ItemsTable.selectAll()
            query.status?.let { status -> select.andWhere { ItemsTable.status eq status.name } }
            query.maker?.let { maker -> select.andWhere { ItemsTable.maker eq maker } }

            val total = select.count()
            val items =
                select
                    // 登録日時が同じ場合でも順序が安定するように、idでも並べる
                    .orderBy(ItemsTable.createdAt to SortOrder.DESC, ItemsTable.id to SortOrder.DESC)
                    .limit(query.size)
                    .offset(query.offset)
                    .map { it.toItem() }

            ItemPage(items = items, page = query.page, size = query.size, totalItems = total)
        }

    // Exposed(JDBC)はブロッキングなので、IO用のディスパッチャーで実行する
    private suspend fun <T> dbQuery(block: () -> T): T =
        withContext(Dispatchers.IO) {
            transaction(database) { block() }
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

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
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

class ExposedItemRepository(
    private val database: Database,
) : ItemRepository {
    override suspend fun create(newItem: NewItem): Item =
        dbQuery {
            val inserted = ItemsTable.insert { it.setValues(newItem) }
            inserted.resultedValues!!.single().toItem()
        }

    override suspend fun findById(id: Long): Item? = dbQuery { selectById(id) }

    override suspend fun update(
        id: Long,
        newItem: NewItem,
    ): Item? =
        dbQuery {
            val updatedCount =
                ItemsTable.update({ ItemsTable.id eq id }) {
                    it.setValues(newItem)
                    it[updatedAt] = CurrentTimestamp
                }
            if (updatedCount == 0) null else selectById(id)
        }

    override suspend fun delete(id: Long): Boolean = dbQuery { ItemsTable.deleteWhere { ItemsTable.id eq id } > 0 }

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

    private fun selectById(id: Long): Item? =
        ItemsTable
            .selectAll()
            .where { ItemsTable.id eq id }
            .singleOrNull()
            ?.toItem()

    // 登録と更新で同じ項目を書き込む
    private fun UpdateBuilder<*>.setValues(newItem: NewItem) {
        this[ItemsTable.name] = newItem.name
        this[ItemsTable.maker] = newItem.maker
        this[ItemsTable.series] = newItem.series
        this[ItemsTable.color] = newItem.color
        this[ItemsTable.purchasePrice] = newItem.purchasePrice
        this[ItemsTable.purchaseDate] = newItem.purchaseDate
        this[ItemsTable.status] = newItem.status.name
        this[ItemsTable.memo] = newItem.memo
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

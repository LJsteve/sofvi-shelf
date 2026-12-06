package com.sofvishelf.db

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.javatime.CurrentTimestamp
import org.jetbrains.exposed.v1.javatime.date
import org.jetbrains.exposed.v1.javatime.timestamp

/** items テーブルの定義。スキーマ本体は Flyway のマイグレーションが正。 */
object ItemsTable : LongIdTable("items") {
    val name = varchar("name", length = 100)
    val maker = varchar("maker", length = 100).nullable()
    val series = varchar("series", length = 100).nullable()
    val color = varchar("color", length = 50).nullable()
    val purchasePrice = integer("purchase_price").nullable()
    val purchaseDate = date("purchase_date").nullable()
    val status = varchar("status", length = 20)
    val memo = varchar("memo", length = 1000).nullable()
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp)
}

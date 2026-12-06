package com.sofvishelf.service

import com.sofvishelf.model.Item
import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.NewItem
import com.sofvishelf.repository.ItemRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.Instant

class ItemServiceTest :
    FunSpec({
        val repository = mockk<ItemRepository>()
        val service = ItemService(repository)

        test("create はリポジトリに保存を依頼し、保存結果を返す") {
            val newItem =
                NewItem(
                    name = "サンプル怪獣",
                    maker = "サンプル工房",
                    series = null,
                    color = null,
                    purchasePrice = 8800,
                    purchaseDate = null,
                    status = ItemStatus.OWNED,
                    memo = null,
                )
            val saved =
                Item(
                    id = 1,
                    name = newItem.name,
                    maker = newItem.maker,
                    series = null,
                    color = null,
                    purchasePrice = newItem.purchasePrice,
                    purchaseDate = null,
                    status = newItem.status,
                    memo = null,
                    createdAt = Instant.parse("2026-01-15T00:00:00Z"),
                    updatedAt = Instant.parse("2026-01-15T00:00:00Z"),
                )
            coEvery { repository.create(newItem) } returns saved

            service.create(newItem) shouldBe saved

            coVerify(exactly = 1) { repository.create(newItem) }
        }
    })

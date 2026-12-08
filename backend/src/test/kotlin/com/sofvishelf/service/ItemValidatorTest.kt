package com.sofvishelf.service

import com.sofvishelf.model.ItemStatus
import com.sofvishelf.model.NewItem
import com.sofvishelf.model.ValidationException
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDate

private val valid = NewItem("名前", null, null, null, null, null, ItemStatus.OWNED, null)

private fun invalidFields(item: NewItem): List<String> =
    shouldThrow<ValidationException> { ItemValidator.validate(item) }.errors.map { it.field }

class ItemValidatorTest :
    FunSpec({
        test("上限ちょうどの値は受け付ける（絵文字は1文字と数える）") {
            shouldNotThrowAny {
                ItemValidator.validate(
                    valid.copy(
                        name = "🦖".repeat(100),
                        maker = "a".repeat(100),
                        series = "a".repeat(100),
                        color = "a".repeat(50),
                        memo = "a".repeat(1000),
                        purchasePrice = 0,
                    ),
                )
            }
        }

        test("空や空白だけの名前は受け付けない") {
            listOf("", "  ", "　").forEach { invalidFields(valid.copy(name = it)) shouldBe listOf("name") }
        }

        test("制約に違反した項目をまとめて返す") {
            val item =
                valid.copy(
                    name = "a".repeat(101),
                    maker = "a".repeat(101),
                    series = "a".repeat(101),
                    color = "a".repeat(51),
                    memo = "a".repeat(1001),
                    purchasePrice = -1,
                    purchaseDate = LocalDate.of(10000, 1, 1),
                )

            invalidFields(item) shouldBe
                listOf("name", "maker", "series", "color", "memo", "purchasePrice", "purchaseDate")
        }
    })

package dev.money.ledger.domain

import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.CategoryUsage
import dev.money.ledger.data.db.EntryType
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryRankingTest {
    @Test
    fun `ranks by frequency then latest use before default order`() {
        val categories = listOf(
            category("food", "餐饮", EntryType.EXPENSE, 1),
            category("transport", "交通", EntryType.EXPENSE, 2),
            category("shopping", "购物", EntryType.EXPENSE, 3),
            category("salary", "工资", EntryType.INCOME, 1),
        )
        val usage = listOf(
            CategoryUsage("transport", useCount = 2, lastUsedAt = 20),
            CategoryUsage("food", useCount = 5, lastUsedAt = 10),
            CategoryUsage("shopping", useCount = 2, lastUsedAt = 30),
        )

        val ranked = rankCategories(categories, usage, EntryType.EXPENSE)

        assertEquals(
            listOf("food", "shopping", "transport"),
            ranked.map { it.id },
        )
    }

    @Test
    fun `keeps unused categories in configured order and excludes other type`() {
        val categories = listOf(
            category("food", "餐饮", EntryType.EXPENSE, 2),
            category("transport", "交通", EntryType.EXPENSE, 1),
            category("salary", "工资", EntryType.INCOME, 1),
        )

        val ranked = rankCategories(categories, emptyList(), EntryType.EXPENSE)

        assertEquals(listOf("transport", "food"), ranked.map { it.id })
    }

    private fun category(
        id: String,
        name: String,
        type: EntryType,
        sortOrder: Int,
    ) = CategoryEntity(
        id = id,
        name = name,
        type = type,
        colorHex = "#000000",
        sortOrder = sortOrder,
        updatedAt = 1,
    )
}

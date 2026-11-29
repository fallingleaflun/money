package dev.money.ledger.data.sync

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.INITIAL_CATEGORY_UPDATED_AT
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class SyncMergerTest {
    @Test
    fun `newer remote entity wins and older local-only entity is kept`() {
        val localFood = category("food", "餐饮", updatedAt = 100)
        val localTravel = category("travel", "旅行", updatedAt = 100)
        val remoteFood = category("food", "吃饭", updatedAt = 200)
            .copy(iconKey = "restaurant", colorHex = "#4285F4")

        val merged = SyncMerger.merge(
            local = FinanceSnapshot(listOf(localFood, localTravel), emptyList()),
            remote = FinanceSnapshot(listOf(remoteFood), emptyList()),
        )

        assertEquals("吃饭", merged.categories.first { it.id == "food" }.name)
        assertEquals("restaurant", merged.categories.first { it.id == "food" }.iconKey)
        assertEquals("#4285F4", merged.categories.first { it.id == "food" }.colorHex)
        assertNotNull(merged.categories.firstOrNull { it.id == "travel" })
    }

    @Test
    fun `fresh install seed categories yield to synced personal configuration`() {
        val seeded = category(
            id = "category-expense-1",
            name = "餐饮",
            updatedAt = INITIAL_CATEGORY_UPDATED_AT,
        )
        val personal = seeded.copy(
            name = "工作日午餐",
            iconKey = "local_cafe",
            colorHex = "#4285F4",
            updatedAt = 500,
        )

        val merged = SyncMerger.merge(
            local = FinanceSnapshot(listOf(seeded), emptyList()),
            remote = FinanceSnapshot(listOf(personal), emptyList()),
        )

        assertEquals("工作日午餐", merged.categories.single().name)
        assertEquals("local_cafe", merged.categories.single().iconKey)
        assertEquals("#4285F4", merged.categories.single().colorHex)
    }

    @Test
    fun `newer tombstone removes category and linked transaction`() {
        val category = category("food", "餐饮", updatedAt = 100)
        val transaction = TransactionEntity(
            id = "transaction",
            type = EntryType.EXPENSE,
            amountMinor = 1000,
            categoryId = category.id,
            note = "",
            occurredOnEpochDay = 1,
            createdAt = 100,
            updatedAt = 100,
        )
        val deletedCategory = category.copy(updatedAt = 200, deletedAt = 200)

        val merged = SyncMerger.merge(
            local = FinanceSnapshot(listOf(category), listOf(transaction)),
            remote = FinanceSnapshot(listOf(deletedCategory), emptyList()),
        )

        assertEquals(200L, merged.categories.single().deletedAt)
        assertEquals(1, merged.transactions.size)
    }

    private fun category(id: String, name: String, updatedAt: Long) =
        CategoryEntity(
            id = id,
            name = name,
            type = EntryType.EXPENSE,
            colorHex = "#000000",
            sortOrder = 1,
            updatedAt = updatedAt,
        )
}


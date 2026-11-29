package dev.money.ledger.domain

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerCsvExporterTest {
    @Test
    fun `exports spreadsheet rows with utf8 bom and csv escaping`() {
        val category = CategoryEntity(
            id = "food",
            name = "餐饮",
            type = EntryType.EXPENSE,
            colorHex = "#E76F51",
            sortOrder = 1,
            updatedAt = 1,
        )
        val active = transaction(
            id = "active",
            categoryId = category.id,
            note = "咖啡, \"加奶\"\n第二行",
        )
        val deleted = transaction(
            id = "deleted",
            categoryId = category.id,
            note = "不应导出",
            deletedAt = 10,
        )

        val csv = LedgerCsvExporter.encode(
            FinanceSnapshot(listOf(category), listOf(active, deleted)),
        )

        assertTrue(csv.startsWith("\uFEFF日期,类型,分类,金额,备注\r\n"))
        assertTrue(csv.contains("2026-09-04,支出,餐饮,12.34,"))
        assertTrue(csv.contains("\"咖啡, \"\"加奶\"\"\n第二行\""))
        assertFalse(csv.contains("不应导出"))
    }

    private fun transaction(
        id: String,
        categoryId: String,
        note: String,
        deletedAt: Long? = null,
    ) = TransactionEntity(
        id = id,
        type = EntryType.EXPENSE,
        amountMinor = 1234,
        categoryId = categoryId,
        note = note,
        occurredOnEpochDay = 20_700,
        createdAt = 1,
        updatedAt = 1,
        deletedAt = deletedAt,
    )
}

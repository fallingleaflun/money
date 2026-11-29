package dev.money.ledger.data.backup

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test

class LedgerBackupCodecTest {
    private val codec = LedgerBackupCodec()

    @Test
    fun `round trips complete ledger including tombstones`() {
        val category = category("food", "餐饮", deletedAt = 20)
        val transaction = transaction("lunch", category.id, deletedAt = 30)
        val snapshot = FinanceSnapshot(
            categories = listOf(category),
            transactions = listOf(transaction),
        )

        val decoded = codec.decode(codec.encode(snapshot, exportedAt = 100))

        assertEquals(1, decoded.categories.size)
        assertEquals("餐饮", decoded.categories.single().name)
        assertEquals("pets", decoded.categories.single().iconKey)
        assertNotNull(decoded.categories.single().deletedAt)
        assertEquals(1, decoded.transactions.size)
        assertEquals(1234L, decoded.transactions.single().amountMinor)
        assertNotNull(decoded.transactions.single().deletedAt)
    }

    @Test
    fun `rejects unsupported schema version`() {
        val raw = codec.encode(
            FinanceSnapshot(
                categories = listOf(category("food", "餐饮")),
                transactions = emptyList(),
            ),
        ).replace("\"schemaVersion\": 1", "\"schemaVersion\": 2")

        assertThrows(IllegalArgumentException::class.java) {
            codec.decode(raw)
        }
    }

    @Test
    fun `rejects transaction with missing category`() {
        val raw = codec.encode(
            FinanceSnapshot(
                categories = listOf(category("food", "餐饮")),
                transactions = listOf(transaction("lunch", "food")),
            ),
        ).replace("\"categoryId\": \"food\"", "\"categoryId\": \"missing\"")

        assertThrows(IllegalArgumentException::class.java) {
            codec.decode(raw)
        }
    }

    private fun category(
        id: String,
        name: String,
        deletedAt: Long? = null,
    ) = CategoryEntity(
        id = id,
        name = name,
        type = EntryType.EXPENSE,
        colorHex = "#E76F51",
        iconKey = "pets",
        sortOrder = 1,
        updatedAt = 10,
        deletedAt = deletedAt,
    )

    private fun transaction(
        id: String,
        categoryId: String,
        deletedAt: Long? = null,
    ) = TransactionEntity(
        id = id,
        type = EntryType.EXPENSE,
        amountMinor = 1234,
        categoryId = categoryId,
        note = "午饭",
        occurredOnEpochDay = 20_700,
        createdAt = 10,
        updatedAt = 20,
        deletedAt = deletedAt,
    )
}


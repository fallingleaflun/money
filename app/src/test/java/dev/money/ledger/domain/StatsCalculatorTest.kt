package dev.money.ledger.domain

import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsCalculatorTest {
    private val anchor = LocalDate.of(2026, 11, 29)

    @Test
    fun `builds day week month and year ranges`() {
        val day = StatsCalculator.range(StatsPeriod.DAY, anchor)
        assertEquals(LocalDate.of(2026, 11, 29), day.start)
        assertEquals(LocalDate.of(2026, 11, 30), day.endExclusive)

        val week = StatsCalculator.range(StatsPeriod.WEEK, anchor)
        assertEquals(LocalDate.of(2026, 11, 23), week.start)
        assertEquals(LocalDate.of(2026, 11, 30), week.endExclusive)

        val month = StatsCalculator.range(StatsPeriod.MONTH, anchor)
        assertEquals(LocalDate.of(2026, 11, 1), month.start)
        assertEquals(LocalDate.of(2026, 12, 1), month.endExclusive)

        val year = StatsCalculator.range(StatsPeriod.YEAR, anchor)
        assertEquals(LocalDate.of(2026, 1, 1), year.start)
        assertEquals(LocalDate.of(2027, 1, 1), year.endExclusive)
    }

    @Test
    fun `groups only the selected entry type by category`() {
        val food = category("food", "餐饮", EntryType.EXPENSE)
        val transport = category("transport", "交通", EntryType.EXPENSE)
        val salary = category("salary", "工资", EntryType.INCOME)
        val transactions = listOf(
            transaction("1", EntryType.EXPENSE, 3200, food.id),
            transaction("2", EntryType.EXPENSE, 1800, food.id),
            transaction("3", EntryType.EXPENSE, 500, transport.id),
            transaction("4", EntryType.INCOME, 100_000, salary.id),
        )

        val result = StatsCalculator.categoryStats(
            transactions = transactions,
            categories = listOf(food, transport, salary),
            type = EntryType.EXPENSE,
        )

        assertEquals(2, result.size)
        assertEquals(food.id, result[0].categoryId)
        assertEquals(5000L, result[0].amountMinor)
        assertEquals(transport.id, result[1].categoryId)
    }

    private fun category(id: String, name: String, type: EntryType) =
        CategoryEntity(
            id = id,
            name = name,
            type = type,
            colorHex = "#000000",
            sortOrder = 1,
            updatedAt = 1,
        )

    private fun transaction(
        id: String,
        type: EntryType,
        amount: Long,
        categoryId: String,
    ) = TransactionEntity(
        id = id,
        type = type,
        amountMinor = amount,
        categoryId = categoryId,
        note = "",
        occurredOnEpochDay = anchor.toEpochDay(),
        createdAt = 1,
        updatedAt = 1,
    )
}


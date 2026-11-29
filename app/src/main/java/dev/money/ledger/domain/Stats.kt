package dev.money.ledger.domain

import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

enum class StatsPeriod(val label: String) {
    DAY("日"),
    WEEK("周"),
    MONTH("月"),
    YEAR("年"),
}

data class StatsRange(
    val start: LocalDate,
    val endExclusive: LocalDate,
    val label: String,
)

data class CategoryStat(
    val categoryId: String,
    val name: String,
    val colorHex: String,
    val iconKey: String,
    val amountMinor: Long,
)

object StatsCalculator {
    private val chineseWeek = WeekFields.of(DayOfWeek.MONDAY, 1)

    fun range(period: StatsPeriod, anchor: LocalDate): StatsRange {
        val start = when (period) {
            StatsPeriod.DAY -> anchor
            StatsPeriod.WEEK -> anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            StatsPeriod.MONTH -> anchor.withDayOfMonth(1)
            StatsPeriod.YEAR -> anchor.withDayOfYear(1)
        }
        val endExclusive = when (period) {
            StatsPeriod.DAY -> start.plusDays(1)
            StatsPeriod.WEEK -> start.plusWeeks(1)
            StatsPeriod.MONTH -> start.plusMonths(1)
            StatsPeriod.YEAR -> start.plusYears(1)
        }
        val label = when (period) {
            StatsPeriod.DAY -> "${start.year}年${start.monthValue}月${start.dayOfMonth}日"
            StatsPeriod.WEEK -> {
                val end = endExclusive.minusDays(1)
                "${start.monthValue}月${start.dayOfMonth}日 - " +
                    "${end.monthValue}月${end.dayOfMonth}日"
            }
            StatsPeriod.MONTH -> "${start.year}年${start.monthValue}月"
            StatsPeriod.YEAR -> "${start.year}年"
        }
        return StatsRange(start, endExclusive, label)
    }

    fun shift(anchor: LocalDate, period: StatsPeriod, amount: Long): LocalDate =
        when (period) {
            StatsPeriod.DAY -> anchor.plusDays(amount)
            StatsPeriod.WEEK -> anchor.plusWeeks(amount)
            StatsPeriod.MONTH -> anchor.plusMonths(amount)
            StatsPeriod.YEAR -> anchor.plusYears(amount)
        }

    fun categoryStats(
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        type: EntryType,
    ): List<CategoryStat> {
        val categoryById = categories.associateBy { it.id }
        return transactions
            .asSequence()
            .filter { it.type == type && it.deletedAt == null }
            .groupBy { it.categoryId }
            .map { (categoryId, rows) ->
                val category = categoryById[categoryId]
                CategoryStat(
                    categoryId = categoryId,
                    name = category?.name ?: "已删除分类",
                    colorHex = category?.colorHex ?: "#8D99AE",
                    iconKey = category?.iconKey ?: DEFAULT_CATEGORY_ICON,
                    amountMinor = rows.sumOf { it.amountMinor },
                )
            }
            .sortedByDescending { it.amountMinor }
    }

    fun monthRange(anchor: LocalDate): StatsRange =
        range(StatsPeriod.MONTH, anchor)

    fun weekdayStart(anchor: LocalDate): LocalDate =
        anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun weekNumber(anchor: LocalDate): Int =
        anchor.get(chineseWeek.weekOfWeekBasedYear())

    fun monthLabel(anchor: LocalDate): String =
        java.time.format.DateTimeFormatter
            .ofPattern("yyyy年M月", Locale.SIMPLIFIED_CHINESE)
            .format(anchor)
}


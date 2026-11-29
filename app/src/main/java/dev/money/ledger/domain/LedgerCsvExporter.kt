package dev.money.ledger.domain

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.EntryType
import java.math.BigDecimal
import java.time.LocalDate

object LedgerCsvExporter {
    fun encode(snapshot: FinanceSnapshot): String {
        val categories = snapshot.categories.associateBy { it.id }
        val rows = snapshot.transactions
            .asSequence()
            .filter { it.deletedAt == null }
            .sortedWith(compareBy({ it.occurredOnEpochDay }, { it.createdAt }))
            .map { transaction ->
                val categoryName = categories[transaction.categoryId]?.name ?: "已删除分类"
                listOf(
                    LocalDate.ofEpochDay(transaction.occurredOnEpochDay).toString(),
                    if (transaction.type == EntryType.EXPENSE) "支出" else "收入",
                    categoryName,
                    BigDecimal.valueOf(transaction.amountMinor, 2).setScale(2).toPlainString(),
                    transaction.note,
                ).joinToString(",") { escape(it) }
            }
            .toList()

        return buildString {
            append('\uFEFF')
            append("日期,类型,分类,金额,备注\r\n")
            rows.forEach { row ->
                append(row)
                append("\r\n")
            }
        }
    }

    private fun escape(value: String): String {
        if (value.none { it == ',' || it == '"' || it == '\r' || it == '\n' }) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}

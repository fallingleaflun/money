package dev.money.ledger.data.backup

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.sync.FinanceFile
import dev.money.ledger.data.sync.toFinanceFile
import dev.money.ledger.data.sync.toSnapshot
import java.time.LocalDate
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LedgerBackupCodec(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    },
) {
    fun encode(snapshot: FinanceSnapshot, exportedAt: Long = System.currentTimeMillis()): String =
        json.encodeToString(snapshot.toFinanceFile(exportedAt))

    fun decode(raw: String): FinanceSnapshot {
        val file = runCatching { json.decodeFromString<FinanceFile>(raw) }
            .getOrElse { error("不是有效的简账 JSON 备份") }
        require(file.schemaVersion == SUPPORTED_SCHEMA_VERSION) {
            "不支持的备份版本：${file.schemaVersion}"
        }

        val categoryIds = mutableSetOf<String>()
        file.categories.forEach { category ->
            require(category.id.isNotBlank()) { "备份中存在空分类 ID" }
            require(categoryIds.add(category.id)) { "备份中存在重复分类：${category.id}" }
            require(category.name.isNotBlank()) { "备份中存在空分类名称" }
            require(EntryType.entries.any { it.name == category.type }) {
                "备份中存在未知分类类型：${category.type}"
            }
            require(COLOR_PATTERN.matches(category.colorHex)) {
                "分类“${category.name}”的颜色格式无效"
            }
            require(category.iconKey.isNotBlank()) {
                "分类“${category.name}”的图标无效"
            }
        }

        val transactionIds = mutableSetOf<String>()
        file.transactions.forEach { transaction ->
            require(transaction.id.isNotBlank()) { "备份中存在空账目 ID" }
            require(transactionIds.add(transaction.id)) {
                "备份中存在重复账目：${transaction.id}"
            }
            require(EntryType.entries.any { it.name == transaction.type }) {
                "备份中存在未知账目类型：${transaction.type}"
            }
            require(transaction.amountMinor > 0) { "备份中存在无效金额" }
            require(transaction.categoryId in categoryIds) {
                "账目 ${transaction.id} 引用了不存在的分类"
            }
            require(runCatching { LocalDate.ofEpochDay(transaction.occurredOnEpochDay) }.isSuccess) {
                "账目 ${transaction.id} 的日期无效"
            }
        }

        val snapshot = file.toSnapshot()
        check(snapshot.categories.size == file.categories.size) { "备份分类转换失败" }
        check(snapshot.transactions.size == file.transactions.size) { "备份账目转换失败" }
        return snapshot
    }

    private companion object {
        const val SUPPORTED_SCHEMA_VERSION = 1
        val COLOR_PATTERN = Regex("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$")
    }
}


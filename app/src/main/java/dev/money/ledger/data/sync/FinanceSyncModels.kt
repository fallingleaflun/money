package dev.money.ledger.data.sync

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import kotlinx.serialization.Serializable

@Serializable
data class FinanceFile(
    val schemaVersion: Int = 1,
    val generatedAt: Long,
    val categories: List<CategorySyncDto>,
    val transactions: List<TransactionSyncDto>,
)

@Serializable
data class CategorySyncDto(
    val id: String,
    val name: String,
    val type: String,
    val colorHex: String,
    val iconKey: String = DEFAULT_CATEGORY_ICON,
    val sortOrder: Int,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Serializable
data class TransactionSyncDto(
    val id: String,
    val type: String,
    val amountMinor: Long,
    val categoryId: String,
    val note: String,
    val occurredOnEpochDay: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

fun FinanceSnapshot.toFinanceFile(now: Long): FinanceFile =
    FinanceFile(
        generatedAt = now,
        categories = categories.sortedBy { it.id }.map { it.toDto() },
        transactions = transactions.sortedBy { it.id }.map { it.toDto() },
    )

fun FinanceFile.toSnapshot(): FinanceSnapshot =
    FinanceSnapshot(
        categories = categories.mapNotNull { it.toEntityOrNull() },
        transactions = transactions.mapNotNull { it.toEntityOrNull() },
    )

fun FinanceSnapshot.deletedOnly(): FinanceSnapshot =
    FinanceSnapshot(
        categories = categories.filter { it.deletedAt != null },
        transactions = transactions.filter { it.deletedAt != null },
    )

private fun CategoryEntity.toDto(): CategorySyncDto =
    CategorySyncDto(
        id = id,
        name = name,
        type = type.name,
        colorHex = colorHex,
        iconKey = iconKey,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

private fun CategorySyncDto.toEntityOrNull(): CategoryEntity? {
    val entryType = EntryType.entries.firstOrNull { it.name == type } ?: return null
    return CategoryEntity(
        id = id,
        name = name,
        type = entryType,
        colorHex = colorHex,
        iconKey = iconKey,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )
}

private fun TransactionEntity.toDto(): TransactionSyncDto =
    TransactionSyncDto(
        id = id,
        type = type.name,
        amountMinor = amountMinor,
        categoryId = categoryId,
        note = note,
        occurredOnEpochDay = occurredOnEpochDay,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )

private fun TransactionSyncDto.toEntityOrNull(): TransactionEntity? {
    val entryType = EntryType.entries.firstOrNull { it.name == type } ?: return null
    if (amountMinor <= 0) return null
    return TransactionEntity(
        id = id,
        type = entryType,
        amountMinor = amountMinor,
        categoryId = categoryId,
        note = note,
        occurredOnEpochDay = occurredOnEpochDay,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
    )
}


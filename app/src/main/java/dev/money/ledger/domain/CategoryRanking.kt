package dev.money.ledger.domain

import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.CategoryUsage
import dev.money.ledger.data.db.EntryType

fun rankCategories(
    categories: List<CategoryEntity>,
    usage: List<CategoryUsage>,
    type: EntryType,
): List<CategoryEntity> {
    val usageById = usage.associateBy { it.categoryId }
    return categories
        .asSequence()
        .filter { it.type == type && it.deletedAt == null }
        .sortedWith(
            compareByDescending<CategoryEntity> {
                usageById[it.id]?.useCount ?: 0
            }
                .thenByDescending {
                    usageById[it.id]?.lastUsedAt ?: Long.MIN_VALUE
                }
                .thenBy { it.sortOrder }
                .thenBy { it.name },
        )
        .toList()
}

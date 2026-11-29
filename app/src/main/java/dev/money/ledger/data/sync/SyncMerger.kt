package dev.money.ledger.data.sync

import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.TransactionEntity

object SyncMerger {
    /**
     * Entity-level last-write-wins merge. Deletes are included because deleted rows remain
     * in the snapshot as tombstones.
     */
    fun merge(local: FinanceSnapshot, remote: FinanceSnapshot): FinanceSnapshot {
        val categories = mergeEntities(
            local = local.categories,
            remote = remote.categories,
            id = CategoryEntity::id,
            updatedAt = CategoryEntity::updatedAt,
        )
        val categoryIds = categories.mapTo(mutableSetOf()) { it.id }

        val transactions = mergeEntities(
            local = local.transactions,
            remote = remote.transactions,
            id = TransactionEntity::id,
            updatedAt = TransactionEntity::updatedAt,
        ).filter { it.categoryId in categoryIds || it.deletedAt != null }

        return FinanceSnapshot(
            categories = categories,
            transactions = transactions,
        )
    }

    private fun <T> mergeEntities(
        local: List<T>,
        remote: List<T>,
        id: (T) -> String,
        updatedAt: (T) -> Long,
    ): List<T> {
        val merged = local.associateBy(id).toMutableMap()
        remote.forEach { remoteEntity ->
            val remoteId = id(remoteEntity)
            val localEntity = merged[remoteId]
            if (localEntity == null || updatedAt(remoteEntity) > updatedAt(localEntity)) {
                merged[remoteId] = remoteEntity
            }
        }
        return merged.values.sortedBy(id)
    }
}


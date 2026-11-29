package dev.money.ledger.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query(
        """
        SELECT * FROM categories
        WHERE deletedAt IS NULL
        ORDER BY CASE type WHEN 'EXPENSE' THEN 0 ELSE 1 END, sortOrder, name
        """,
    )
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY type, sortOrder, name")
    suspend fun getAllIncludingDeleted(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun totalCount(): Int

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CategoryEntity?

    @Upsert
    suspend fun upsertAll(categories: List<CategoryEntity>)

    @Upsert
    suspend fun upsert(category: CategoryEntity)
}

@Dao
interface TransactionDao {
    @Query(
        """
        SELECT * FROM transactions
        WHERE deletedAt IS NULL
          AND occurredOnEpochDay >= :startDay
          AND occurredOnEpochDay < :endDay
        ORDER BY occurredOnEpochDay DESC, createdAt DESC
        """,
    )
    fun observeBetween(startDay: Long, endDay: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE deletedAt IS NULL
          AND occurredOnEpochDay >= :startDay
          AND occurredOnEpochDay < :endDay
        ORDER BY occurredOnEpochDay DESC, createdAt DESC
        """,
    )
    suspend fun getBetween(startDay: Long, endDay: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions ORDER BY createdAt")
    suspend fun getAllIncludingDeleted(): List<TransactionEntity>

    @Query(
        """
        SELECT categoryId, COUNT(*) AS useCount, MAX(createdAt) AS lastUsedAt
        FROM transactions
        WHERE deletedAt IS NULL
        GROUP BY categoryId
        """,
    )
    fun observeCategoryUsage(): Flow<List<CategoryUsage>>

    @Query(
        """
        SELECT COUNT(*) FROM transactions
        WHERE categoryId = :categoryId AND deletedAt IS NULL
        """,
    )
    suspend fun countActiveForCategory(categoryId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(transactions: List<TransactionEntity>)
}


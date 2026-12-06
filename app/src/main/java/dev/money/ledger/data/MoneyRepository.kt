package dev.money.ledger.data

import dev.money.ledger.data.db.CategoryDao
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.CategoryUsage
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionDao
import dev.money.ledger.data.db.TransactionEntity
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.Flow

data class FinanceSnapshot(
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
)

internal const val INITIAL_CATEGORY_UPDATED_AT = 0L

class MoneyRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
) {
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val categoryUsage: Flow<List<CategoryUsage>> = transactionDao.observeCategoryUsage()

    suspend fun ensureSeeded() {
        if (categoryDao.totalCount() > 0) return
        categoryDao.upsertAll(defaultCategories(INITIAL_CATEGORY_UPDATED_AT))
    }

    fun observeTransactions(start: LocalDate, endExclusive: LocalDate): Flow<List<TransactionEntity>> =
        transactionDao.observeBetween(start.toEpochDay(), endExclusive.toEpochDay())

    suspend fun addTransaction(
        type: EntryType,
        amountMinor: Long,
        categoryId: String,
        note: String,
        date: LocalDate,
    ): TransactionEntity {
        require(amountMinor > 0) { "金额必须大于 0" }
        val now = System.currentTimeMillis()
        val transaction = TransactionEntity(
            id = UUID.randomUUID().toString(),
            type = type,
            amountMinor = amountMinor,
            categoryId = categoryId,
            note = note.trim(),
            occurredOnEpochDay = date.toEpochDay(),
            createdAt = now,
            updatedAt = now,
        )
        transactionDao.upsert(transaction)
        return transaction
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        val now = System.currentTimeMillis()
        transactionDao.upsert(
            transaction.copy(
                deletedAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun updateTransaction(
        transaction: TransactionEntity,
        type: EntryType,
        amountMinor: Long,
        categoryId: String,
        note: String,
        date: LocalDate,
    ): TransactionEntity {
        require(amountMinor > 0) { "金额必须大于 0" }
        val updated = transaction.copy(
            type = type,
            amountMinor = amountMinor,
            categoryId = categoryId,
            note = note.trim(),
            occurredOnEpochDay = date.toEpochDay(),
            updatedAt = System.currentTimeMillis(),
            deletedAt = null,
        )
        transactionDao.upsert(updated)
        return updated
    }

    suspend fun addCategory(
        name: String,
        type: EntryType,
        colorHex: String,
        iconKey: String,
    ): CategoryEntity {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "分类名称不能为空" }
        require(iconKey.isNotBlank()) { "分类图标不能为空" }
        val all = categoryDao.getAllIncludingDeleted()
        require(all.none { it.deletedAt == null && it.type == type && it.name == cleanName }) {
            "同类型下已存在这个分类"
        }
        val now = System.currentTimeMillis()
        val category = CategoryEntity(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            type = type,
            colorHex = colorHex,
            iconKey = iconKey,
            sortOrder = (all.filter { it.type == type }.maxOfOrNull { it.sortOrder } ?: 0) + 1,
            updatedAt = now,
        )
        categoryDao.upsert(category)
        return category
    }

    suspend fun updateCategory(
        category: CategoryEntity,
        name: String,
        colorHex: String,
        iconKey: String,
    ): CategoryEntity {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "分类名称不能为空" }
        require(iconKey.isNotBlank()) { "分类图标不能为空" }
        val all = categoryDao.getAllIncludingDeleted()
        require(
            all.none {
                it.id != category.id &&
                    it.deletedAt == null &&
                    it.type == category.type &&
                    it.name == cleanName
            },
        ) {
            "同类型下已存在这个分类"
        }
        val updated = category.copy(
            name = cleanName,
            colorHex = colorHex,
            iconKey = iconKey,
            updatedAt = System.currentTimeMillis(),
        )
        categoryDao.upsert(updated)
        return updated
    }

    suspend fun deleteCategory(category: CategoryEntity): Boolean {
        if (transactionDao.countActiveForCategory(category.id) > 0) return false
        val now = System.currentTimeMillis()
        categoryDao.upsert(
            category.copy(
                deletedAt = now,
                updatedAt = now,
            ),
        )
        return true
    }

    suspend fun syncSnapshot(): FinanceSnapshot =
        FinanceSnapshot(
            categories = categoryDao.getAllIncludingDeleted(),
            transactions = transactionDao.getAllIncludingDeleted(),
        )

    suspend fun applySnapshot(snapshot: FinanceSnapshot) {
        categoryDao.upsertAll(snapshot.categories)
        transactionDao.upsertAll(snapshot.transactions)
    }

    private fun defaultCategories(now: Long): List<CategoryEntity> {
        val expense = listOf(
            SeedCategory("餐饮", "#E76F51", 1, "restaurant"),
            SeedCategory("交通", "#457B9D", 2, "directions_bus"),
            SeedCategory("购物", "#E9C46A", 3, "shopping_bag"),
            SeedCategory("居住", "#6D597A", 4, "home"),
            SeedCategory("娱乐", "#F4A261", 5, "sports_esports"),
            SeedCategory("医疗", "#2A9D8F", 6, "local_hospital"),
            SeedCategory("教育", "#577590", 7, "school"),
            SeedCategory("其他支出", "#8D99AE", 8, "category"),
        )
        val income = listOf(
            SeedCategory("工资", "#0F766E", 1, "work"),
            SeedCategory("奖金", "#E9C46A", 2, "redeem"),
            SeedCategory("理财", "#457B9D", 3, "savings"),
            SeedCategory("其他收入", "#8D99AE", 4, "payments"),
        )
        return buildList {
            expense.forEach { seed ->
                add(
                    CategoryEntity(
                        id = "category-expense-${seed.order}",
                        name = seed.name,
                        type = EntryType.EXPENSE,
                        colorHex = seed.colorHex,
                        iconKey = seed.iconKey,
                        sortOrder = seed.order,
                        updatedAt = now,
                    ),
                )
            }
            income.forEach { seed ->
                add(
                    CategoryEntity(
                        id = "category-income-${seed.order}",
                        name = seed.name,
                        type = EntryType.INCOME,
                        colorHex = seed.colorHex,
                        iconKey = seed.iconKey,
                        sortOrder = seed.order,
                        updatedAt = now,
                    ),
                )
            }
        }
    }

    private data class SeedCategory(
        val name: String,
        val colorHex: String,
        val order: Int,
        val iconKey: String,
    )
}


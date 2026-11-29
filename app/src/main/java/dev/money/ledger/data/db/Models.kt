package dev.money.ledger.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

const val DEFAULT_CATEGORY_ICON = "category"

enum class EntryType {
    EXPENSE,
    INCOME,
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: EntryType,
    val colorHex: String,
    @ColumnInfo(defaultValue = "'category'")
    val iconKey: String = DEFAULT_CATEGORY_ICON,
    val sortOrder: Int,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [
        Index("categoryId"),
        Index("occurredOnEpochDay"),
    ],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: EntryType,
    val amountMinor: Long,
    val categoryId: String,
    val note: String,
    val occurredOnEpochDay: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

data class CategoryUsage(
    val categoryId: String,
    val useCount: Int,
    val lastUsedAt: Long,
)


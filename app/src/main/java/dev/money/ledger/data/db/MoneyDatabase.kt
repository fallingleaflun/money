package dev.money.ledger.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class MoneyConverters {
    @TypeConverter
    fun entryTypeToString(value: EntryType): String = value.name

    @TypeConverter
    fun stringToEntryType(value: String): EntryType = EntryType.valueOf(value)
}

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(MoneyConverters::class)
abstract class MoneyDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        fun create(context: Context): MoneyDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                MoneyDatabase::class.java,
                "money.db",
            )
                .addMigrations(MIGRATION_1_2)
                .build()

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE categories ADD COLUMN iconKey TEXT NOT NULL DEFAULT 'category'",
                )
                database.execSQL(
                    """
                    UPDATE categories SET iconKey = CASE id
                        WHEN 'category-expense-1' THEN 'restaurant'
                        WHEN 'category-expense-2' THEN 'directions_bus'
                        WHEN 'category-expense-3' THEN 'shopping_bag'
                        WHEN 'category-expense-4' THEN 'home'
                        WHEN 'category-expense-5' THEN 'sports_esports'
                        WHEN 'category-expense-6' THEN 'local_hospital'
                        WHEN 'category-expense-7' THEN 'school'
                        WHEN 'category-expense-8' THEN 'category'
                        WHEN 'category-income-1' THEN 'work'
                        WHEN 'category-income-2' THEN 'redeem'
                        WHEN 'category-income-3' THEN 'savings'
                        WHEN 'category-income-4' THEN 'payments'
                        ELSE 'category'
                    END
                    """.trimIndent(),
                )
            }
        }
    }
}

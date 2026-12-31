package com.techbyte.cashapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.techbyte.cashapp.data.local.dao.CategoryDao
import com.techbyte.cashapp.data.local.dao.ExpenseDao
import com.techbyte.cashapp.data.local.dao.IncomeDao
import com.techbyte.cashapp.data.local.dao.NoteDao
import com.techbyte.cashapp.data.local.entity.CategoryEntity
import com.techbyte.cashapp.data.local.entity.ExpenseEntity
import com.techbyte.cashapp.data.local.entity.IncomeEntity
import com.techbyte.cashapp.data.local.entity.NoteEntity

@Database(
    entities = [
        CategoryEntity::class,
        IncomeEntity::class,
        ExpenseEntity::class,
        NoteEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun noteDao(): NoteDao

    companion object {
        const val NAME = "cashapp.db"

        val DEFAULT_CATEGORIES = listOf(
            "Food",
            "Transport",
            "Housing",
            "Bills",
            "Shopping",
            "Health",
            "Education",
            "Other"
        )

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }
        }

        fun build(context: Context, inMemory: Boolean = false): AppDatabase {
            val builder = if (inMemory) {
                Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            } else {
                Room.databaseBuilder(context, AppDatabase::class.java, NAME)
            }
            return builder
                .addMigrations(*DatabaseMigrations.ALL)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        DEFAULT_CATEGORIES.forEach { name ->
                            db.execSQL("INSERT INTO categories (name) VALUES (?)", arrayOf(name))
                        }
                    }
                })
                .build()
        }
    }
}

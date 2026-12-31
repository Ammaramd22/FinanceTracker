package com.techbyte.cashapp.data.local

import androidx.room.migration.Migration

/**
 * Add explicit Migration objects here when the schema version increases.
 * Destructive fallback is intentionally not used so existing records survive upgrades.
 *
 * Example for a future version:
 * val MIGRATION_1_2 = object : Migration(1, 2) {
 *     override fun migrate(db: SupportSQLiteDatabase) {
 *         db.execSQL("ALTER TABLE notes ADD COLUMN pinned INTEGER NOT NULL DEFAULT 0")
 *     }
 * }
 */
object DatabaseMigrations {
    val ALL: Array<Migration> = emptyArray()
}

package com.pixel.callreminderprototype.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room Database for ReminDO.
 *
 * Migration Strategy (v1 -> v2):
 * - Version 1 corresponds to the legacy SQLiteOpenHelper schema (`remindo_native.db`)
 *   containing `reminders`, `automations`, and `todos`.
 * - Because v1 defined `id TEXT PRIMARY KEY` without `NOT NULL` and `todos` lacked
 *   `has_scheduled_time`, `MIGRATION_1_2` copies all existing rows into Room-compliant tables
 *   with `NOT NULL` primary keys and adds `has_scheduled_time INTEGER NOT NULL DEFAULT 0`.
 * - `MIGRATION_1_2` also creates `dropbuy_products`, `dropbuy_price_history` (with FK + index),
 *   and `feedback_reports`. Existing user data is preserved without loss.
 */
@Database(
    entities = [
        ReminderEntity::class,
        AutomationEntity::class,
        TodoEntity::class,
        DropbuyProductEntity::class,
        DropbuyPriceHistoryEntity::class,
        FeedbackReportEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class RemindoDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun automationDao(): AutomationDao
    abstract fun todoDao(): TodoDao
    abstract fun dropbuyDao(): DropbuyDao
    abstract fun feedbackDao(): FeedbackDao

    companion object {
        const val DATABASE_NAME = "remindo_native.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Rebuild reminders preserving all rows and enforcing NOT NULL PK
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reminders_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        time_millis INTEGER NOT NULL,
                        start_at INTEGER NOT NULL,
                        language TEXT NOT NULL,
                        repeat_mode TEXT NOT NULL,
                        enabled INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        completed_occurrence_at INTEGER,
                        hidden_from_home INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO reminders_new (id, title, time_millis, start_at, language, repeat_mode, enabled, description, completed_occurrence_at, hidden_from_home)
                    SELECT id, title, time_millis, start_at, language, repeat_mode, enabled, description, completed_occurrence_at, hidden_from_home FROM reminders WHERE id IS NOT NULL
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE reminders")
                db.execSQL("ALTER TABLE reminders_new RENAME TO reminders")

                // Rebuild automations preserving all rows
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS automations_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        start_at INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        subtitle TEXT NOT NULL,
                        meal_timing TEXT NOT NULL,
                        city TEXT NOT NULL,
                        hour INTEGER NOT NULL,
                        minute INTEGER NOT NULL,
                        days_csv TEXT NOT NULL,
                        language TEXT NOT NULL,
                        enabled INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO automations_new (id, start_at, type, category, title, subtitle, meal_timing, city, hour, minute, days_csv, language, enabled)
                    SELECT id, start_at, type, category, title, subtitle, meal_timing, city, hour, minute, days_csv, language, enabled FROM automations WHERE id IS NOT NULL
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE automations")
                db.execSQL("ALTER TABLE automations_new RENAME TO automations")

                // Rebuild todos adding has_scheduled_time
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS todos_new (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        completed INTEGER NOT NULL,
                        missed INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        due_at INTEGER,
                        has_scheduled_time INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO todos_new (id, title, completed, missed, created_at, due_at, has_scheduled_time)
                    SELECT id, title, completed, missed, created_at, due_at, 0 FROM todos WHERE id IS NOT NULL
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE todos")
                db.execSQL("ALTER TABLE todos_new RENAME TO todos")

                // Dropbuy products & price history
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS dropbuy_products (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        product_url TEXT NOT NULL,
                        store_name TEXT NOT NULL,
                        image_url TEXT NOT NULL,
                        currency_symbol TEXT NOT NULL,
                        current_price REAL NOT NULL,
                        target_price REAL NOT NULL,
                        initial_price REAL NOT NULL,
                        monitoring_enabled INTEGER NOT NULL,
                        last_checked_at INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        last_error TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS dropbuy_price_history (
                        id TEXT NOT NULL PRIMARY KEY,
                        product_id TEXT NOT NULL,
                        price REAL NOT NULL,
                        recorded_at INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        FOREIGN KEY(product_id) REFERENCES dropbuy_products(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_dropbuy_price_history_product_id ON dropbuy_price_history(product_id)")

                // Feedback & Issue reports
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS feedback_reports (
                        id TEXT NOT NULL PRIMARY KEY,
                        kind TEXT NOT NULL,
                        subject TEXT NOT NULL,
                        description TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }
}

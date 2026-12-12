package com.pixel.callreminderprototype.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem

class RemindoDatabaseHelper(context: Context, dbName: String = DB_NAME) :
    SQLiteOpenHelper(context.applicationContext, dbName, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE reminders (
                id TEXT PRIMARY KEY,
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
            CREATE TABLE automations (
                id TEXT PRIMARY KEY,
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
            CREATE TABLE todos (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                completed INTEGER NOT NULL,
                missed INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                due_at INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun getAllReminders(): List<ReminderItem> {
        val list = mutableListOf<ReminderItem>()
        readableDatabase.rawQuery(
            "SELECT * FROM reminders ORDER BY time_millis ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val repeatRaw = cursor.getString(cursor.getColumnIndexOrThrow("repeat_mode"))
                val completedIdx = cursor.getColumnIndexOrThrow("completed_occurrence_at")
                list.add(
                    ReminderItem(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        timeMillis = cursor.getLong(cursor.getColumnIndexOrThrow("time_millis")),
                        startAt = cursor.getLong(cursor.getColumnIndexOrThrow("start_at")),
                        language = cursor.getString(cursor.getColumnIndexOrThrow("language")),
                        repeat = RepeatMode.entries.find { it.label == repeatRaw } ?: RepeatMode.NONE,
                        enabled = cursor.getInt(cursor.getColumnIndexOrThrow("enabled")) == 1,
                        description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        completedOccurrenceAt = if (cursor.isNull(completedIdx)) null else cursor.getLong(completedIdx),
                        hiddenFromHome = cursor.getInt(cursor.getColumnIndexOrThrow("hidden_from_home")) == 1,
                    )
                )
            }
        }
        return list
    }

    fun upsertReminder(item: ReminderItem) {
        val cv = ContentValues().apply {
            put("id", item.id)
            put("title", item.title)
            put("time_millis", item.timeMillis)
            put("start_at", item.startAt)
            put("language", item.language)
            put("repeat_mode", item.repeat.label)
            put("enabled", if (item.enabled) 1 else 0)
            put("description", item.description)
            if (item.completedOccurrenceAt != null) {
                put("completed_occurrence_at", item.completedOccurrenceAt)
            } else {
                putNull("completed_occurrence_at")
            }
            put("hidden_from_home", if (item.hiddenFromHome) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("reminders", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteReminder(id: String) {
        writableDatabase.delete("reminders", "id = ?", arrayOf(id))
    }

    fun getAllAutomations(): List<AutomationItem> {
        val list = mutableListOf<AutomationItem>()
        readableDatabase.rawQuery(
            "SELECT * FROM automations ORDER BY hour ASC, minute ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val typeRaw = cursor.getString(cursor.getColumnIndexOrThrow("type"))
                val catRaw = cursor.getString(cursor.getColumnIndexOrThrow("category"))
                val daysCsv = cursor.getString(cursor.getColumnIndexOrThrow("days_csv"))
                val days = if (daysCsv.isBlank()) {
                    emptyList()
                } else {
                    daysCsv.split(",").mapNotNull { it.toIntOrNull() }
                }
                list.add(
                    AutomationItem(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        startAt = cursor.getLong(cursor.getColumnIndexOrThrow("start_at")),
                        type = if (typeRaw == AutomationType.WEATHER.name) AutomationType.WEATHER else AutomationType.REMINDER,
                        category = AutomationCategory.entries.find { it.key == catRaw } ?: AutomationCategory.AUTO,
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        subtitle = cursor.getString(cursor.getColumnIndexOrThrow("subtitle")),
                        mealTiming = cursor.getString(cursor.getColumnIndexOrThrow("meal_timing")),
                        city = cursor.getString(cursor.getColumnIndexOrThrow("city")),
                        hour = cursor.getInt(cursor.getColumnIndexOrThrow("hour")),
                        minute = cursor.getInt(cursor.getColumnIndexOrThrow("minute")),
                        days = days,
                        language = cursor.getString(cursor.getColumnIndexOrThrow("language")),
                        enabled = cursor.getInt(cursor.getColumnIndexOrThrow("enabled")) == 1,
                    )
                )
            }
        }
        return list
    }

    fun upsertAutomation(item: AutomationItem) {
        val cv = ContentValues().apply {
            put("id", item.id)
            put("start_at", item.startAt)
            put("type", item.type.name)
            put("category", item.category.key)
            put("title", item.title)
            put("subtitle", item.subtitle)
            put("meal_timing", item.mealTiming)
            put("city", item.city)
            put("hour", item.hour)
            put("minute", item.minute)
            put("days_csv", item.days.joinToString(","))
            put("language", item.language)
            put("enabled", if (item.enabled) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("automations", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteAutomation(id: String) {
        writableDatabase.delete("automations", "id = ?", arrayOf(id))
    }

    fun getAllTodos(): List<TodoItem> {
        val list = mutableListOf<TodoItem>()
        readableDatabase.rawQuery(
            "SELECT * FROM todos ORDER BY created_at DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val dueIdx = cursor.getColumnIndexOrThrow("due_at")
                list.add(
                    TodoItem(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        completed = cursor.getInt(cursor.getColumnIndexOrThrow("completed")) == 1,
                        missed = cursor.getInt(cursor.getColumnIndexOrThrow("missed")) == 1,
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                        dueAt = if (cursor.isNull(dueIdx)) null else cursor.getLong(dueIdx),
                    )
                )
            }
        }
        return list
    }

    fun upsertTodo(item: TodoItem) {
        val cv = ContentValues().apply {
            put("id", item.id)
            put("title", item.title)
            put("completed", if (item.completed) 1 else 0)
            put("missed", if (item.missed) 1 else 0)
            put("created_at", item.createdAt)
            if (item.dueAt != null) put("due_at", item.dueAt) else putNull("due_at")
        }
        writableDatabase.insertWithOnConflict("todos", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun clearAll() {
        writableDatabase.delete("reminders", null, null)
        writableDatabase.delete("automations", null, null)
        writableDatabase.delete("todos", null, null)
    }

    companion object {
        private const val DB_NAME = "remindo_native.db"
        private const val DB_VERSION = 1
    }
}

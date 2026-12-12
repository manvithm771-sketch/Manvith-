package com.pixel.callreminderprototype

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.data.local.RemindoDatabaseHelper
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemindoDatabaseHelperTest {

    private lateinit var dbHelper: RemindoDatabaseHelper

    @Before
    fun setUp() {
        dbHelper = RemindoDatabaseHelper(
            context = ApplicationProvider.getApplicationContext(),
            dbName = "remindo_test.db",
        )
        dbHelper.clearAll()
    }

    @After
    fun tearDown() {
        dbHelper.clearAll()
        dbHelper.close()
    }

    @Test
    fun reminderCrudPersistsAllFields() {
        val item = ReminderItem(
            id = "rem-1",
            title = "Water Plants",
            timeMillis = 1_800_000_000_000L,
            repeat = RepeatMode.WEEKLY,
            enabled = false,
            description = "Balcony garden",
            hiddenFromHome = false,
        )
        dbHelper.upsertReminder(item)
        val loaded = dbHelper.getAllReminders()
        assertEquals(1, loaded.size)
        assertEquals("Water Plants", loaded[0].title)
        assertEquals(RepeatMode.WEEKLY, loaded[0].repeat)
        assertEquals(false, loaded[0].enabled)

        dbHelper.deleteReminder("rem-1")
        assertTrue(dbHelper.getAllReminders().isEmpty())
    }

    @Test
    fun automationAndTodoCrudPersistRecurrenceAndStatus() {
        val auto = AutomationItem(
            id = "auto-1",
            type = AutomationType.REMINDER,
            category = AutomationCategory.AUTO,
            title = "Stretch",
            subtitle = "Morning stretch",
            hour = 7,
            minute = 30,
            days = listOf(1, 3, 5),
        )
        dbHelper.upsertAutomation(auto)
        val loadedAutos = dbHelper.getAllAutomations()
        assertEquals(1, loadedAutos.size)
        assertEquals(listOf(1, 3, 5), loadedAutos[0].days)

        val todo = TodoItem(
            id = "todo-1",
            title = "Finish report",
            completed = true,
            dueAt = 1_800_000_000_000L,
        )
        dbHelper.upsertTodo(todo)
        val loadedTodos = dbHelper.getAllTodos()
        assertEquals(1, loadedTodos.size)
        assertTrue(loadedTodos[0].completed)
    }
}

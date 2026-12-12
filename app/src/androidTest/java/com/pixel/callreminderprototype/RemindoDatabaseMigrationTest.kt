package com.pixel.callreminderprototype

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pixel.callreminderprototype.data.local.RemindoDatabaseHelper
import com.pixel.callreminderprototype.data.local.room.DropbuyPriceHistoryEntity
import com.pixel.callreminderprototype.data.local.room.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.room.FeedbackReportEntity
import com.pixel.callreminderprototype.data.local.room.RemindoDatabase
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.FeedbackKind
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemindoDatabaseMigrationTest {

    private lateinit var context: Context
    private val dbName = "remindo_migration_test.db"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun migrate1To2PreservesLegacyRowsAndCreatesDropbuyAndFeedbackTables() = runBlocking {
        // 1. Populate v1 SQLite database using legacy RemindoDatabaseHelper
        val v1Helper = RemindoDatabaseHelper(context, dbName)
        v1Helper.upsertReminder(
            ReminderItem(
                id = "legacy-rem-1",
                title = "Morning Call",
                timeMillis = 1_800_000_000_000L,
                repeat = RepeatMode.DAILY,
                enabled = true,
                description = "Check daily goals",
            )
        )
        v1Helper.upsertAutomation(
            AutomationItem(
                id = "legacy-auto-1",
                type = AutomationType.REMINDER,
                category = AutomationCategory.HYDRATION,
                title = "250 mL",
                subtitle = "250 mL",
                hour = 10,
                minute = 30,
                days = listOf(1, 2, 3, 4, 5),
                enabled = true,
            )
        )
        v1Helper.upsertTodo(
            TodoItem(
                id = "legacy-todo-1",
                title = "Pay internet bill",
                completed = false,
                missed = false,
                dueAt = 1_800_050_000_000L,
            )
        )
        v1Helper.close()

        // 2. Open with Room using MIGRATION_1_2 and validate schema + legacy rows
        val roomDb = Room.databaseBuilder(context, RemindoDatabase::class.java, dbName)
            .addMigrations(RemindoDatabase.MIGRATION_1_2)
            .build()

        try {
            val reminders = roomDb.reminderDao().getAllOnce()
            assertEquals(1, reminders.size)
            assertEquals("Morning Call", reminders.first().title)

            val automations = roomDb.automationDao().getAllOnce()
            assertEquals(1, automations.size)
            assertEquals("1,2,3,4,5", automations.first().daysCsv)

            val todos = roomDb.todoDao().getAllOnce()
            assertEquals(1, todos.size)
            assertEquals("Pay internet bill", todos.first().title)
            assertFalse(todos.first().toDomain().hasScheduledTime)

            // 3. Verify newly created Dropbuy & Feedback tables work cleanly post-migration
            val now = System.currentTimeMillis()
            roomDb.dropbuyDao().upsertProduct(
                DropbuyProductEntity(
                    id = "db-1",
                    title = "Keychron K2",
                    productUrl = "https://www.amazon.in/dp/K2",
                    storeName = "Amazon",
                    imageUrl = "",
                    currencySymbol = "₹",
                    currentPrice = 8999.0,
                    targetPrice = 7500.0,
                    initialPrice = 8999.0,
                    monitoringEnabled = 1,
                    lastCheckedAt = now,
                    createdAt = now,
                    lastError = null,
                )
            )
            roomDb.dropbuyDao().insertPriceHistory(
                DropbuyPriceHistoryEntity(
                    id = "pt-1",
                    productId = "db-1",
                    price = 8999.0,
                    recordedAt = now,
                    note = "Initial",
                )
            )
            assertNotNull(roomDb.dropbuyDao().getProductById("db-1"))

            roomDb.feedbackDao().insert(
                FeedbackReportEntity(
                    id = "fb-1",
                    kind = FeedbackKind.FEATURE_REQUEST.name,
                    subject = "Widget",
                    description = "Add quick widget",
                    createdAt = now,
                )
            )
        } finally {
            roomDb.close()
        }
    }
}

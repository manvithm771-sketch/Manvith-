package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.SpeechScriptBuilder
import com.pixel.callreminderprototype.domain.policy.TodoDomainPolicy
import com.pixel.callreminderprototype.domain.policy.ValidationPolicy
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderPoliciesTest {

    @Test
    fun speechScriptsMatchExpectedFormat() {
        val reminder = ReminderItem(
            id = "r1",
            title = "Pay Electricity Bill",
            timeMillis = 1_700_000_000_000L,
            description = "Pay home electricity bill",
        )
        assertEquals(
            "Pay home electricity bill. Don't push it to tomorrow; you can do it today.",
            SpeechScriptBuilder.buildReminderAnnouncement(reminder),
        )

        val tablet = AutomationItem(
            id = "t1",
            type = AutomationType.REMINDER,
            category = AutomationCategory.TABLETS,
            title = "Vitamin D",
            mealTiming = "After Breakfast",
            hour = 9,
            minute = 0,
        )
        assertEquals(
            "It's time to take your tablet. After Breakfast take Vitamin D. Have a good day, and take care!",
            SpeechScriptBuilder.buildAutomationAnnouncement(tablet),
        )

        val hydration = AutomationItem(
            id = "h1",
            type = AutomationType.REMINDER,
            category = AutomationCategory.HYDRATION,
            title = "250 mL",
            subtitle = "250 mL",
            hour = 11,
            minute = 0,
        )
        assertEquals(
            "Leave your work for a moment and take a refreshing water break. Drink 250 mL of water. Then continue your work.",
            SpeechScriptBuilder.buildAutomationAnnouncement(hydration),
        )
    }

    @Test
    fun reminderScheduleCalculatorHandlesDailyWeeklyAndOneTime() {
        val now = 1_700_000_000_000L
        val pastOneTime = ReminderItem(
            id = "1",
            title = "Past",
            timeMillis = now - 60_000L,
            repeat = RepeatMode.NONE,
        )
        assertNull(ScheduleCalculator.nextReminderTrigger(pastOneTime, now))

        val futureOneTime = pastOneTime.copy(timeMillis = now + 60_000L)
        assertEquals(now + 60_000L, ScheduleCalculator.nextReminderTrigger(futureOneTime, now))

        val dailyPast = pastOneTime.copy(repeat = RepeatMode.DAILY)
        val nextDaily = ScheduleCalculator.nextReminderTrigger(dailyPast, now)
        assertNotNull(nextDaily)
        assertTrue(nextDaily!! > now)

        val weeklyPast = pastOneTime.copy(repeat = RepeatMode.WEEKLY)
        val nextWeekly = ScheduleCalculator.nextReminderTrigger(weeklyPast, now)
        assertNotNull(nextWeekly)
        assertTrue(nextWeekly!! > now)
    }

    @Test
    fun automationWeekdayScheduleRespectsSelectedDays() {
        val tz = TimeZone.getTimeZone("UTC")
        // Wednesday Jan 3, 2024 10:00 UTC -> Calendar.DAY_OF_WEEK == 4 -> zero-based index 3
        val nowCal = Calendar.getInstance(tz).apply {
            set(2024, Calendar.JANUARY, 3, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val item = AutomationItem(
            id = "a1",
            type = AutomationType.REMINDER,
            category = AutomationCategory.AUTO,
            title = "Gym",
            subtitle = "Go to gym",
            hour = 9,
            minute = 0,
            days = listOf(5), // Friday (zero-based 5)
            enabled = true,
        )
        val next = ScheduleCalculator.nextAutomationTrigger(item, nowCal.timeInMillis, tz)
        assertNotNull(next)
        val resultCal = Calendar.getInstance(tz).apply { timeInMillis = next!! }
        assertEquals(Calendar.FRIDAY, resultCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(9, resultCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun todoProgressAndFutureTaskProtectionWorkAccurately() {
        val now = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 10, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayDue = now
        val tomorrowDue = now + 86_400_000L
        val yesterdayDue = now - 86_400_000L

        val completed = TodoItem(id = "c", title = "Done", completed = true, dueAt = todayDue)
        val pendingToday = TodoItem(id = "p", title = "Today", dueAt = todayDue)
        val pendingFuture = TodoItem(id = "f", title = "Tomorrow", dueAt = tomorrowDue)
        val overdue = TodoItem(id = "m", title = "Old", dueAt = yesterdayDue)

        val summary = TodoDomainPolicy.classifyProgress(
            listOf(completed, pendingToday, pendingFuture, overdue),
            nowMillis = now,
        )
        assertEquals(1, summary.completed.size)
        assertEquals(2, summary.pending.size)
        assertEquals(1, summary.missed.size)
        assertEquals(25, summary.completionPercent)

        assertFalse(TodoDomainPolicy.isFutureTask(pendingToday, now))
        assertTrue(TodoDomainPolicy.isFutureTask(pendingFuture, now))
        assertEquals(1, TodoDomainPolicy.daysUntilTask(tomorrowDue, now))
    }

    @Test
    fun validationPoliciesValidatePhoneEmailAndWaterQuantities() {
        assertTrue(ValidationPolicy.isValidPhone("9876543210"))
        assertFalse(ValidationPolicy.isValidPhone("12345"))
        assertTrue(ValidationPolicy.isValidEmail("user@example.com"))
        assertFalse(ValidationPolicy.isValidEmail("bad-email"))

        assertEquals(37, ValidationPolicy.WATER_QUANTITIES.size)
        assertEquals("100 mL", ValidationPolicy.WATER_QUANTITIES.first())
        assertEquals("10 L", ValidationPolicy.WATER_QUANTITIES.last())

        val invalidReminder = ScheduleCalculator.validateReminderInput(
            title = "",
            description = "desc",
            selectedDateMillis = 1_800_000_000_000L,
            hasSelectedTime = true,
            selectedHour = 10,
            selectedMinute = 0,
        )
        assertTrue(invalidReminder is ValidationResult.Invalid)
    }

    @Test
    fun todoNotificationTriggerRespectsOptionalScheduledTime() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.APRIL, 10, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val customDue = Calendar.getInstance().apply {
            set(2026, Calendar.APRIL, 10, 14, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val scheduledTrigger = TodoDomainPolicy.computeTodoNotificationTrigger(
            dueAtMillis = customDue,
            nowMillis = nowCal.timeInMillis,
            hasScheduledTime = true,
        )
        assertEquals(customDue, scheduledTrigger)

        val dateOnlyTrigger = TodoDomainPolicy.computeTodoNotificationTrigger(
            dueAtMillis = customDue,
            nowMillis = nowCal.timeInMillis,
            hasScheduledTime = false,
        )
        assertNotNull(dateOnlyTrigger)
        val triggerCal = Calendar.getInstance().apply { timeInMillis = dateOnlyTrigger!! }
        assertEquals(9, triggerCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, triggerCal.get(Calendar.MINUTE))

        val pastCustom = nowCal.timeInMillis - 60_000L
        assertNull(
            TodoDomainPolicy.computeTodoNotificationTrigger(
                dueAtMillis = pastCustom,
                nowMillis = nowCal.timeInMillis,
                hasScheduledTime = true,
            )
        )
    }
}

package com.pixel.callreminderprototype.domain.policy

import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.TodoProgressSummary
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToLong

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}

object SpeechScriptBuilder {
    fun buildReminderAnnouncement(item: ReminderItem): String {
        val base = item.description.trim().ifEmpty { item.title.trim() }
        return "$base. Don't push it to tomorrow; you can do it today."
    }

    fun buildAutomationAnnouncement(item: AutomationItem): String {
        return when (item.category) {
            AutomationCategory.HYDRATION -> {
                val amount = item.subtitle.trim().ifEmpty { item.title.trim() }
                val amountPhrase = if (amount.isNotEmpty()) "$amount of water" else "some water"
                "Leave your work for a moment and take a refreshing water break. Drink $amountPhrase. Then continue your work."
            }
            AutomationCategory.TABLETS -> {
                val mealPrefix = item.mealTiming.trim().takeIf { it.isNotEmpty() }?.let { "$it " } ?: ""
                "It's time to take your tablet. ${mealPrefix}take ${item.title.trim()}. Have a good day, and take care!"
            }
            AutomationCategory.AUTO -> {
                val detail = item.subtitle.trim().ifEmpty { item.title.trim() }
                "$detail Believe in your efforts, move forward."
            }
        }
    }
}

object ScheduleCalculator {
    fun nextReminderTrigger(item: ReminderItem, nowMillis: Long): Long? {
        if (!item.enabled || item.hiddenFromHome) return null
        if (item.repeat == RepeatMode.NONE) {
            return if (item.timeMillis > nowMillis) item.timeMillis else null
        }
        val cal = Calendar.getInstance().apply { timeInMillis = item.timeMillis }
        val step = if (item.repeat == RepeatMode.DAILY) Calendar.DAY_OF_YEAR else Calendar.WEEK_OF_YEAR
        while (cal.timeInMillis <= nowMillis) {
            cal.add(step, 1)
        }
        return cal.timeInMillis
    }

    fun nextAutomationTrigger(
        item: AutomationItem,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long? {
        if (!item.enabled) return null
        val allowedDays = item.days.filter { it in 0..6 }.toSet()
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, item.hour)
            set(Calendar.MINUTE, item.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        if (allowedDays.isEmpty() || allowedDays.size >= 7) {
            return cal.timeInMillis
        }
        repeat(8) {
            val zeroBasedSun = cal.get(Calendar.DAY_OF_WEEK) - 1
            if (zeroBasedSun in allowedDays) {
                return cal.timeInMillis
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun nextDailyTimeTrigger(
        hour: Int,
        minute: Int,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun occursOnReminder(
        item: ReminderItem,
        dayStartMillis: Long,
        targetDateKey: String,
    ): Boolean {
        val remStart = DateTimeFormatters.startOfDayMillis(item.startAt)
        if (dayStartMillis < remStart) return false
        return when (item.repeat) {
            RepeatMode.DAILY -> true
            RepeatMode.WEEKLY -> {
                val orig = Calendar.getInstance().apply { timeInMillis = item.startAt }
                val target = Calendar.getInstance().apply { timeInMillis = dayStartMillis }
                orig.get(Calendar.DAY_OF_WEEK) == target.get(Calendar.DAY_OF_WEEK)
            }
            RepeatMode.NONE -> DateTimeFormatters.dateKey(item.timeMillis) == targetDateKey
        }
    }

    fun occursOnAutomation(item: AutomationItem, dayStartMillis: Long): Boolean {
        val autoStart = DateTimeFormatters.startOfDayMillis(item.startAt)
        if (dayStartMillis < autoStart) return false
        if (item.days.isEmpty() || item.days.size >= 7) return true
        val target = Calendar.getInstance().apply { timeInMillis = dayStartMillis }
        val weekdayZeroBased = target.get(Calendar.DAY_OF_WEEK) - 1
        return weekdayZeroBased in item.days
    }

    fun isReminderCompletedForOccurrence(
        item: ReminderItem,
        occurrenceMillis: Long,
    ): Boolean {
        if (item.repeat == RepeatMode.NONE && (item.hiddenFromHome || item.completedOccurrenceAt != null)) {
            return true
        }
        val completedAt = item.completedOccurrenceAt ?: return false
        return DateTimeFormatters.dateKey(completedAt) == DateTimeFormatters.dateKey(occurrenceMillis)
    }

    fun reminderCalendarStatus(
        item: ReminderItem,
        dayStartMillis: Long,
        targetDateKey: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): String {
        val completedSameDay = item.completedOccurrenceAt?.let {
            DateTimeFormatters.dateKey(it) == targetDateKey
        } == true
        if (completedSameDay || (item.repeat == RepeatMode.NONE && (item.hiddenFromHome || item.completedOccurrenceAt != null))) {
            return "Completed"
        }
        if (!item.enabled) {
            return "Paused"
        }
        val timeCal = Calendar.getInstance().apply { timeInMillis = item.timeMillis }
        val occurrenceMillis = Calendar.getInstance().apply {
            timeInMillis = dayStartMillis
            set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, timeCal.get(Calendar.SECOND))
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return if (occurrenceMillis < nowMillis) "Missed" else "Pending"
    }

    fun validateReminderInput(
        title: String,
        description: String,
        selectedDateMillis: Long?,
        hasSelectedTime: Boolean,
        selectedHour: Int,
        selectedMinute: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): ValidationResult {
        if (title.trim().isEmpty()) return ValidationResult.Invalid("Enter a reminder name.")
        if (description.trim().isEmpty()) return ValidationResult.Invalid("Enter what reminds you.")
        if (selectedDateMillis == null) return ValidationResult.Invalid("Please select a date.")
        if (!hasSelectedTime) return ValidationResult.Invalid("Please select a time.")

        val dateCal = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
        val scheduledCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
            set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val minAllowed = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, 1)
        }.timeInMillis

        return if (scheduledCal.timeInMillis < minAllowed) {
            ValidationResult.Invalid("Choose a time in the next minute or later.")
        } else {
            ValidationResult.Valid
        }
    }

    fun validateAutomationInput(
        category: AutomationCategory,
        title: String,
        note: String,
        hasSelectedTime: Boolean,
        mealTiming: String,
        selectedHour: Int,
        selectedMinute: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): ValidationResult {
        val isTablets = category == AutomationCategory.TABLETS
        val isHydration = category == AutomationCategory.HYDRATION
        if (isHydration && note.trim().isEmpty()) {
            return ValidationResult.Invalid("Please set quantity.")
        }
        if (!hasSelectedTime) {
            return ValidationResult.Invalid("Please select a time.")
        }
        val currentMin = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val chosen = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        if (chosen in currentMin until (currentMin + 60_000L)) {
            return ValidationResult.Invalid("Choose a time in the next minute or later.")
        }
        if (!isHydration && title.trim().isEmpty()) {
            return ValidationResult.Invalid(if (isTablets) "Enter tablet name." else "Enter reminder name.")
        }
        val mealOptions = if (isTablets) DateTimeFormatters.getTabletMealOptions(selectedHour) else emptyList()
        if (isTablets && mealOptions.isNotEmpty() && mealTiming !in mealOptions) {
            return ValidationResult.Invalid("Select the available before or after meal timing.")
        }
        if (!isTablets && !isHydration && note.trim().isEmpty()) {
            return ValidationResult.Invalid("Enter what you want to be reminded about.")
        }
        return ValidationResult.Valid
    }
}

object TodoDomainPolicy {
    fun classifyProgress(todos: List<TodoItem>, nowMillis: Long = System.currentTimeMillis()): TodoProgressSummary {
        val startOfToday = DateTimeFormatters.startOfDayMillis(nowMillis)
        val completed = todos.filter { it.completed }
        val pending = todos.filter {
            !it.completed && !it.missed && (it.dueAt ?: it.createdAt) >= startOfToday
        }
        val missed = todos.filter {
            it.missed || (!it.completed && (it.dueAt ?: it.createdAt) < startOfToday)
        }
        return TodoProgressSummary(completed = completed, pending = pending, missed = missed)
    }

    fun daysUntilTask(dueAtOrCreatedAt: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = DateTimeFormatters.startOfDayMillis(dueAtOrCreatedAt) - DateTimeFormatters.startOfDayMillis(nowMillis)
        return max(0, (diff / 86_400_000.0).roundToLong().toInt())
    }

    fun isFutureTask(item: TodoItem, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return daysUntilTask(item.dueAt ?: item.createdAt, nowMillis) > 0
    }

    fun computeTodoNotificationTrigger(
        dueAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        hasScheduledTime: Boolean = false,
    ): Long? {
        if (hasScheduledTime) {
            return if (dueAtMillis > nowMillis) dueAtMillis else null
        }
        val cal = Calendar.getInstance().apply {
            timeInMillis = dueAtMillis
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis > nowMillis) return cal.timeInMillis
        val todayStart = DateTimeFormatters.startOfDayMillis(nowMillis)
        val dueDayStart = DateTimeFormatters.startOfDayMillis(dueAtMillis)
        if (dueDayStart == todayStart) {
            val fallback = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 18)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (fallback.timeInMillis > nowMillis) return fallback.timeInMillis
        }
        return null
    }
}

object ValidationPolicy {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$", RegexOption.IGNORE_CASE)
    private val PHONE_REGEX = Regex("^\\d{10}$")

    val WATER_QUANTITIES: List<String> = buildList {
        for (i in 0 until 18) {
            add("${100 + i * 50} mL")
        }
        for (i in 0 until 19) {
            val liters = 1.0 + i * 0.5
            val formatted = if (liters % 1.0 == 0.0) liters.toInt().toString() else liters.toString()
            add("$formatted L")
        }
    }

    fun findWaterQuantityIndex(raw: String): Int {
        val normalized = raw.trim().lowercase().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return 3 // 250 mL default
        val idx = WATER_QUANTITIES.indexOfFirst { it.lowercase() == normalized }
        return if (idx >= 0) idx else 3
    }

    fun isValidPhone(phone: String): Boolean = PHONE_REGEX.matches(phone.trim())
    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())
}

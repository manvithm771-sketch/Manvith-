package com.pixel.callreminderprototype.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateTimeFormatters {
    fun formatShortWeekdayTime(timeMillis: Long, enabled: Boolean): String {
        val date = Date(timeMillis)
        val day = SimpleDateFormat("EEE", Locale.US).format(date)
        val time = SimpleDateFormat("h:mm a", Locale.US).format(date)
        return if (enabled) "$day\n$time" else "$day\n$time\nPaused"
    }

    fun formatDateLong(timeMillis: Long): String {
        return SimpleDateFormat("EEE, MMM d yyyy", Locale.US).format(Date(timeMillis))
    }

    fun formatCardDate(timeMillis: Long): String {
        return SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timeMillis))
    }

    fun formatTime12(timeMillis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.US).format(Date(timeMillis))
    }

    fun formatTime12(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }
        return SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
    }

    fun startOfDayMillis(timeMillis: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun dateKey(timeMillis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMillis))
    }

    fun dateKey(year: Int, monthZeroBased: Int, day: Int): String {
        val m = (monthZeroBased + 1).toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        return "$year-$m-$d"
    }

    fun getTabletMealOptions(hour24: Int): List<String> {
        return when {
            hour24 in 5..11 -> listOf("Before Breakfast", "After Breakfast")
            hour24 in 12..14 -> listOf("Before Lunch", "After Lunch")
            hour24 in 18..22 -> listOf("Before Dinner", "After Dinner")
            else -> emptyList()
        }
    }

    fun formatAutomationDaysLabel(days: List<Int>): String {
        if (days.isEmpty() || days.size >= 7) return "Every day"
        val names = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val unique = days.filter { it in 0..6 }.distinct().sorted()
        return when {
            unique == listOf(1, 2, 3, 4, 5) -> "Weekdays"
            unique == listOf(0, 6) -> "Weekends"
            else -> unique.joinToString(", ") { names[it] }
        }
    }

    fun formatTodoDueDisplay(dueAt: Long, hasScheduledTime: Boolean): String {
        val date = formatCardDate(dueAt)
        return if (hasScheduledTime) "$date · ${formatTime12(dueAt)}" else date
    }

    fun formatPrice(amount: Double, currencySymbol: String = "₹"): String {
        return if (amount % 1.0 == 0.0) {
            "$currencySymbol${amount.toLong()}"
        } else {
            "$currencySymbol${String.format(Locale.US, "%.2f", amount)}"
        }
    }
}

package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import org.junit.Assert.assertEquals
import org.junit.Test

class DateTimeFormattersTest {

    @Test
    fun tabletMealOptionsFollowMealWindows() {
        assertEquals(listOf("Before Breakfast", "After Breakfast"), DateTimeFormatters.getTabletMealOptions(8))
        assertEquals(listOf("Before Lunch", "After Lunch"), DateTimeFormatters.getTabletMealOptions(13))
        assertEquals(listOf("Before Dinner", "After Dinner"), DateTimeFormatters.getTabletMealOptions(20))
        assertEquals(emptyList<String>(), DateTimeFormatters.getTabletMealOptions(16))
    }

    @Test
    fun automationDaysLabelFormatsEveryDayWeekdaysWeekendsAndCustom() {
        assertEquals("Every day", DateTimeFormatters.formatAutomationDaysLabel(emptyList()))
        assertEquals("Weekdays", DateTimeFormatters.formatAutomationDaysLabel(listOf(1, 2, 3, 4, 5)))
        assertEquals("Weekends", DateTimeFormatters.formatAutomationDaysLabel(listOf(0, 6)))
        assertEquals("Mon, Thu", DateTimeFormatters.formatAutomationDaysLabel(listOf(4, 1)))
    }

    @Test
    fun timeAndDateKeyFormattersProduceExpectedOutput() {
        assertEquals("8:05 AM", DateTimeFormatters.formatTime12(8, 5))
        assertEquals("12:00 PM", DateTimeFormatters.formatTime12(12, 0))
        assertEquals("2026-04-09", DateTimeFormatters.dateKey(2026, 3, 9))
    }
}

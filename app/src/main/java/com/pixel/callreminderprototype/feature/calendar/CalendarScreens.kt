package com.pixel.callreminderprototype.feature.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.PaperBrushCard
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.feature.todo.TodoCardSurface
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CalendarEntryItem(
    val id: String,
    val title: String,
    val time: String,
    val kind: String,
    val statusLabel: String,
    val enabled: Boolean,
)

@Composable
fun RemindersCalendarScreen(
    reminders: List<ReminderItem>,
    automations: List<AutomationItem>,
    onBack: () -> Unit,
) {
    val today = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedKey by remember {
        mutableStateOf(
            DateTimeFormatters.dateKey(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH),
            )
        )
    }

    val daysInMonth = remember(calYear, calMonth) {
        Calendar.getInstance().apply { set(calYear, calMonth, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val firstWeekday = remember(calYear, calMonth) {
        Calendar.getInstance().apply { set(calYear, calMonth, 1) }.get(Calendar.DAY_OF_WEEK) - 1
    }
    val monthLabel = remember(calYear, calMonth) {
        val cal = Calendar.getInstance().apply { set(calYear, calMonth, 1) }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }

    val entriesByDate = remember(reminders, automations, calYear, calMonth) {
        val map = mutableMapOf<String, MutableList<CalendarEntryItem>>()
        for (day in 1..daysInMonth) {
            val dayCal = Calendar.getInstance().apply {
                set(calYear, calMonth, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dayStart = dayCal.timeInMillis
            val key = DateTimeFormatters.dateKey(calYear, calMonth, day)

            reminders.forEach { item ->
                if (ScheduleCalculator.occursOnReminder(item, dayStart, key)) {
                    map.getOrPut(key) { mutableListOf() }.add(
                        CalendarEntryItem(
                            id = item.id,
                            title = item.title,
                            time = DateTimeFormatters.formatTime12(item.timeMillis),
                            kind = "Normal reminder",
                            statusLabel = ScheduleCalculator.reminderCalendarStatus(item, dayStart, key),
                            enabled = item.enabled,
                        )
                    )
                }
            }

            automations.forEach { auto ->
                if (ScheduleCalculator.occursOnAutomation(auto, dayStart)) {
                    val kind = when {
                        auto.type == AutomationType.WEATHER -> "Weather"
                        auto.category.key == "tablets" -> "Tablet"
                        auto.category.key == "hydration" -> "Hydration"
                        else -> "Auto reminder"
                    }
                    val scheduleLabel = DateTimeFormatters.formatAutomationDaysLabel(auto.days)
                    map.getOrPut(key) { mutableListOf() }.add(
                        CalendarEntryItem(
                            id = auto.id,
                            title = auto.title,
                            time = DateTimeFormatters.formatTime12(auto.hour, auto.minute),
                            kind = kind,
                            statusLabel = if (auto.enabled) scheduleLabel else "Paused · $scheduleLabel",
                            enabled = auto.enabled,
                        )
                    )
                }
            }
        }
        map
    }

    val selectedEntries = entriesByDate[selectedKey].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF17181B), RemindoColors.DarkBg))
            )
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "Remindo Calendar",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        CalendarMonthCard(
            monthLabel = monthLabel,
            calYear = calYear,
            calMonth = calMonth,
            daysInMonth = daysInMonth,
            firstWeekday = firstWeekday,
            selectedKey = selectedKey,
            badgeCountProvider = { key -> entriesByDate[key]?.size ?: 0 },
            badgeAccentColor = Color(0xFFB9C4FF),
            onPrevMonth = {
                if (calMonth == 0) {
                    calMonth = 11
                    calYear -= 1
                } else {
                    calMonth -= 1
                }
            },
            onNextMonth = {
                if (calMonth == 11) {
                    calMonth = 0
                    calYear += 1
                } else {
                    calMonth += 1
                }
            },
            onSelectDateKey = { selectedKey = it },
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedEntries.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Text("No reminders on this date", color = Color.White.copy(alpha = 0.65f))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(selectedEntries) { idx, entry ->
                    PaperBrushCard(
                        index = idx,
                        title = entry.title,
                        subtitle = "${entry.kind}\n${entry.time}",
                        badge = entry.statusLabel,
                        showSerialNumber = false,
                        enabled = entry.enabled,
                    )
                }
            }
        }
    }
}

@Composable
fun TodoCalendarScreen(
    todos: List<TodoItem>,
    onBack: () -> Unit,
) {
    val today = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedKey by remember {
        mutableStateOf(
            DateTimeFormatters.dateKey(
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH),
            )
        )
    }

    val tasksByDate = remember(todos) {
        todos.filter { it.dueAt != null }.groupBy { DateTimeFormatters.dateKey(it.dueAt!!) }
    }
    val daysInMonth = remember(calYear, calMonth) {
        Calendar.getInstance().apply { set(calYear, calMonth, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val firstWeekday = remember(calYear, calMonth) {
        Calendar.getInstance().apply { set(calYear, calMonth, 1) }.get(Calendar.DAY_OF_WEEK) - 1
    }
    val monthLabel = remember(calYear, calMonth) {
        val cal = Calendar.getInstance().apply { set(calYear, calMonth, 1) }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }
    val selectedTasks = tasksByDate[selectedKey].orEmpty()
    val todayStart = DateTimeFormatters.startOfDayMillis()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF17181B), RemindoColors.DarkBg)))
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("To do list Calendar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        CalendarMonthCard(
            monthLabel = monthLabel,
            calYear = calYear,
            calMonth = calMonth,
            daysInMonth = daysInMonth,
            firstWeekday = firstWeekday,
            selectedKey = selectedKey,
            badgeCountProvider = { key -> tasksByDate[key]?.size ?: 0 },
            badgeAccentColor = Color(0xFF0A84FF),
            onPrevMonth = {
                if (calMonth == 0) {
                    calMonth = 11
                    calYear -= 1
                } else {
                    calMonth -= 1
                }
            },
            onNextMonth = {
                if (calMonth == 11) {
                    calMonth = 0
                    calYear += 1
                } else {
                    calMonth += 1
                }
            },
            onSelectDateKey = { selectedKey = it },
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTasks.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                Text("No tasks on this date", color = Color.White.copy(alpha = 0.65f))
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(selectedTasks, key = { _, item -> item.id }) { _, task ->
                    val status = when {
                        task.completed -> "Completed"
                        task.missed || (task.dueAt ?: task.createdAt) < todayStart -> "Missed"
                        else -> "Pending"
                    }
                    TodoCardSurface(
                        item = task,
                        statusLabel = status,
                        tintByStatus = true,
                        strikeThrough = status == "Completed",
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarMonthCard(
    monthLabel: String,
    calYear: Int,
    calMonth: Int,
    daysInMonth: Int,
    firstWeekday: Int,
    selectedKey: String,
    badgeCountProvider: (String) -> Int,
    badgeAccentColor: Color,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDateKey: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = RemindoColors.DarkSurface,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month", tint = Color.White)
                }
                Text(
                    text = monthLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(150.dp),
                )
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month", tint = Color.White)
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { wd ->
                    Text(
                        text = wd,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val totalCells = firstWeekday + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for (c in 0 until 7) {
                            val idx = r * 7 + c
                            val dayNum = idx - firstWeekday + 1
                            if (dayNum in 1..daysInMonth) {
                                val key = DateTimeFormatters.dateKey(calYear, calMonth, dayNum)
                                val selected = key == selectedKey
                                val count = badgeCountProvider(key)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) RemindoColors.DarkSelectedTeal else Color(0xFF292A2F)
                                        )
                                        .clickable { onSelectDateKey(key) },
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) RemindoColors.DarkSelectedInk else Color.White,
                                        )
                                        if (count > 0) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) RemindoColors.DarkSelectedInk else badgeAccentColor,
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

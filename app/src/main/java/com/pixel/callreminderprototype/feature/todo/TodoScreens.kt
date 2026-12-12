package com.pixel.callreminderprototype.feature.todo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.MaterialDatePickerModal
import com.pixel.callreminderprototype.core.designsystem.components.MaterialTimePickerBottomSheet
import com.pixel.callreminderprototype.core.designsystem.components.RemindoEmptyState
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionBar
import com.pixel.callreminderprototype.core.designsystem.components.WavyQuoteBanner
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.MotivationQuotes
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.policy.TodoDomainPolicy
import java.util.Calendar

@Composable
fun TodoCardSurface(
    item: TodoItem,
    statusLabel: String? = null,
    tintByStatus: Boolean = false,
    strikeThrough: Boolean = false,
    onClick: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val bgColor = when {
        tintByStatus && statusLabel == "Completed" -> Color(0xFFDCFCE7)
        tintByStatus && statusLabel == "Pending" -> Color(0xFFFFEDD5)
        tintByStatus && statusLabel == "Missed" -> Color(0xFFFEE2E2)
        else -> RemindoColors.CardWarmCream
    }
    val statusColor = when (statusLabel) {
        "Completed" -> RemindoColors.StatusCompleted
        "Pending" -> RemindoColors.StatusPending
        "Missed" -> RemindoColors.StatusMissed
        else -> RemindoColors.InkMuted
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = item.title,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = if (strikeThrough) TextDecoration.LineThrough else TextDecoration.None,
                color = RemindoColors.InkBlack,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    if (statusLabel != null) {
                        Text(
                            text = statusLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                        )
                    }
                    item.dueAt?.let { due ->
                        Text(
                            text = DateTimeFormatters.formatTodoDueDisplay(due, item.hasScheduledTime),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemindoColors.InkBlack.copy(alpha = 0.75f),
                        )
                    }
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete task",
                            tint = RemindoColors.InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    todos: List<TodoItem>,
    onOpenAddTodo: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProgress: () -> Unit,
    onCompleteTodo: (String) -> Unit,
    onMarkMissed: (String) -> Unit,
    onEditTodo: (TodoItem) -> Unit = {},
    onDeleteTodo: (String) -> Unit = {},
    onToast: (String) -> Unit,
) {
    var quoteIndex by remember { mutableIntStateOf(MotivationQuotes.pickNextIndex()) }
    val quote = MotivationQuotes.items[quoteIndex % MotivationQuotes.items.size]
    val activeTodos = remember(todos) { todos.filter { !it.completed && !it.missed } }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "To Do List",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso.copy(alpha = 0.4f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    IconButton(onClick = onOpenCalendar) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Task calendar", tint = RemindoColors.NavBrown)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso.copy(alpha = 0.4f)),
                    modifier = Modifier.size(44.dp),
                ) {
                    IconButton(onClick = onOpenProgress) {
                        Icon(Icons.Rounded.BarChart, contentDescription = "Task progress", tint = RemindoColors.NavBrown)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.AccentTerracotta,
                    modifier = Modifier.size(44.dp),
                ) {
                    IconButton(onClick = onOpenAddTodo) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add task", tint = Color.White)
                    }
                }
            }
        }

        WavyQuoteBanner(
            quote = quote,
            onNextQuote = { quoteIndex = MotivationQuotes.pickNextIndex(quoteIndex) },
        )

        if (activeTodos.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 96.dp),
            ) {
                RemindoEmptyState(
                    title = "No tasks yet",
                    subtitle = "Tap + above to add a task or schedule a due-time alert.",
                    icon = Icons.Rounded.Checklist,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(activeTodos, key = { _, item -> item.id }) { _, item ->
                    val isFuture = TodoDomainPolicy.isFutureTask(item)
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.Settled) {
                                false
                            } else if (isFuture) {
                                val days = TodoDomainPolicy.daysUntilTask(item.dueAt ?: item.createdAt)
                                val label = if (days == 1) "1 day" else "$days days"
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToast("$label after you can complete this task.")
                                false
                            } else {
                                when (value) {
                                    SwipeToDismissBoxValue.StartToEnd -> {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onCompleteTodo(item.id)
                                        true
                                    }
                                    SwipeToDismissBoxValue.EndToStart -> {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onMarkMissed(item.id)
                                        true
                                    }
                                    SwipeToDismissBoxValue.Settled -> false
                                }
                            }
                        }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val isComplete = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                            Box(
                                contentAlignment = if (isComplete) Alignment.CenterStart else Alignment.CenterEnd,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (isComplete) RemindoColors.StatusCompleted else RemindoColors.StatusMissed)
                                    .padding(horizontal = 20.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isComplete) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = Color.White,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isComplete) "Completed" else "Missed",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        },
                    ) {
                        TodoCardSurface(
                            item = item,
                            onClick = { onEditTodo(item) },
                            onDelete = {
                                onDeleteTodo(item.id)
                                onToast("Task deleted.")
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TodoEditorScreen(
    existingItem: TodoItem? = null,
    onBack: () -> Unit,
    onSave: (title: String, dueAt: Long?, hasScheduledTime: Boolean) -> Unit,
    onDelete: ((String) -> Unit)? = null,
    onToast: (String) -> Unit,
) {
    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var selectedDateMillis by remember(existingItem?.id) { mutableStateOf(existingItem?.dueAt) }
    var showDatePicker by remember { mutableStateOf(false) }

    var scheduleExactTime by remember(existingItem?.id) { mutableStateOf(existingItem?.hasScheduledTime == true) }
    val defaultCal = remember(existingItem?.id) {
        Calendar.getInstance().apply {
            val due = existingItem?.dueAt
            if (due != null && existingItem.hasScheduledTime) {
                timeInMillis = due
            } else {
                add(Calendar.HOUR_OF_DAY, 1)
            }
        }
    }
    var selectedHour by remember(existingItem?.id) { mutableIntStateOf(defaultCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(existingItem?.id) { mutableIntStateOf(defaultCal.get(Calendar.MINUTE)) }
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text(
                text = if (existingItem == null) "Add Task" else "Edit Task",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task") },
            placeholder = { Text("e.g. Buy groceries") },
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RemindoColors.BorderEspresso,
                unfocusedBorderColor = RemindoColors.BorderEspresso,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = RemindoColors.CardWarmCream.copy(alpha = 0.5f),
            border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showDatePicker = true },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(16.dp),
            ) {
                Column {
                    Text("Date", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = selectedDateMillis?.let { DateTimeFormatters.formatDateLong(it) } ?: "Choose date",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RemindoColors.InkBlack,
                    )
                }
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = RemindoColors.InkBlack)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = RemindoColors.CardWarmCream.copy(alpha = 0.5f),
            border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Optional Notification Time", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                        Text(
                            text = if (scheduleExactTime) "Notify at ${DateTimeFormatters.formatTime12(selectedHour, selectedMinute)}" else "Defaults to 9:00 AM daily reminder",
                            fontSize = 12.sp,
                            color = RemindoColors.InkMuted,
                        )
                    }
                    Switch(
                        checked = scheduleExactTime,
                        onCheckedChange = { enabled ->
                            scheduleExactTime = enabled
                            if (enabled) showTimePicker = true
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = RemindoColors.AccentTerracotta,
                            checkedThumbColor = Color.White,
                        ),
                    )
                }

                if (scheduleExactTime) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RemindoColors.PaperCream,
                        border = BorderStroke(1.dp, RemindoColors.BorderEspresso.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showTimePicker = true },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Text(
                                text = DateTimeFormatters.formatTime12(selectedHour, selectedMinute),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RemindoColors.InkBlack,
                            )
                            Icon(Icons.Rounded.Schedule, contentDescription = "Pick notification time", tint = RemindoColors.AccentTerracotta)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SwipeActionBar(
            label = if (existingItem == null) "Swipe right to add task" else "Swipe right to update task",
            activeLabel = if (existingItem == null) "Adding task..." else "Updating task...",
            trackColor = RemindoColors.AccentTerracotta,
            validateBeforeCommit = {
                val trimmed = title.trim()
                when {
                    trimmed.isEmpty() -> {
                        onToast("Enter a task first.")
                        false
                    }
                    selectedDateMillis == null -> {
                        onToast("Please select a date.")
                        false
                    }
                    else -> true
                }
            },
            onComplete = {
                val dateMs = selectedDateMillis ?: return@SwipeActionBar
                val finalDueAt = if (scheduleExactTime) {
                    val dateCal = Calendar.getInstance().apply { timeInMillis = dateMs }
                    Calendar.getInstance().apply {
                        set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
                        set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
                        set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                } else {
                    dateMs
                }
                onSave(title.trim(), finalDueAt, scheduleExactTime)
            },
        )
        if (existingItem != null && onDelete != null) {
            Spacer(modifier = Modifier.height(14.dp))
            androidx.compose.material3.OutlinedButton(
                onClick = { onDelete(existingItem.id) },
                border = BorderStroke(1.5.dp, RemindoColors.StatusMissed),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    contentColor = RemindoColors.StatusMissed,
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Delete Task", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        MaterialDatePickerModal(
            initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
            onDismiss = { showDatePicker = false },
            onConfirm = { selectedDateMillis = it },
        )
    }

    if (showTimePicker) {
        MaterialTimePickerBottomSheet(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                selectedHour = h
                selectedMinute = m
                scheduleExactTime = true
                showTimePicker = false
            },
        )
    }
}

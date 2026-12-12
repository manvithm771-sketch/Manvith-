package com.pixel.callreminderprototype.feature.reminders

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.MaterialDatePickerModal
import com.pixel.callreminderprototype.core.designsystem.components.MaterialTimePickerBottomSheet
import com.pixel.callreminderprototype.core.designsystem.components.PaperBrushCard
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionBar
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import java.util.Calendar
import java.util.UUID

@Composable
fun RemindersListScreen(
    reminders: List<ReminderItem>,
    onBack: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (ReminderItem) -> Unit,
    onToggleEnabled: (String, Boolean) -> Unit,
    onDeleteReminder: (String) -> Unit,
) {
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
                .padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
                }
                Text(
                    text = "All Reminders",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = RemindoColors.InkBlack,
                )
            }
            IconButton(onClick = onAddReminder) {
                Icon(Icons.Rounded.Add, contentDescription = "Add reminder", tint = RemindoColors.AccentTerracotta)
            }
        }

        if (reminders.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                Text("No reminders stored yet", fontSize = 16.sp, color = RemindoColors.InkMuted)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(reminders, key = { _, item -> item.id }) { idx, item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RemindoColors.CardWarmCream,
                        border = BorderStroke(1.8.dp, RemindoColors.BorderEspresso),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onEditReminder(item) },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${idx + 1}. ${item.title}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RemindoColors.InkBlack,
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                val repeatText = if (item.repeat == RepeatMode.NONE) "One-time" else item.repeat.label
                                val hiddenNote = if (item.hiddenFromHome) " · Completed" else ""
                                Text(
                                    text = "${DateTimeFormatters.formatCardDate(item.timeMillis)} · ${DateTimeFormatters.formatTime12(item.timeMillis)} ($repeatText$hiddenNote)",
                                    fontSize = 12.sp,
                                    color = RemindoColors.InkMuted,
                                )
                            }
                            Switch(
                                checked = item.enabled,
                                onCheckedChange = { onToggleEnabled(item.id, it) },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = RemindoColors.ActionOrange,
                                    checkedThumbColor = Color.White,
                                ),
                            )
                            IconButton(onClick = { onDeleteReminder(item.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = RemindoColors.StatusMissed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailScreen(
    item: ReminderItem,
    index: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val swipeState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    onEdit()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = RemindoColors.InkBlack,
                )
            }
            Text(
                text = "Reminder details",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            SwipeToDismissBox(
                state = swipeState,
                backgroundContent = {
                    val isRight = swipeState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                    Box(
                        contentAlignment = if (isRight) Alignment.CenterStart else Alignment.CenterEnd,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isRight) RemindoColors.ActionOrange else RemindoColors.StatusMissed)
                            .padding(horizontal = 20.dp),
                    ) {
                        Icon(
                            imageVector = if (isRight) Icons.Rounded.Edit else Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = Color.White,
                        )
                    }
                },
            ) {
                PaperBrushCard(
                    index = index,
                    title = item.title,
                    subtitle = DateTimeFormatters.formatTime12(item.timeMillis),
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RemindoColors.CardWarmCream,
                border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "REMIND",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = RemindoColors.InkMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.description.ifBlank { "No description added." },
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = RemindoColors.InkBlack,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = RemindoColors.BorderEspresso.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DATE",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RemindoColors.InkMuted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = DateTimeFormatters.formatDateLong(item.timeMillis),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RemindoColors.InkBlack,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TIME",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RemindoColors.InkMuted,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = DateTimeFormatters.formatTime12(item.timeMillis),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RemindoColors.InkBlack,
                            )
                        }
                    }
                }
            }

            SwipeActionBar(
                label = "Swipe right to edit reminder",
                activeLabel = "Opening editor...",
                trackColor = RemindoColors.ActionOrange,
                onComplete = onEdit,
            )

            OutlinedButton(
                onClick = onDelete,
                border = BorderStroke(1.5.dp, RemindoColors.StatusMissed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RemindoColors.StatusMissed),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete Reminder", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ReminderEditorScreen(
    existingItem: ReminderItem?,
    onBack: () -> Unit,
    onSave: (ReminderItem) -> Unit,
    onToast: (String) -> Unit,
) {
    val initialCal = remember(existingItem) {
        Calendar.getInstance().apply {
            timeInMillis = existingItem?.timeMillis ?: (System.currentTimeMillis() + 5 * 60_000L)
        }
    }

    var title by remember { mutableStateOf(existingItem?.title.orEmpty()) }
    var description by remember { mutableStateOf(existingItem?.description.orEmpty()) }
    var selectedDateMillis by remember { mutableStateOf(existingItem?.timeMillis) }
    var selectedHour by remember { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }
    var hasSelectedTime by remember { mutableStateOf(existingItem != null) }
    var repeatMode by remember { mutableStateOf(existingItem?.repeat ?: RepeatMode.NONE) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimeSheet by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RemindoColors.BorderEspresso,
        unfocusedBorderColor = RemindoColors.BorderEspresso,
        focusedLabelColor = RemindoColors.BorderEspresso,
        cursorColor = RemindoColors.AccentTerracotta,
    )

    fun validate(): Boolean {
        val result = ScheduleCalculator.validateReminderInput(
            title = title,
            description = description,
            selectedDateMillis = selectedDateMillis,
            hasSelectedTime = hasSelectedTime,
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
        )
        return when (result) {
            is ValidationResult.Valid -> true
            is ValidationResult.Invalid -> {
                onToast(result.message)
                false
            }
        }
    }

    fun commitSave() {
        val dateMs = selectedDateMillis ?: return
        val dateCal = Calendar.getInstance().apply { timeInMillis = dateMs }
        val scheduledCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
            set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        onSave(
            ReminderItem(
                id = existingItem?.id ?: UUID.randomUUID().toString(),
                title = title.trim(),
                description = description.trim(),
                timeMillis = scheduledCal.timeInMillis,
                startAt = existingItem?.startAt ?: scheduledCal.timeInMillis,
                repeat = repeatMode,
                enabled = true,
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text(
                text = if (existingItem == null) "Add Reminder" else "Edit Reminder",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Reminder Name") },
                placeholder = { Text("e.g. Electricity bill") },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("What Remind you") },
                placeholder = { Text("Write what you want to be reminded about") },
                minLines = 3,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Date", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedDateMillis?.let { DateTimeFormatters.formatDateLong(it) } ?: "Choose date",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = RemindoColors.InkBlack,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showTimeSheet = true },
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Time", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasSelectedTime) DateTimeFormatters.formatTime12(selectedHour, selectedMinute) else "Choose time",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = RemindoColors.InkBlack,
                            )
                        }
                    }
                }
            }

            Column {
                Text("Repeat", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RepeatMode.entries.forEach { mode ->
                        FilterChip(
                            selected = repeatMode == mode,
                            onClick = { repeatMode = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RemindoColors.NavBrown,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SwipeActionBar(
                label = if (existingItem == null) "Swipe right to add reminder" else "Swipe right to save changes",
                activeLabel = if (existingItem == null) "Adding..." else "Saving...",
                trackColor = RemindoColors.ActionOrange,
                validateBeforeCommit = { validate() },
                onComplete = { commitSave() },
            )
        }
    }

    if (showDatePicker) {
        MaterialDatePickerModal(
            initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis(),
            onDismiss = { showDatePicker = false },
            onConfirm = { selectedDateMillis = it },
        )
    }

    if (showTimeSheet) {
        MaterialTimePickerBottomSheet(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            onDismiss = { showTimeSheet = false },
            onConfirm = { h, m ->
                selectedHour = h
                selectedMinute = m
                hasSelectedTime = true
                showTimeSheet = false
            },
        )
    }
}

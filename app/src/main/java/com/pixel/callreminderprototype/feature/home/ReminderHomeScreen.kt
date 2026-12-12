package com.pixel.callreminderprototype.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlarmAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.PaperBrushCard
import com.pixel.callreminderprototype.core.designsystem.components.RemindoEmptyState
import com.pixel.callreminderprototype.core.designsystem.components.RemindoWordmark
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.ReminderItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderHomeScreen(
    reminders: List<ReminderItem>,
    onAddReminder: () -> Unit,
    onOpenManageAll: () -> Unit,
    onOpenCalendar: () -> Unit,
    onSelectReminder: (ReminderItem, Int) -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            RemindoWordmark()

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso.copy(alpha = 0.4f)),
                    modifier = Modifier.size(42.dp),
                ) {
                    IconButton(onClick = onOpenManageAll) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = "Manage all reminders",
                            tint = RemindoColors.NavBrown,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso.copy(alpha = 0.4f)),
                    modifier = Modifier.size(42.dp),
                ) {
                    IconButton(onClick = onOpenCalendar) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Reminders calendar",
                            tint = RemindoColors.NavBrown,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = RemindoColors.AccentTerracotta,
                    modifier = Modifier.size(42.dp),
                ) {
                    IconButton(onClick = onAddReminder) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add reminder",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        if (reminders.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 96.dp),
            ) {
                RemindoEmptyState(
                    title = "No Reminders",
                    subtitle = "Tap + above to schedule a reminder call.",
                    icon = Icons.Rounded.AlarmAdd,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(reminders, key = { _, item -> item.id }) { index, item ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                onDeleteReminder(item.id)
                                true
                            } else {
                                false
                            }
                        }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                contentAlignment = Alignment.CenterEnd,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(RemindoColors.StatusMissed)
                                    .padding(horizontal = 20.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.White,
                                )
                            }
                        },
                    ) {
                        PaperBrushCard(
                            index = index,
                            title = item.title,
                            subtitle = DateTimeFormatters.formatShortWeekdayTime(item.timeMillis, item.enabled),
                            enabled = item.enabled,
                            onClick = { onSelectReminder(item, index) },
                        )
                    }
                }
            }
        }
    }
}

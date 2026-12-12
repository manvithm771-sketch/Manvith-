package com.pixel.callreminderprototype.feature.automation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.DotMatrixClock
import com.pixel.callreminderprototype.core.designsystem.components.MaterialTimePickerBottomSheet
import com.pixel.callreminderprototype.core.designsystem.components.PaperBrushCard
import com.pixel.callreminderprototype.core.designsystem.components.RemindoWordmark
import com.pixel.callreminderprototype.core.designsystem.components.SoftPillDateDisplay
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionBar
import com.pixel.callreminderprototype.core.designsystem.components.WaterQuantityPickerSheet
import com.pixel.callreminderprototype.core.designsystem.components.rememberClockTickMillis
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.policy.ScheduleCalculator
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import java.util.Calendar
import java.util.UUID

val WEEKDAY_SHORT_LABELS = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")

@Composable
fun AutomationHubScreen(
    defaultCity: String,
    weatherSnapshot: WeatherSnapshot?,
    onRefreshSnapshot: (String) -> Unit,
    onOpenSetup: (AutomationCategory) -> Unit,
    onOpenWeather: () -> Unit,
) {
    val nowMillis = rememberClockTickMillis()
    val targetCity = defaultCity.trim().ifEmpty { "Bengaluru" }
    val weatherCity = weatherSnapshot?.city?.ifBlank { targetCity } ?: targetCity
    val weatherTemp = weatherSnapshot?.temperatureC ?: 28
    val weatherCond = weatherSnapshot?.condition?.ifBlank { "Partly Cloudy" } ?: "Partly Cloudy"

    LaunchedEffect(targetCity) {
        onRefreshSnapshot(targetCity)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.CardWarmCream,
            border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)) {
                DotMatrixClock(nowMillis = nowMillis)
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.CardWarmCream,
            border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenWeather),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(
                            text = "Call Weather Report",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RemindoColors.InkEspresso,
                        )
                        Text(
                            text = "Every Day",
                            fontSize = 12.5.sp,
                            color = RemindoColors.InkMuted,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = RemindoColors.AlertRed,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = weatherCity,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = RemindoColors.InkBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_weather_sun_cloud),
                        contentDescription = "Weather",
                        modifier = Modifier.size(58.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "$weatherTemp°C",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = RemindoColors.InkBlack,
                        )
                        Text(
                            text = weatherCond,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = RemindoColors.InkBlack,
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onOpenSetup(AutomationCategory.TABLETS) },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "Tablets Reminder",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemindoColors.InkBlack,
                            textAlign = TextAlign.Center,
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_tablets_pill),
                            contentDescription = "Tablets",
                            modifier = Modifier.size(70.dp),
                        )
                        Text(
                            text = "Set once your Tablet Reminder, auto-reminds daily",
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center,
                            color = RemindoColors.InkBlack,
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp),
                ) {
                    RemindoWordmark()
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                SoftPillDateDisplay(nowMillis = nowMillis)

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onOpenSetup(AutomationCategory.AUTO) },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Text(
                            text = "Auto Reminder",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemindoColors.InkBlack,
                            textAlign = TextAlign.Center,
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_auto_gear),
                            contentDescription = "Auto Reminder",
                            modifier = Modifier.size(72.dp),
                        )
                        Text(
                            text = "Set Daily Task Reminder Once, auto-reminds daily",
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center,
                            color = RemindoColors.InkBlack,
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = RemindoColors.CardWarmCream,
            border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable { onOpenSetup(AutomationCategory.HYDRATION) },
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hydration_drop),
                    contentDescription = "Hydration",
                    modifier = Modifier.size(64.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hydration",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RemindoColors.InkBlack,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Set your Hydration Reminder Once, it auto-reminds you every day",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = RemindoColors.InkBlack,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutomationCategoryScreen(
    category: AutomationCategory,
    automations: List<AutomationItem>,
    onBack: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (AutomationItem) -> Unit,
    onToggleItem: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteItem: (String) -> Unit,
) {
    val sectionItems = remember(automations, category) {
        automations
            .filter { it.type == AutomationType.REMINDER && it.category == category }
            .sortedWith(compareBy({ it.hour }, { it.minute }))
    }

    val title = when (category) {
        AutomationCategory.TABLETS -> "Tablets Reminder"
        AutomationCategory.HYDRATION -> "Hydration Reminder"
        AutomationCategory.AUTO -> "Auto Reminder"
    }
    val addButtonLabel = when (category) {
        AutomationCategory.TABLETS -> "Add Tablet Reminder"
        AutomationCategory.HYDRATION -> "Add Hydration Reminder"
        AutomationCategory.AUTO -> "Add Auto Reminder"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(RemindoColors.MintBackgroundTop, RemindoColors.MintBackgroundBottom)
                )
            )
            .statusBarsPadding(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
        }

        Button(
            onClick = onAddItem,
            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.MintGreen),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(50.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(addButtonLabel, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (sectionItems.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                Text("No reminders set yet", color = RemindoColors.InkMuted, fontWeight = FontWeight.Medium)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f),
            ) {
                itemsIndexed(sectionItems, key = { _, item -> item.id }) { idx, item ->
                    val dayLabel = when {
                        category == AutomationCategory.TABLETS && item.mealTiming.isNotBlank() -> item.mealTiming
                        category == AutomationCategory.TABLETS || category == AutomationCategory.HYDRATION -> "Every day"
                        else -> DateTimeFormatters.formatAutomationDaysLabel(item.days)
                    }
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                onDeleteItem(item.id)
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
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.White)
                            }
                        },
                    ) {
                        PaperBrushCard(
                            index = idx,
                            title = item.title,
                            subtitle = "$dayLabel\n${DateTimeFormatters.formatTime12(item.hour, item.minute)}",
                            showSerialNumber = false,
                            enabled = item.enabled,
                            onClick = { onEditItem(item) },
                            trailingContent = {
                                Switch(
                                    checked = item.enabled,
                                    onCheckedChange = { onToggleItem(item.id, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = RemindoColors.ActionOrange,
                                        checkedThumbColor = Color.White,
                                    ),
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AutomationItemEditorScreen(
    category: AutomationCategory,
    existingItem: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem) -> Unit,
    onDelete: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    val isTablets = category == AutomationCategory.TABLETS
    val isHydration = category == AutomationCategory.HYDRATION
    val isAuto = category == AutomationCategory.AUTO

    var titleInput by remember(existingItem?.id) { mutableStateOf(existingItem?.title.orEmpty()) }
    var noteInput by remember(existingItem?.id) {
        mutableStateOf(
            if (isHydration) {
                existingItem?.subtitle?.ifBlank { existingItem.title } ?: "250 mL"
            } else {
                existingItem?.subtitle.orEmpty()
            }
        )
    }
    var selectedHour by remember(existingItem?.id) { mutableIntStateOf(existingItem?.hour ?: 7) }
    var selectedMinute by remember(existingItem?.id) { mutableIntStateOf(existingItem?.minute ?: 0) }
    var hasSelectedTime by remember(existingItem?.id) { mutableStateOf(existingItem != null) }
    var mealTiming by remember(existingItem?.id) { mutableStateOf(existingItem?.mealTiming.orEmpty()) }
    var selectedDays by remember(existingItem?.id) { mutableStateOf(existingItem?.days?.toSet() ?: emptySet()) }
    var enabled by remember(existingItem?.id) { mutableStateOf(existingItem?.enabled ?: true) }
    var showTimeSheet by remember { mutableStateOf(false) }
    var showWaterPicker by remember { mutableStateOf(false) }

    val mealOptions = remember(selectedHour, isTablets) {
        if (isTablets) DateTimeFormatters.getTabletMealOptions(selectedHour) else emptyList()
    }
    LaunchedEffect(mealOptions) {
        if (isTablets && mealTiming.isNotEmpty() && !mealOptions.contains(mealTiming)) {
            mealTiming = ""
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RemindoColors.BorderEspresso,
        unfocusedBorderColor = RemindoColors.BorderEspresso,
        cursorColor = RemindoColors.AccentTerracotta,
    )

    fun validate(): Boolean {
        val result = ScheduleCalculator.validateAutomationInput(
            category = category,
            title = titleInput,
            note = noteInput,
            hasSelectedTime = hasSelectedTime,
            mealTiming = mealTiming,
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
                text = when {
                    existingItem != null && isTablets -> "Edit Tablet Reminder"
                    existingItem != null && isHydration -> "Edit Hydration Reminder"
                    existingItem != null -> "Edit Auto Reminder"
                    isTablets -> "Add Tablet Reminder"
                    isHydration -> "Add Hydration Reminder"
                    else -> "Add Auto Reminder"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            if (!isHydration) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(if (isTablets) "Tablet Name" else "Reminder Name") },
                    placeholder = { Text(if (isTablets) "e.g. Aspirin Med" else "e.g. Morning Meditation") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (isHydration) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Water Quantity", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RemindoColors.CardWarmCream,
                        border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showWaterPicker = true },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Column {
                                Text("Quantity", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = noteInput.ifBlank { "250 mL" },
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RemindoColors.InkBlack,
                                )
                            }
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = RemindoColors.ActionOrange)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        listOf("150 mL", "250 mL", "500 mL", "1 L").forEach { preset ->
                            FilterChip(
                                selected = noteInput.equals(preset, ignoreCase = true),
                                onClick = { noteInput = preset },
                                label = { Text(preset) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RemindoColors.NavBrown,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            } else if (!isTablets) {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("What Remind you") },
                    placeholder = { Text("Write what you want to be reminded about") },
                    minLines = 3,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showTimeSheet = true },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Column {
                        Text("Time", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (hasSelectedTime) DateTimeFormatters.formatTime12(selectedHour, selectedMinute) else "Choose time",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemindoColors.InkBlack,
                        )
                    }
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = RemindoColors.InkBlack)
                }
            }

            if (isAuto) {
                Column {
                    Text(
                        text = "Days (leave empty for Every Day)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RemindoColors.InkBlack,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        WEEKDAY_SHORT_LABELS.forEachIndexed { dayIdx, label ->
                            val selected = dayIdx in selectedDays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedDays = if (selected) selectedDays - dayIdx else selectedDays + dayIdx
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RemindoColors.NavBrown,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            }

            if (isTablets && hasSelectedTime && mealOptions.isNotEmpty()) {
                Column {
                    Text("Meal Timing", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        mealOptions.forEach { option ->
                            FilterChip(
                                selected = mealTiming == option,
                                onClick = { mealTiming = if (mealTiming == option) "" else option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RemindoColors.NavBrown,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RemindoColors.CardWarmCream.copy(alpha = 0.65f),
                border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                        Text(
                            text = if (enabled) "Scheduled alerts enabled" else "Paused",
                            fontSize = 12.sp,
                            color = RemindoColors.InkMuted,
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = RemindoColors.ActionOrange,
                            checkedThumbColor = Color.White,
                        ),
                    )
                }
            }

            SwipeActionBar(
                label = if (existingItem == null) "Swipe right to save reminder" else "Swipe right to update reminder",
                activeLabel = "Saving...",
                trackColor = RemindoColors.ActionOrange,
                validateBeforeCommit = { validate() },
                onComplete = {
                    val trimmedTitle = titleInput.trim()
                    val trimmedNote = noteInput.trim()
                    onSave(
                        AutomationItem(
                            id = existingItem?.id ?: UUID.randomUUID().toString(),
                            startAt = existingItem?.startAt ?: Calendar.getInstance().timeInMillis,
                            type = AutomationType.REMINDER,
                            category = category,
                            title = if (isHydration) trimmedNote else trimmedTitle,
                            subtitle = if (isHydration || isTablets) "" else trimmedNote,
                            mealTiming = if (isTablets && mealOptions.contains(mealTiming)) mealTiming else "",
                            hour = selectedHour,
                            minute = selectedMinute,
                            days = if (isAuto) selectedDays.sorted() else emptyList(),
                            enabled = enabled,
                        )
                    )
                },
            )

            if (existingItem != null) {
                OutlinedButton(
                    onClick = { onDelete(existingItem.id) },
                    border = BorderStroke(1.5.dp, RemindoColors.StatusMissed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RemindoColors.StatusMissed),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text("Delete Reminder", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showWaterPicker) {
        WaterQuantityPickerSheet(
            initialValue = noteInput,
            onDismiss = { showWaterPicker = false },
            onConfirm = { picked ->
                noteInput = picked
                showWaterPicker = false
            },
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

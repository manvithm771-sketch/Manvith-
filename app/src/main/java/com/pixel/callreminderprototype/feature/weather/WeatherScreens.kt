package com.pixel.callreminderprototype.feature.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.MaterialTimePickerBottomSheet
import com.pixel.callreminderprototype.core.designsystem.components.PaperBrushCard
import com.pixel.callreminderprototype.core.designsystem.components.RemindoErrorBanner
import com.pixel.callreminderprototype.core.designsystem.components.RemindoLoadingState
import com.pixel.callreminderprototype.core.designsystem.components.SwipeActionBar
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.feature.automation.WEEKDAY_SHORT_LABELS
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherReportScreen(
    weatherSettings: WeatherSettings,
    detailedWeather: DetailedWeather?,
    isLoading: Boolean,
    errorMessage: String?,
    weatherAutomations: List<AutomationItem>,
    isOnline: Boolean = true,
    hasLocationPermission: () -> Boolean,
    onRefreshWeather: (String) -> Unit,
    onDetectCity: suspend () -> Result<String>,
    onBack: () -> Unit,
    onSaveWeather: (WeatherSettings) -> Unit,
    onOpenAddWeather: () -> Unit,
    onEditWeatherAutomation: (AutomationItem) -> Unit,
    onToggleWeatherAutomation: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteWeatherAutomation: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    val activeCity = weatherSettings.city.trim().ifEmpty { "Bengaluru" }
    var cityDialogOpen by remember { mutableStateOf(false) }
    var cityInput by remember(activeCity) { mutableStateOf(activeCity) }
    var detectingCity by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun detectAndApplyCity() {
        scope.launch {
            detectingCity = true
            onDetectCity()
                .onSuccess { detected ->
                    onSaveWeather(weatherSettings.copy(city = detected))
                    onToast("Location updated to $detected")
                }
                .onFailure { err ->
                    onToast(err.message ?: "Unable to detect location.")
                }
            detectingCity = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) detectAndApplyCity() else onToast("Location permission denied.")
    }

    LaunchedEffect(activeCity) {
        onRefreshWeather(activeCity)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7F5EE), Color(0xFFF5FAF7))
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.InkBlack)
            }
            Text("Weather", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
            IconButton(onClick = { onRefreshWeather(activeCity) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = RemindoColors.InkBlack)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = RemindoColors.ActionOrange)
                Spacer(modifier = Modifier.width(6.dp))
                Text(activeCity, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
                IconButton(onClick = {
                    cityInput = activeCity
                    cityDialogOpen = true
                }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Change city", tint = RemindoColors.MintGreen, modifier = Modifier.size(18.dp))
                }
            }

            OutlinedButton(
                onClick = {
                    if (hasLocationPermission()) {
                        detectAndApplyCity()
                    } else {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                enabled = !detectingCity,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RemindoColors.MintGreen),
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = RemindoColors.MintGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (detectingCity) "Detecting..." else "Detect", fontSize = 12.5.sp, color = RemindoColors.InkBlack)
            }
        }

        if (!isOnline) {
            RemindoErrorBanner(
                message = "Offline mode: live forecast unavailable, but your scheduled weather alerts remain active.",
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }

        if (isLoading && detailedWeather == null) {
            RemindoLoadingState(
                message = "Fetching live weather for $activeCity...",
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (errorMessage != null && detailedWeather == null) {
            RemindoErrorBanner(
                message = errorMessage,
                onRetry = { onRefreshWeather(activeCity) },
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            detailedWeather?.let { w ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = RemindoColors.CardWarmCream,
                    border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_weather_sun_cloud),
                                contentDescription = null,
                                modifier = Modifier.size(68.dp),
                            )
                            Column {
                                Text(
                                    text = "${w.temperatureC}°C",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RemindoColors.InkBlack,
                                )
                                Text(
                                    text = "${w.condition} · Feels like ${w.feelsLikeC}°C",
                                    fontSize = 13.5.sp,
                                    color = RemindoColors.InkMuted,
                                )
                            }
                        }

                        HorizontalDivider(color = RemindoColors.BorderEspresso.copy(alpha = 0.18f))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            WeatherMetricPill("H / L", "${w.highC}° / ${w.lowC}°")
                            WeatherMetricPill("Humidity", "${w.humidityPercent}%")
                            WeatherMetricPill("Wind", "${w.windKmh} km/h")
                            WeatherMetricPill("Rain", "${w.rainChancePercent}%")
                        }

                        if (w.sunrise.isNotBlank() && w.sunset.isNotBlank()) {
                            Text(
                                text = "Sunrise ${w.sunrise}  ·  Sunset ${w.sunset}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = RemindoColors.InkMuted,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onOpenAddWeather,
            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.ActionOrange),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Add Weather Report", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            itemsIndexed(weatherAutomations, key = { _, a -> a.id }) { idx, auto ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            onDeleteWeatherAutomation(auto.id)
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
                        title = "Weather Report ${auto.city}",
                        subtitle = "${DateTimeFormatters.formatAutomationDaysLabel(auto.days)}\n${DateTimeFormatters.formatTime12(auto.hour, auto.minute)}",
                        showSerialNumber = false,
                        enabled = auto.enabled,
                        onClick = { onEditWeatherAutomation(auto) },
                        trailingContent = {
                            Switch(
                                checked = auto.enabled,
                                onCheckedChange = { onToggleWeatherAutomation(auto.id, it) },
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

    if (cityDialogOpen) {
        AlertDialog(
            onDismissRequest = { cityDialogOpen = false },
            title = { Text("Change city", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    label = { Text("City name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = cityInput.trim()
                    if (trimmed.isEmpty()) {
                        onToast("Enter a city first.")
                    } else {
                        onSaveWeather(weatherSettings.copy(city = trimmed))
                        cityDialogOpen = false
                    }
                }) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cityDialogOpen = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun WeatherMetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = RemindoColors.InkMuted)
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkBlack)
    }
}

@Composable
fun AddWeatherScreen(
    defaultCity: String,
    existingItem: AutomationItem?,
    onBack: () -> Unit,
    onSave: (AutomationItem, String) -> Unit,
    onDelete: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    var selectedHour by remember(existingItem?.id) { mutableIntStateOf(existingItem?.hour ?: 8) }
    var selectedMinute by remember(existingItem?.id) { mutableIntStateOf(existingItem?.minute ?: 0) }
    var hasSelectedTime by remember(existingItem?.id) { mutableStateOf(existingItem != null) }
    var selectedDays by remember(existingItem?.id) { mutableStateOf(existingItem?.days?.toSet() ?: emptySet()) }
    var enabled by remember(existingItem?.id) { mutableStateOf(existingItem?.enabled ?: true) }
    var showTimeSheet by remember { mutableStateOf(false) }
    val resolvedCity = existingItem?.city?.ifBlank { null } ?: defaultCity.ifBlank { "Bengaluru" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RemindoColors.PaperCream)
            .statusBarsPadding()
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
                text = if (existingItem == null) "Add Weather Report" else "Edit Weather Report",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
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
                    Text("Daily Weather Report Time ($resolvedCity)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RemindoColors.InkMuted)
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

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(14.dp))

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
                        text = if (enabled) "Scheduled weather alert enabled" else "Paused",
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

        Spacer(modifier = Modifier.height(22.dp))

        SwipeActionBar(
            label = if (existingItem == null) "Swipe right to add weather call" else "Swipe right to update weather call",
            activeLabel = "Saving...",
            trackColor = RemindoColors.ActionOrange,
            validateBeforeCommit = {
                if (!hasSelectedTime) {
                    onToast("Please select a time.")
                    false
                } else {
                    true
                }
            },
            onComplete = {
                onSave(
                    AutomationItem(
                        id = existingItem?.id ?: UUID.randomUUID().toString(),
                        startAt = existingItem?.startAt ?: System.currentTimeMillis(),
                        type = AutomationType.WEATHER,
                        title = "Weather - $resolvedCity",
                        city = resolvedCity,
                        hour = selectedHour,
                        minute = selectedMinute,
                        days = selectedDays.sorted(),
                        enabled = enabled,
                    ),
                    resolvedCity,
                )
            },
        )

        if (existingItem != null) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { onDelete(existingItem.id) },
                border = BorderStroke(1.5.dp, RemindoColors.StatusMissed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RemindoColors.StatusMissed),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Delete Weather Report", fontWeight = FontWeight.SemiBold)
            }
        }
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

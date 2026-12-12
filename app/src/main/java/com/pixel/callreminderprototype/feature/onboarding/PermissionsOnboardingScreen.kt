package com.pixel.callreminderprototype.feature.onboarding

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.domain.model.AppPermissionStatus

@Composable
fun PermissionsOnboardingScreen(
    permissionStatus: AppPermissionStatus,
    callingEnabled: Boolean,
    onRefreshPermissions: () -> Unit,
    onExactAlarmSettingsIntent: () -> Intent,
    onFullScreenSettingsIntent: () -> Intent,
    onToggleCallingAccount: (Boolean) -> Unit,
    onContinueToHome: () -> Unit,
    onToast: (String) -> Unit,
) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Permissions",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Step 2 of 2 · Enable permissions for accurate voice alerts and scheduled notifications.",
                fontSize = 13.5.sp,
                color = Color.White.copy(alpha = 0.68f),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                PermissionsCardsList(
                    permissionStatus = permissionStatus,
                    callingEnabled = callingEnabled,
                    onRefreshPermissions = onRefreshPermissions,
                    onExactAlarmSettingsIntent = onExactAlarmSettingsIntent,
                    onFullScreenSettingsIntent = onFullScreenSettingsIntent,
                    onToggleCallingAccount = onToggleCallingAccount,
                    onToast = onToast,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onContinueToHome,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RemindoColors.TanAccent,
                    contentColor = RemindoColors.TanInk,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Text(
                    text = "Continue to ReminDO",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PermissionsCardsList(
    permissionStatus: AppPermissionStatus,
    callingEnabled: Boolean,
    onRefreshPermissions: () -> Unit,
    onExactAlarmSettingsIntent: () -> Intent,
    onFullScreenSettingsIntent: () -> Intent,
    onToggleCallingAccount: (Boolean) -> Unit,
    onToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onRefreshPermissions()
        if (!granted) {
            onToast("Notification permission helps ReminDO display reminders and alerts.")
        }
    }

    PermissionSemanticCard(
        icon = Icons.Outlined.Notifications,
        title = "Notifications",
        bulletDescription = "Used to display scheduled reminder, weather, and To-Do alerts.",
        enabled = permissionStatus.notificationsGranted,
        containerColor = RemindoColors.CardForestGreen,
        borderColor = Color(0xFF2E6343),
        onClick = {
            if (!permissionStatus.notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onToast("Notifications are enabled.")
            }
        },
    )

    PermissionSemanticCard(
        icon = Icons.Outlined.Alarm,
        title = "Alarms & reminders",
        bulletDescription = "Allows Android AlarmManager to trigger reminders at exact scheduled times.",
        enabled = permissionStatus.exactAlarmsGranted,
        containerColor = RemindoColors.CardOliveAmber,
        borderColor = Color(0xFF47442B),
        onClick = {
            runCatching { context.startActivity(onExactAlarmSettingsIntent()) }
        },
    )

    PermissionSemanticCard(
        icon = Icons.AutoMirrored.Rounded.VolumeUp,
        title = "Voice alert presentation",
        bulletDescription = "Speaks local reminders aloud via Text-to-Speech and presents full-screen alerts when permitted by Android.",
        enabled = callingEnabled && permissionStatus.fullScreenIntentGranted,
        statusOverride = when {
            !callingEnabled -> "Paused"
            !permissionStatus.fullScreenIntentGranted -> "Enable"
            else -> "Enabled"
        },
        containerColor = RemindoColors.CardDarkOlive,
        borderColor = Color(0xFF42422E),
        onClick = {
            if (!permissionStatus.fullScreenIntentGranted) {
                runCatching { context.startActivity(onFullScreenSettingsIntent()) }
            } else {
                onToggleCallingAccount(!callingEnabled)
                onToast(if (!callingEnabled) "Scheduled voice alerts enabled." else "Scheduled voice alerts paused.")
            }
        },
    )
}

@Composable
fun PermissionSemanticCard(
    icon: ImageVector,
    title: String,
    bulletDescription: String,
    enabled: Boolean,
    containerColor: Color,
    borderColor: Color,
    statusOverride: String? = null,
    onClick: () -> Unit,
) {
    val statusText = statusOverride ?: if (enabled) "Enabled" else "Allow"
    val statusColor = if (enabled) RemindoColors.StatusEnabledMint else RemindoColors.StatusWarningAmber

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Text(
                    text = statusText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "•",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.65f),
                )
                Text(
                    text = bulletDescription,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
fun PermissionsHeader(
    title: String,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
            )
        }
        Text(
            text = title,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

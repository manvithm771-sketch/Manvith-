package com.pixel.callreminderprototype.feature.settings

import android.Manifest
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.RemindoErrorBanner
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.domain.model.AppPermissionStatus
import com.pixel.callreminderprototype.domain.model.IncomingCallPayload
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.VoiceSettings
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.policy.ValidationPolicy
import com.pixel.callreminderprototype.feature.onboarding.PermissionsCardsList
import com.pixel.callreminderprototype.feature.onboarding.PermissionsHeader
import com.pixel.callreminderprototype.system.speech.TtsInitState
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsHomeScreen(
    userAccount: UserAccount?,
    profilePhotoPath: String?,
    onSaveProfilePhoto: (android.net.Uri) -> Unit,
    onClearProfilePhoto: () -> Unit,
    onUpdateIdentity: (name: String, email: String) -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenFeedbackIssues: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenWeatherSettings: () -> Unit,
    onOpenGeneralSettings: () -> Unit,
    onTestCall: (IncomingCallPayload) -> Unit,
    onToast: (String) -> Unit,
) {
    var editDialogOpen by remember { mutableStateOf(false) }

    val avatarBitmap = remember(profilePhotoPath) {
        if (!profilePhotoPath.isNullOrBlank() && File(profilePhotoPath).exists()) {
            BitmapFactory.decodeFile(profilePhotoPath)
        } else {
            null
        }
    }

    UniverseDustBackground {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Centered Avatar
            Surface(
                shape = CircleShape,
                color = Color(0xFFD5D7DB),
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .clickable { editDialogOpen = true },
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Profile avatar",
                            tint = Color(0xFF8C929C),
                            modifier = Modifier.size(68.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = userAccount?.firstName?.ifBlank { "ReminDO User" } ?: "ReminDO User",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit profile",
                    tint = Color.White,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { editDialogOpen = true },
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = userAccount?.email.orEmpty(),
                fontSize = 14.5.sp,
                color = Color.White.copy(alpha = 0.62f),
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Primary Settings Menu Card matching Screenshot 1
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    UniverseSettingsRow(Icons.Outlined.Mic, "Voice", onOpenVoiceSettings)
                    HorizontalDivider(color = RemindoColors.UniverseDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    UniverseSettingsRow(Icons.AutoMirrored.Outlined.HelpOutline, "FAQ", onOpenFaq)
                    HorizontalDivider(color = RemindoColors.UniverseDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    UniverseSettingsRow(Icons.Outlined.VerifiedUser, "Permissions", onOpenPermissions)
                    HorizontalDivider(color = RemindoColors.UniverseDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    UniverseSettingsRow(Icons.Outlined.AddComment, "Feature Request & Issues", onOpenFeedbackIssues)
                    HorizontalDivider(color = RemindoColors.UniverseDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    UniverseSettingsRow(Icons.Outlined.Lock, "Privacy Policy", onOpenPrivacyPolicy)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary Operational Controls Card (Weather Call & Calling Preferences)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    UniverseSettingsRow(Icons.Rounded.WbSunny, "Weather-call settings", onOpenWeatherSettings)
                    HorizontalDivider(color = RemindoColors.UniverseDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    UniverseSettingsRow(Icons.Rounded.Tune, "General & Voice Setup", onOpenGeneralSettings)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onTestCall(
                        IncomingCallPayload(
                            id = "test-call",
                            title = "Sample Voice Reminder",
                            spokenMessage = "This is a test voice reminder from ReminDO. Everything is working smoothly.",
                            isReminder = false,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RemindoColors.TanAccent,
                    contentColor = RemindoColors.TanInk,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Test Voice Alert", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(110.dp))
        }
    }

    if (editDialogOpen && userAccount != null) {
        EditProfileDialog(
            userAccount = userAccount,
            avatarBitmap = avatarBitmap,
            onDismiss = { editDialogOpen = false },
            onSavePhoto = onSaveProfilePhoto,
            onClearPhoto = onClearProfilePhoto,
            onSaveIdentity = { cleanName, cleanEmail ->
                onUpdateIdentity(cleanName, cleanEmail)
                onToast("Profile updated.")
                editDialogOpen = false
            },
            onToast = onToast,
        )
    }
}

@Composable
private fun UniverseSettingsRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
        )
    }
}

@Composable
fun EditProfileDialog(
    userAccount: UserAccount,
    avatarBitmap: android.graphics.Bitmap?,
    onDismiss: () -> Unit,
    onSavePhoto: (android.net.Uri) -> Unit,
    onClearPhoto: () -> Unit,
    onSaveIdentity: (String, String) -> Unit,
    onToast: (String) -> Unit,
) {
    var nameInput by remember(userAccount.firstName) { mutableStateOf(userAccount.firstName) }
    var emailInput by remember(userAccount.email) { mutableStateOf(userAccount.email) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onSavePhoto(uri)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = RemindoColors.TanAccent,
        unfocusedBorderColor = RemindoColors.UniverseDivider,
        cursorColor = RemindoColors.TanAccent,
        focusedContainerColor = Color(0xFF101013),
        unfocusedContainerColor = Color(0xFF101013),
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = RemindoColors.UniverseCardElevated,
            border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(22.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Edit Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.75f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = CircleShape,
                    color = Color(0xFFD5D7DB),
                    modifier = Modifier.size(96.dp),
                ) {
                    if (avatarBitmap != null) {
                        Image(
                            bitmap = avatarBitmap.asImageBitmap(),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color(0xFF8C929C),
                                modifier = Modifier.size(58.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF2B2B31),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Edit Photo",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }

                if (avatarBitmap != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Remove photo",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.clickable { onClearPhoto() },
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Name", fontSize = 14.sp, color = Color.White.copy(alpha = 0.72f))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text("Email", fontSize = 14.sp, color = Color.White.copy(alpha = 0.72f))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        val cleanEmail = emailInput.trim().lowercase()
                        when {
                            cleanName.isEmpty() -> onToast("Enter your name.")
                            !ValidationPolicy.isValidEmail(cleanEmail) -> onToast("Enter a valid email.")
                            else -> onSaveIdentity(cleanName, cleanEmail)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemindoColors.TanAccent,
                        contentColor = RemindoColors.TanInk,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionsScreen(
    permissionStatus: AppPermissionStatus,
    callingEnabled: Boolean,
    onBack: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onExactAlarmSettingsIntent: () -> Intent,
    onFullScreenSettingsIntent: () -> Intent,
    onToggleCallingAccount: (Boolean) -> Unit,
    onToast: (String) -> Unit,
) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "Permissions", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
fun GeneralSettingsSubScreen(
    callingEnabled: Boolean,
    weatherEnabled: Boolean,
    onBack: () -> Unit,
    onOpenWeather: () -> Unit,
    onOpenCalling: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenFaq: () -> Unit,
    onOpenPolicy: () -> Unit,
) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "General Settings", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    SettingsSubRow(
                        Icons.Rounded.WbSunny,
                        "Daily 8 AM Weather Briefing",
                        if (weatherEnabled) "Enabled" else "Paused",
                        onOpenWeather,
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)
                    SettingsSubRow(
                        Icons.Rounded.Call,
                        "Voice Alert Setup",
                        if (callingEnabled) "Active" else "Paused",
                        onOpenCalling,
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)
                    SettingsSubRow(
                        Icons.Outlined.Mic,
                        "Spoken Voice Engine",
                        "Android on-device TextToSpeech",
                        onOpenVoice,
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)
                    SettingsSubRow(
                        Icons.AutoMirrored.Outlined.HelpOutline,
                        "FAQ",
                        "Quick answers & setup tips",
                        onOpenFaq,
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)
                    SettingsSubRow(
                        Icons.Outlined.Lock,
                        "Privacy & Policy",
                        "Local storage & permissions policy",
                        onOpenPolicy,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = RemindoColors.TanAccent)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun WeatherSettingsSubScreen(
    settings: WeatherSettings,
    hasLocationPermission: Boolean,
    onDetectCity: suspend () -> Result<String>,
    onBack: () -> Unit,
    onSave: (WeatherSettings) -> Unit,
    onTestWeatherCall: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    var city by remember(settings.city) { mutableStateOf(settings.city.ifBlank { "Bengaluru" }) }
    var enabled by remember(settings.enabled) { mutableStateOf(settings.enabled) }
    var detecting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun runDetect() {
        scope.launch {
            detecting = true
            onDetectCity()
                .onSuccess { detected ->
                    city = detected
                    onToast("City detected: $detected")
                }
                .onFailure { err ->
                    onToast(err.message ?: "Unable to detect location.")
                }
            detecting = false
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) runDetect() else onToast("Location permission denied.")
    }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "Weather-call Settings", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily 8:00 AM Weather Call", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Automatically call with today's spoken forecast.", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = RemindoColors.TanInk, checkedTrackColor = RemindoColors.TanAccent),
                        )
                    }

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("Default City", color = Color.White.copy(alpha = 0.7f)) },
                        trailingIcon = {
                            if (detecting) {
                                CircularProgressIndicator(strokeWidth = 2.dp, color = RemindoColors.TanAccent, modifier = Modifier.size(18.dp))
                            } else {
                                IconButton(
                                    onClick = {
                                        if (hasLocationPermission) runDetect() else permLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                    }
                                ) {
                                    Icon(Icons.Rounded.MyLocation, contentDescription = "Detect city", tint = RemindoColors.TanAccent)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RemindoColors.TanAccent,
                            unfocusedBorderColor = RemindoColors.UniverseDivider,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = {
                            val trimmed = city.trim()
                            if (trimmed.isEmpty()) {
                                onToast("Enter a city name.")
                            } else {
                                onSave(settings.copy(city = trimmed, enabled = enabled))
                                onToast("Weather settings saved.")
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.TanAccent, contentColor = RemindoColors.TanInk),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val trimmed = city.trim().ifEmpty { "Bengaluru" }
                            onTestWeatherCall(trimmed)
                        },
                        border = BorderStroke(1.dp, RemindoColors.TanAccent),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = RemindoColors.TanAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test weather call now", color = RemindoColors.TanAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun VoiceSettingsSubScreen(
    voiceSettings: VoiceSettings,
    availableVoices: List<Pair<String, String>>,
    ttsState: TtsInitState = TtsInitState.READY,
    onBack: () -> Unit,
    onSelectVoice: (VoiceSettings) -> Unit,
    onPreview: (String, String?) -> Unit,
) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "Voice Settings", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))

            if (ttsState == TtsInitState.INITIALIZING) {
                RemindoErrorBanner(
                    message = "Initializing speech engine. Voices will appear automatically once ready.",
                    darkTheme = true,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            } else if (ttsState == TtsInitState.FAILED) {
                RemindoErrorBanner(
                    message = "Device Text-to-Speech engine is unavailable or missing English voice data. Check Android Text-to-speech settings.",
                    darkTheme = true,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }

            OutlinedButton(
                onClick = { onPreview("Hello, this is your ReminDO reminder voice preview.", voiceSettings.voiceName) },
                enabled = ttsState != TtsInitState.FAILED,
                border = BorderStroke(1.dp, RemindoColors.TanAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = RemindoColors.TanAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Preview Current Voice", color = RemindoColors.TanAccent, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            val options = listOf(null to "Automatic device voice") + availableVoices.take(15).map { it.first to it.second }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    options.forEachIndexed { idx, (name, label) ->
                        val selected = voiceSettings.voiceName == name
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectVoice(VoiceSettings(voiceName = name, voiceLabel = label))
                                }
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                        ) {
                            Text(label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = RemindoColors.TanAccent)
                            }
                        }
                        if (idx < options.lastIndex) {
                            HorizontalDivider(color = RemindoColors.UniverseDivider)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CallingSetupSubScreen(
    callingEnabled: Boolean,
    permissionStatus: AppPermissionStatus,
    onToggle: (Boolean) -> Unit,
    onRefreshPermissions: () -> Unit,
    onExactAlarmSettingsIntent: () -> Intent,
    onFullScreenSettingsIntent: () -> Intent,
    onTestIncomingCall: () -> Unit,
    onBack: () -> Unit,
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

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onRefreshPermissions()
        if (!granted) onToast("Notification permission is needed for scheduled voice alerts.")
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        onRefreshPermissions()
    }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "Voice & Alert Setup", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(18.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Scheduled Voice Alerts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Ring and speak reminders aloud via Android AlarmManager & TextToSpeech.", color = Color.White.copy(alpha = 0.65f), fontSize = 12.5.sp)
                    }
                    Switch(
                        checked = callingEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = RemindoColors.TanInk, checkedTrackColor = RemindoColors.TanAccent),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Voice & Notification Checklist", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    PermissionChecklistRow(
                        title = "Notifications",
                        subtitle = "Show voice alert notification & To-Do due alerts",
                        granted = permissionStatus.notificationsGranted,
                        onAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)

                    PermissionChecklistRow(
                        title = "Exact Alarms",
                        subtitle = "Ring on the exact scheduled minute",
                        granted = permissionStatus.exactAlarmsGranted,
                        onAction = {
                            runCatching { context.startActivity(onExactAlarmSettingsIntent()) }
                        },
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)

                    PermissionChecklistRow(
                        title = "Full-Screen Voice Alerts",
                        subtitle = "Display scheduled voice alert over lock screen",
                        granted = permissionStatus.fullScreenIntentGranted,
                        onAction = {
                            runCatching { context.startActivity(onFullScreenSettingsIntent()) }
                        },
                    )
                    HorizontalDivider(color = RemindoColors.UniverseDivider)

                    PermissionChecklistRow(
                        title = "City Location Detection",
                        subtitle = "Auto-fill city for weather briefings",
                        granted = permissionStatus.locationGranted,
                        onAction = {
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onTestIncomingCall,
                colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.TanAccent, contentColor = RemindoColors.TanInk),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Test Voice Alert", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PermissionChecklistRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onAction: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        if (granted) {
            Text(
                text = "Enabled",
                color = RemindoColors.StatusEnabledMint,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        } else {
            OutlinedButton(
                onClick = onAction,
                border = BorderStroke(1.dp, RemindoColors.TanAccent),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("Allow", color = RemindoColors.TanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

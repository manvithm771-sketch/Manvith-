package com.pixel.callreminderprototype.system.call

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.RemindoTheme
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.domain.model.IncomingCallPayload
import com.pixel.callreminderprototype.domain.repository.PreferencesRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.system.alarm.CallScheduler
import com.pixel.callreminderprototype.system.notification.NotificationHelper
import com.pixel.callreminderprototype.system.speech.RingtonePlayer
import com.pixel.callreminderprototype.system.speech.TtsSpeechEngine
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class IncomingCallActivity : ComponentActivity() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject lateinit var callScheduler: CallScheduler
    @Inject lateinit var speechEngine: TtsSpeechEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenWindow()
        enableEdgeToEdge()

        val id = intent.getStringExtra(EXTRA_ID) ?: "reminder"
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "ReminDO Alert"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: title
        val occurrence = intent.getLongExtra(EXTRA_OCCURRENCE, System.currentTimeMillis())
        val isReminder = intent.getBooleanExtra(EXTRA_IS_REMINDER, true)

        setContent {
            val voiceSettings by preferencesRepository.voiceSettings.collectAsStateWithLifecycle()
            RemindoTheme {
                IncomingCallScreen(
                    call = IncomingCallPayload(
                        id = id,
                        title = title,
                        spokenMessage = message,
                        occurrenceTimeMillis = occurrence,
                        isReminder = isReminder,
                    ),
                    speechEngine = speechEngine,
                    preferredVoiceName = voiceSettings.voiceName,
                    onAnswered = {
                        notificationHelper.cancelNotification(id)
                        if (isReminder) {
                            lifecycleScope.launch {
                                reminderRepository.markReminderCompleted(id, occurrence)
                                callScheduler.rescheduleAllSuspending()
                            }
                        }
                    },
                    onDismiss = {
                        notificationHelper.cancelNotification(id)
                        if (isReminder) {
                            lifecycleScope.launch {
                                reminderRepository.markReminderCompleted(id, occurrence)
                                callScheduler.rescheduleAllSuspending()
                            }
                        }
                        finish()
                    },
                )
            }
        }
    }

    private fun configureLockScreenWindow() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    companion object {
        private const val EXTRA_ID = "call_id"
        private const val EXTRA_TITLE = "call_title"
        private const val EXTRA_MESSAGE = "call_message"
        private const val EXTRA_OCCURRENCE = "call_occurrence"
        private const val EXTRA_IS_REMINDER = "call_is_reminder"

        fun createIntent(
            context: Context,
            id: String,
            title: String,
            spokenMessage: String,
            occurrenceMillis: Long,
            isReminder: Boolean,
        ): Intent {
            return Intent(context, IncomingCallActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(EXTRA_ID, id)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_MESSAGE, spokenMessage)
                putExtra(EXTRA_OCCURRENCE, occurrenceMillis)
                putExtra(EXTRA_IS_REMINDER, isReminder)
            }
        }
    }
}

@Composable
fun IncomingCallScreen(
    call: IncomingCallPayload,
    speechEngine: TtsSpeechEngine,
    preferredVoiceName: String?,
    onAnswered: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val ringtonePlayer = remember { RingtonePlayer(context) }

    var answered by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var speechStatus by remember { mutableStateOf("Preparing voice engine...") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> ringtonePlayer.stop()
                Lifecycle.Event.ON_DESTROY -> {
                    ringtonePlayer.stop()
                    speechEngine.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        ringtonePlayer.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            ringtonePlayer.stop()
            speechEngine.stop()
        }
    }

    LaunchedEffect(answered) {
        if (answered) {
            ringtonePlayer.stop()
            speechStatus = "Preparing voice alert..."
            speechEngine.speak(
                text = call.spokenMessage,
                preferredVoiceName = preferredVoiceName,
                onStart = { speechStatus = "Speaking reminder..." },
                onDone = { speechStatus = "Spoken alert finished" },
                onError = { msg -> speechStatus = msg },
            )
            while (true) {
                delay(1000L)
                elapsedSeconds += 1
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    UniverseDustBackground {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(110.dp),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = (if (answered) RemindoColors.StatusCompleted else RemindoColors.ActionOrange)
                                .copy(alpha = 0.22f),
                            radius = (size.minDimension / 2f) * pulseScale,
                        )
                        drawCircle(
                            color = if (answered) RemindoColors.StatusCompleted else RemindoColors.ActionOrange,
                            radius = size.minDimension * 0.32f,
                        )
                    }
                    Icon(
                        imageVector = if (answered) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = if (answered) "Voice Reminder Active" else "Scheduled Voice Reminder",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.72f),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = call.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                val mins = (elapsedSeconds / 60).toString().padStart(2, '0')
                val secs = (elapsedSeconds % 60).toString().padStart(2, '0')
                Text(
                    text = if (answered) "$mins:$secs" else "Local scheduled alert",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.65f),
                )

                if (answered) {
                    Spacer(modifier = Modifier.height(28.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RemindoColors.UniverseCard,
                        border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = RemindoColors.TanAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = speechStatus,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RemindoColors.TanAccent,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = call.spokenMessage,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = Color.White.copy(alpha = 0.92f),
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            ringtonePlayer.stop()
                            speechEngine.stop()
                            onDismiss()
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = RemindoColors.StatusMissed,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier.size(68.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "Dismiss",
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (answered) "Close" else "Dismiss",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }

                if (!answered) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                answered = true
                                onAnswered()
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = RemindoColors.StatusCompleted,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier.size(68.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen",
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Listen",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

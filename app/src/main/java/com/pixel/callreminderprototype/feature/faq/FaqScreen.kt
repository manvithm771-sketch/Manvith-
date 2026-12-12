package com.pixel.callreminderprototype.feature.faq

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.feature.onboarding.PermissionsHeader

private data class FaqEntry(
    val number: String,
    val question: String,
    val answer: String,
)

private val FAQ_ENTRIES = listOf(
    FaqEntry(
        number = "01",
        question = "How do I create a reminder?",
        answer = "Tap the + button on the Reminder tab, enter a reminder name and spoken description, choose your date and time, pick a repeat frequency (None, Daily, Weekly), and swipe right to save.",
    ),
    FaqEntry(
        number = "02",
        question = "How do I edit or delete an existing reminder?",
        answer = "Tap any reminder card to view its details and swipe right to edit or tap Delete Reminder. You can also swipe left directly on a card or manage all reminders from the list icon.",
    ),
    FaqEntry(
        number = "03",
        question = "How do I create a To-do task?",
        answer = "Open the To Do tab and tap +. Enter your task, choose a date, optionally toggle a notification time, and swipe right to add it. Swipe right on active tasks to complete them or left to mark missed.",
    ),
    FaqEntry(
        number = "04",
        question = "What is Automation in Remindo?",
        answer = "Automation schedules repeating daily reminders such as Tablet meal-window prompts, Hydration intake calls, Auto weekday routines, and Weather Report briefings without needing to recreate them every day.",
    ),
    FaqEntry(
        number = "05",
        question = "How do I set an Automation Reminder?",
        answer = "Open the Automation tab and select Tablets Reminder, Auto Reminder, Hydration, or Call Weather Report. Tap Add, set the schedule and details, and swipe right to activate.",
    ),
    FaqEntry(
        number = "06",
        question = "What is Dropbuy, and how does it work?",
        answer = "Dropbuy tracks product links from online stores and monitors their prices in the background via WorkManager. Paste any product URL, auto-fetch the current price, set your target alert price, view the live price history graph, and receive instant notifications when the price drops.",
    ),
    FaqEntry(
        number = "07",
        question = "What happens if I clear Remindo's app data or uninstall the app?",
        answer = "ReminDO stores reminders, automations, Dropbuy products, and preferences privately on your device inside Room SQLite and DataStore. Clearing app data or uninstalling permanently deletes all local records.",
    ),
    FaqEntry(
        number = "08",
        question = "What should I do if Remindo is not reminding me?",
        answer = "Open Settings → Permissions (or Voice & Alert Setup) and confirm Notifications, Alarms & reminders, and Voice alert presentation are all Enabled, and check battery optimization settings on your phone.",
    ),
)

@Composable
fun FaqScreen(onBack: () -> Unit) {
    var expandedIndex by remember { mutableIntStateOf(-1) }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "FAQ", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    FAQ_ENTRIES.forEachIndexed { idx, entry ->
                        val expanded = expandedIndex == idx
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedIndex = if (expanded) -1 else idx }
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = entry.number,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RemindoColors.TanAccent,
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = entry.question,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 22.sp,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.75f),
                                )
                            }

                            if (expanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = entry.answer,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.padding(start = 32.dp),
                                )
                            }
                        }
                        if (idx < FAQ_ENTRIES.lastIndex) {
                            HorizontalDivider(
                                color = RemindoColors.UniverseDivider,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

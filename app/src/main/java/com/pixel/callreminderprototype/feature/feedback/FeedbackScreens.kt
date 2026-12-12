package com.pixel.callreminderprototype.feature.feedback

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.FeedbackKind
import com.pixel.callreminderprototype.domain.model.FeedbackReport
import com.pixel.callreminderprototype.domain.repository.FeedbackRepository
import com.pixel.callreminderprototype.feature.onboarding.PermissionsHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val feedbackRepository: FeedbackRepository,
) : ViewModel() {

    val reports: StateFlow<List<FeedbackReport>> = feedbackRepository.reports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun submitReport(kind: FeedbackKind, subject: String, description: String) {
        viewModelScope.launch {
            feedbackRepository.submitReport(kind, subject, description)
        }
    }
}

@Composable
fun FeedbackIssuesScreen(
    reports: List<FeedbackReport>,
    onBack: () -> Unit,
    onSubmitReport: (FeedbackKind, String, String) -> Unit,
    onToast: (String) -> Unit,
) {
    var activeKind by remember { mutableStateOf<FeedbackKind?>(null) }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val context = LocalContext.current

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            PermissionsHeader(title = "Feedback & Issues", onBack = onBack)
            Spacer(modifier = Modifier.height(10.dp))

            FeedbackCategoryCard(
                icon = Icons.Outlined.Lightbulb,
                title = "Feature request & feedback",
                containerColor = RemindoColors.CardForestGreen,
                borderColor = Color(0xFF2E6343),
                onClick = {
                    subject = ""
                    description = ""
                    activeKind = FeedbackKind.FEATURE_REQUEST
                },
            )

            Spacer(modifier = Modifier.height(18.dp))

            FeedbackCategoryCard(
                icon = Icons.Outlined.ReportProblem,
                title = "Issues",
                containerColor = RemindoColors.CardMaroonBrown,
                borderColor = Color(0xFF6B322E),
                onClick = {
                    subject = ""
                    description = ""
                    activeKind = FeedbackKind.ISSUE
                },
            )

            if (reports.isNotEmpty()) {
                Spacer(modifier = Modifier.height(26.dp))
                Text(
                    text = "Submitted Reports",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = RemindoColors.TanAccent,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reports.forEach { report ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = RemindoColors.UniverseCard,
                            border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = report.kind.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (report.kind == FeedbackKind.ISSUE) Color(0xFFFCA5A5) else RemindoColors.StatusEnabledMint,
                                    )
                                    Text(
                                        text = DateTimeFormatters.formatCardDate(report.createdAt),
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.55f),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(report.subject, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(report.description, fontSize = 13.sp, color = Color.White.copy(alpha = 0.72f))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    activeKind?.let { kind ->
        Dialog(onDismissRequest = { activeKind = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = RemindoColors.UniverseCardElevated,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(20.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = kind.label,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        IconButton(onClick = { activeKind = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = RemindoColors.TanAccent,
                        unfocusedBorderColor = RemindoColors.UniverseDivider,
                        focusedLabelColor = RemindoColors.TanAccent,
                        unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Title") },
                        placeholder = {
                            Text(if (kind == FeedbackKind.ISSUE) "e.g. Price alert delayed" else "e.g. Custom ringtones")
                        },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Details") },
                        placeholder = { Text("Describe your request or issue...") },
                        minLines = 4,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = {
                            if (subject.trim().isEmpty() || description.trim().isEmpty()) {
                                onToast("Please enter both a title and details.")
                            } else {
                                onSubmitReport(kind, subject.trim(), description.trim())
                                onToast("Saved locally. Thank you for helping improve ReminDO!")
                                activeKind = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RemindoColors.TanAccent,
                            contentColor = RemindoColors.TanInk,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Submit", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val cleanSub = subject.trim().ifEmpty { kind.label }
                            val cleanBody = description.trim()
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support@remindo.app")
                                putExtra(Intent.EXTRA_SUBJECT, "[ReminDO] $cleanSub")
                                putExtra(Intent.EXTRA_TEXT, cleanBody)
                            }
                            runCatching { context.startActivity(emailIntent) }
                                .onFailure { onToast("No email app available on this device.") }
                        },
                        border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                    ) {
                        Text("Send via Email App", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackCategoryCard(
    icon: ImageVector,
    title: String,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                modifier = Modifier.size(48.dp),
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
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

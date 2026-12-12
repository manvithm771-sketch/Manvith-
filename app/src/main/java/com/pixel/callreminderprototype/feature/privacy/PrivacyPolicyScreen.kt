package com.pixel.callreminderprototype.feature.privacy

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.RemindoBrandSignature
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.feature.onboarding.PermissionsHeader

@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    onOpenFeedbackIssues: () -> Unit = {},
) {
    val bodyInk = Color(0xFF14110F)

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            PermissionsHeader(title = "Privacy & Policy", onBack = onBack)
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = RemindoColors.PrivacyCoral,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                ) {
                    Text(
                        text = "Remindo is a personal productivity application designed to help users manage reminders, To-do lists, automated reminders, and more...",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "Your privacy matters to us. This Privacy Policy explains what information Remindo uses, how that information is handled, why certain Android permissions are required, and what choices you have regarding your information.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "By using Remindo, you acknowledge the practices described in this Privacy Policy.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )

                    PolicySectionTitle("Location Information", bodyInk)
                    Text(
                        text = "Remindo may access your device's location only when the app starts or when you request detection. Location information is used to identify your district and provide relevant weather information through the Weather Report feature.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "Remindo does not require continuous location access. When Remindo starts, it gets your device's location once; it does not continuously ask for or track your location.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )

                    PolicySectionTitle("Dropbuy", bodyInk)
                    Text(
                        text = "When you use Dropbuy, you may provide product links and target prices for price tracking.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "Product information is stored locally on your device.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )

                    PolicySectionTitle("Data Storage and Security", bodyInk)
                    Text(
                        text = "Remindo is designed to keep application information locally on your device.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "However, no digital storage system can be guaranteed to be completely secure.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = "We do not sell your information because your data is stored locally on your device.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )

                    PolicySectionTitle("External Websites and Services", bodyInk)
                    Text(
                        text = "Remindo may allow you to interact with external websites and services, including shopping websites through Dropbuy, to collect product prices and images.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )

                    PolicySectionTitle("Contact Us", bodyInk)
                    Text(
                        text = "If you have questions, concerns, or requests regarding this Privacy Policy or the handling of your information, please contact us through the official contact details provided within the Remindo application.",
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                    )
                    Text(
                        text = buildAnnotatedString {
                            append("Go to the ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Feature Request & Issues")
                            }
                            append(" page, then tap ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Issues")
                            }
                            append(" or ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Feature request & feedback")
                            }
                            append(" to contact us.")
                        },
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = bodyInk,
                        modifier = Modifier.clickable(onClick = onOpenFeedbackIssues),
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = bodyInk.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Thank you for using",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = bodyInk,
                    )
                    RemindoBrandSignature()
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun PolicySectionTitle(text: String, color: Color) {
    Text(
        text = text,
        fontSize = 17.5.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier.padding(top = 4.dp),
    )
}

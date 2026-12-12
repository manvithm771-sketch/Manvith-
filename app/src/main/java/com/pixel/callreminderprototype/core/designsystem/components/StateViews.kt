package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors

@Composable
fun RemindoLoadingState(
    message: String = "Loading...",
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(24.dp),
    ) {
        CircularProgressIndicator(
            color = if (darkTheme) RemindoColors.TanAccent else RemindoColors.AccentTerracotta,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            fontSize = 14.sp,
            color = if (darkTheme) Color.White.copy(alpha = 0.72f) else RemindoColors.InkMuted,
        )
    }
}

@Composable
fun RemindoEmptyState(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(24.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (darkTheme) RemindoColors.TanAccent.copy(alpha = 0.75f) else RemindoColors.InkMuted,
                modifier = Modifier.size(42.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = if (darkTheme) Color.White else RemindoColors.InkBlack,
            textAlign = TextAlign.Center,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = if (darkTheme) Color.White.copy(alpha = 0.6f) else RemindoColors.InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun RemindoErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    darkTheme: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (darkTheme) RemindoColors.CardMaroonBrown else Color(0xFFFEE2E2),
        border = BorderStroke(
            1.dp,
            if (darkTheme) RemindoColors.StatusMissed.copy(alpha = 0.5f) else RemindoColors.StatusMissed,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = if (darkTheme) Color(0xFFFCA5A5) else RemindoColors.StatusMissed,
                )
                Text(
                    text = message,
                    fontSize = 13.5.sp,
                    color = if (darkTheme) Color.White else RemindoColors.InkBlack,
                )
                if (onRetry != null) {
                    OutlinedButton(
                        onClick = onRetry,
                        border = BorderStroke(
                            1.dp,
                            if (darkTheme) RemindoColors.TanAccent else RemindoColors.StatusMissed,
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (darkTheme) RemindoColors.TanAccent else RemindoColors.StatusMissed,
                        ),
                    ) {
                        Text("Retry", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

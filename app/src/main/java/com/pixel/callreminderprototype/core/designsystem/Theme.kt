package com.pixel.callreminderprototype.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val RemindoLightScheme = lightColorScheme(
    primary = RemindoColors.AccentTerracotta,
    onPrimary = Color.White,
    primaryContainer = RemindoColors.CardWarmCream,
    onPrimaryContainer = RemindoColors.InkEspresso,
    secondary = RemindoColors.ActionOrange,
    onSecondary = Color.White,
    secondaryContainer = RemindoColors.NavPill,
    onSecondaryContainer = RemindoColors.NavBrown,
    tertiary = RemindoColors.MintGreen,
    onTertiary = Color.White,
    background = RemindoColors.PaperCream,
    onBackground = RemindoColors.InkBlack,
    surface = RemindoColors.CardWarmCream,
    onSurface = RemindoColors.InkBlack,
    surfaceVariant = RemindoColors.QuoteBand,
    onSurfaceVariant = RemindoColors.InkMuted,
    outline = RemindoColors.BorderEspresso,
    error = RemindoColors.StatusMissed,
    onError = Color.White,
)

private val RemindoTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
)

@Composable
fun RemindoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RemindoLightScheme,
        typography = RemindoTypography,
        content = content,
    )
}

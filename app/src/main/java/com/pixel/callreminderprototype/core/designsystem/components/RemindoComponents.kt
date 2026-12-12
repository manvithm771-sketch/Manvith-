package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.R
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.domain.model.MotivationQuote
import com.pixel.callreminderprototype.domain.policy.ValidationPolicy
import kotlin.math.roundToInt

enum class MainTab(val label: String) {
    REMINDER("Reminder"),
    AUTOMATION("Automation"),
    TODO("To Do"),
    DROPBUY("Dropbuy"),
    SETTINGS("Settings"),
}

@Composable
fun RemindoWordmark(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = "Remin",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            color = RemindoColors.InkEspresso,
            letterSpacing = (-0.5).sp,
        )
        Text(
            text = "DO",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            color = RemindoColors.AccentTerracotta,
        )
    }
}

@Composable
fun PaperBrushCard(
    index: Int,
    title: String,
    subtitle: String? = null,
    showSerialNumber: Boolean = true,
    enabled: Boolean = true,
    badge: String? = null,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = listOf(
        RemindoColors.CardPaperAlt1,
        RemindoColors.CardPaperAlt2,
        RemindoColors.CardPaperAlt3,
        RemindoColors.CardPaperAlt4,
    )
    val bgTop = palette[index % palette.size]
    val bgBottom = RemindoColors.CardWarmCream
    val alpha = if (enabled) 1f else 0.58f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        if (showSerialNumber) {
            Surface(
                shape = CircleShape,
                color = RemindoColors.CardWarmCream,
                border = BorderStroke(1.75.dp, RemindoColors.BorderEspresso.copy(alpha = alpha)),
                shadowElevation = 2.dp,
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = RemindoColors.NavBrown.copy(alpha = alpha),
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, RemindoColors.BorderEspresso.copy(alpha = alpha)),
            shadowElevation = 3.dp,
            color = Color.Transparent,
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            bgTop.copy(alpha = alpha),
                            bgBottom.copy(alpha = alpha),
                        )
                    )
                )
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                ),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val path = Path().apply {
                        moveTo(size.width * 0.04f, size.height * 0.86f)
                        quadraticTo(
                            size.width * 0.38f,
                            size.height * 0.94f,
                            size.width * 0.72f,
                            size.height * 0.85f,
                        )
                    }
                    drawPath(
                        path = path,
                        color = RemindoColors.BorderEspresso.copy(alpha = 0.08f * alpha),
                        style = Stroke(width = 4f, cap = StrokeCap.Round),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (!badge.isNullOrBlank()) {
                            Text(
                                text = badge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RemindoColors.AccentTerracotta,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemindoColors.InkBlack.copy(alpha = alpha),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = subtitle,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.End,
                            color = RemindoColors.InkBlack.copy(alpha = 0.82f * alpha),
                        )
                    }
                    if (trailingContent != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        trailingContent()
                    }
                }
            }
        }
    }
}

@Composable
fun SwipeActionBar(
    label: String,
    activeLabel: String,
    trackColor: Color = RemindoColors.ActionOrange,
    validateBeforeCommit: () -> Boolean = { true },
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val knobSizeDp = 48.dp
    val padDp = 5.dp

    var rawDragPx by remember { mutableFloatStateOf(0f) }
    var completed by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(trackColor),
    ) {
        val trackWidthPx = with(density) { maxWidth.toPx() }
        val knobSizePx = with(density) { knobSizeDp.toPx() }
        val padPx = with(density) { padDp.toPx() }
        val maxDragPx = (trackWidthPx - knobSizePx - padPx * 2f).coerceAtLeast(1f)
        val progress = (rawDragPx / maxDragPx).coerceIn(0f, 1f)
        val animatedDragPx by animateFloatAsState(
            targetValue = if (completed) maxDragPx else rawDragPx,
            label = "swipe_knob_x",
        )

        Text(
            text = if (completed) activeLabel else label,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(if (completed) 1f else (1f - progress * 1.25f).coerceAtLeast(0.25f)),
        )

        Surface(
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier
                .padding(start = padDp, top = padDp)
                .size(knobSizeDp)
                .offset { IntOffset(animatedDragPx.roundToInt(), 0) }
                .pointerInput(label, completed) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (!completed) {
                                if (rawDragPx >= maxDragPx * 0.80f && validateBeforeCommit()) {
                                    completed = true
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onComplete()
                                } else {
                                    rawDragPx = 0f
                                }
                            }
                        },
                        onDragCancel = {
                            if (!completed) rawDragPx = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            if (!completed) {
                                change.consume()
                                rawDragPx = (rawDragPx + dragAmount).coerceIn(0f, maxDragPx)
                                if (rawDragPx >= maxDragPx * 0.96f) {
                                    if (validateBeforeCommit()) {
                                        completed = true
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onComplete()
                                    } else {
                                        rawDragPx = 0f
                                    }
                                }
                            }
                        },
                    )
                }
                .clickable {
                    if (!completed && validateBeforeCommit()) {
                        completed = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onComplete()
                    }
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (completed) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = label,
                    tint = trackColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun WavyQuoteBanner(
    quote: MotivationQuote,
    onNextQuote: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNextQuote()
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            drawRect(
                color = RemindoColors.QuoteBand,
                topLeft = Offset(0f, size.height * 0.5f),
                size = Size(size.width, size.height * 0.5f),
            )
            val path = Path().apply {
                moveTo(0f, size.height * 0.28f)
                cubicTo(size.width * 0.14f, 0f, size.width * 0.28f, size.height * 0.5f, size.width * 0.45f, size.height * 0.24f)
                cubicTo(size.width * 0.65f, 0f, size.width * 0.82f, size.height * 0.48f, size.width, size.height * 0.22f)
                lineTo(size.width, size.height * 0.78f)
                cubicTo(size.width * 0.8f, size.height * 0.95f, size.width * 0.62f, size.height * 0.58f, size.width * 0.45f, size.height * 0.82f)
                cubicTo(size.width * 0.28f, size.height, size.width * 0.14f, size.height * 0.6f, 0f, size.height * 0.78f)
                close()
            }
            drawPath(path = path, color = RemindoColors.NavBrown)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(RemindoColors.QuoteBand)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Text(
                text = "“${quote.text}”",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                lineHeight = 24.sp,
                color = RemindoColors.InkEspresso,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "— ${quote.author}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = RemindoColors.InkMuted,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            drawRect(
                color = RemindoColors.QuoteBand,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height * 0.5f),
            )
            val path = Path().apply {
                moveTo(0f, size.height * 0.22f)
                cubicTo(size.width * 0.16f, size.height * 0.45f, size.width * 0.34f, 0f, size.width * 0.52f, size.height * 0.26f)
                cubicTo(size.width * 0.7f, size.height * 0.52f, size.width * 0.86f, 0f, size.width, size.height * 0.24f)
                lineTo(size.width, size.height * 0.76f)
                cubicTo(size.width * 0.84f, size.height, size.width * 0.68f, size.height * 0.6f, size.width * 0.5f, size.height * 0.82f)
                cubicTo(size.width * 0.32f, size.height, size.width * 0.16f, size.height * 0.62f, 0f, size.height * 0.78f)
                close()
            }
            drawPath(path = path, color = RemindoColors.NavBrown)
        }
    }
}

@Composable
fun TodoProgressChart(
    completedCount: Int,
    pendingCount: Int,
    missedCount: Int,
    modifier: Modifier = Modifier,
) {
    val total = (completedCount + pendingCount + missedCount).coerceAtLeast(1)
    val completedSweep = 360f * (completedCount.toFloat() / total)
    val pendingSweep = 360f * (pendingCount.toFloat() / total)
    val missedSweep = 360f * (missedCount.toFloat() / total)
    val completionPct = if (completedCount + pendingCount + missedCount == 0) {
        0
    } else {
        ((completedCount * 100f) / total).toInt()
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = RemindoColors.CardWarmCream,
        border = BorderStroke(2.dp, RemindoColors.BorderEspresso),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(96.dp),
            ) {
                Canvas(modifier = Modifier.size(88.dp)) {
                    val strokeWidth = 14.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = RemindoColors.QuoteBand,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (completedCount + pendingCount + missedCount > 0) {
                        var start = -90f
                        if (completedSweep > 0f) {
                            drawArc(
                                color = RemindoColors.StatusCompleted,
                                startAngle = start,
                                sweepAngle = completedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            start += completedSweep
                        }
                        if (pendingSweep > 0f) {
                            drawArc(
                                color = RemindoColors.StatusPending,
                                startAngle = start,
                                sweepAngle = pendingSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                            start += pendingSweep
                        }
                        if (missedSweep > 0f) {
                            drawArc(
                                color = RemindoColors.StatusMissed,
                                startAngle = start,
                                sweepAngle = missedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                            )
                        }
                    }
                }
                Text(
                    text = "$completionPct%",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = RemindoColors.InkEspresso,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                ProgressBarLegendRow("Completed", completedCount, total, RemindoColors.StatusCompleted)
                ProgressBarLegendRow("Pending", pendingCount, total, RemindoColors.StatusPending)
                ProgressBarLegendRow("Missed", missedCount, total, RemindoColors.StatusMissed)
            }
        }
    }
}

@Composable
private fun ProgressBarLegendRow(
    label: String,
    count: Int,
    total: Int,
    color: Color,
) {
    val fraction = (count.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = RemindoColors.InkBlack,
            )
            Text(
                text = "$count",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        ) {
            drawRoundRect(
                color = RemindoColors.QuoteBand,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
            )
            if (fraction > 0f) {
                drawRoundRect(
                    color = color,
                    size = Size(size.width * fraction, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
                )
            }
        }
    }
}

@Composable
fun RemindoBottomNav(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val primaryTabs = listOf(MainTab.REMINDER, MainTab.AUTOMATION, MainTab.TODO, MainTab.DROPBUY)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = RemindoColors.FloatingNavBrown,
            border = BorderStroke(1.dp, RemindoColors.FloatingNavBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .weight(1f)
                .shadow(12.dp, CircleShape),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(4.dp),
            ) {
                primaryTabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val bgColor = if (selected) RemindoColors.TanAccent else Color.Transparent
                    val contentColor = if (selected) RemindoColors.TanInk else RemindoColors.NavMuted
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(bgColor)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            when (tab) {
                                MainTab.REMINDER -> Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.AUTOMATION -> Icon(
                                    painter = painterResource(id = R.drawable.ic_automation_nodes),
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.TODO -> Icon(
                                    imageVector = Icons.Rounded.Checklist,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.DROPBUY -> Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp),
                                )
                                MainTab.SETTINGS -> Unit
                            }
                            Text(
                                text = tab.label,
                                fontSize = 10.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        val settingsSelected = selectedTab == MainTab.SETTINGS
        Surface(
            shape = CircleShape,
            color = if (settingsSelected) RemindoColors.TanAccent else RemindoColors.FloatingNavBrown,
            border = BorderStroke(1.dp, RemindoColors.FloatingNavBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .size(56.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectTab(MainTab.SETTINGS)
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = if (settingsSelected) RemindoColors.TanInk else RemindoColors.NavMuted,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterQuantityPickerSheet(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val quantities = ValidationPolicy.WATER_QUANTITIES
    val initialIdx = remember(initialValue) { ValidationPolicy.findWaterQuantityIndex(initialValue) }
    var selectedIndex by remember { mutableIntStateOf(initialIdx) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (initialIdx - 1).coerceAtLeast(0))
    val haptics = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RemindoColors.PaperCream,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text(
                text = "Water Quantity",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
            Text(
                text = "Choose between 100 mL and 10 L",
                fontSize = 12.5.sp,
                color = RemindoColors.InkMuted,
            )
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RemindoColors.CardWarmCream,
                border = BorderStroke(1.5.dp, RemindoColors.BorderEspresso),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    itemsIndexed(quantities) { idx, qty ->
                        val active = idx == selectedIndex
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (active) RemindoColors.NavBrown else Color.Transparent
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIndex = idx
                                }
                                .padding(vertical = 12.dp),
                        ) {
                            Text(
                                text = qty,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 18.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) RemindoColors.PaperCream else RemindoColors.InkBlack,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel", color = RemindoColors.InkMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm(quantities.getOrElse(selectedIndex) { "250 mL" })
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.NavBrown),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Set Quantity", color = RemindoColors.PaperCream, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialTimePickerBottomSheet(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false,
    )
    LaunchedEffect(state.hour, state.minute) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = RemindoColors.PaperCream,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Select Time",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RemindoColors.InkBlack,
            )
            Spacer(modifier = Modifier.height(16.dp))
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = RemindoColors.CardWarmCream,
                    selectorColor = RemindoColors.AccentTerracotta,
                    containerColor = RemindoColors.PaperCream,
                    timeSelectorSelectedContainerColor = RemindoColors.NavBrown,
                    timeSelectorSelectedContentColor = Color.White,
                    timeSelectorUnselectedContainerColor = RemindoColors.CardWarmCream,
                    timeSelectorUnselectedContentColor = RemindoColors.InkBlack,
                ),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel", color = RemindoColors.InkMuted, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onConfirm(state.hour, state.minute)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.AccentTerracotta),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Set Time", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDatePickerModal(
    initialSelectedDateMillis: Long?,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = initialSelectedDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let(onConfirm)
                    onDismiss()
                }
            ) {
                Text("Select", color = RemindoColors.AccentTerracotta, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = RemindoColors.InkMuted)
            }
        },
    ) {
        DatePicker(state = state)
    }
}

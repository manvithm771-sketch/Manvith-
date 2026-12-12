package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import kotlinx.coroutines.delay
import java.util.Calendar

private val DIGIT_DOTS: Map<Char, List<String>> = mapOf(
    '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
    '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
    '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
    '3' to listOf("01110", "10001", "00001", "00110", "00001", "10001", "01110"),
    '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
    '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
    '6' to listOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"),
    '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
    '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
    '9' to listOf("01110", "10001", "10001", "01111", "00001", "00010", "01100"),
)

@Composable
fun rememberClockTickMillis(): Long {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    return nowMillis
}

@Composable
fun DotMatrixClock(
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hh = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val mm = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    val ss = cal.get(Calendar.SECOND).toString().padStart(2, '0')
    val chars = listOf(hh[0], hh[1], ':', mm[0], mm[1], ':', ss[0], ss[1])

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .semantics { contentDescription = "Current time $hh:$mm:$ss" }
    ) {
        // Virtual coordinate space: 6 digits (5 cols) + 2 colons (2.2 cols) + gaps
        val totalVirtualUnits = 6f * 5f + 2f * 2.2f + 7f * 0.72f
        val step = size.width / (totalVirtualUnits + 1.4f)
        val dotRadius = step * 0.38f
        val digitWidth = 5f * step
        val colonWidth = 2.2f * step
        val gap = step * 0.72f
        val totalHeight = 7f * step
        val startY = (size.height - totalHeight) / 2f
        var cursorX = (size.width - totalVirtualUnits * step) / 2f

        chars.forEach { ch ->
            if (ch == ':') {
                val cx = cursorX + colonWidth / 2f
                drawCircle(
                    color = RemindoColors.AlertRed,
                    radius = dotRadius,
                    center = Offset(cx, startY + 2f * step + step / 2f),
                )
                drawCircle(
                    color = RemindoColors.AlertRed,
                    radius = dotRadius,
                    center = Offset(cx, startY + 4.3f * step + step / 2f),
                )
                cursorX += colonWidth + gap
            } else {
                val grid = DIGIT_DOTS[ch] ?: DIGIT_DOTS['0']!!
                for (row in 0 until 7) {
                    for (col in 0 until 5) {
                        val isLit = grid[row][col] == '1'
                        drawCircle(
                            color = if (isLit) Color(0xFF0E0E0E) else Color(0x140E0E0E),
                            radius = dotRadius,
                            center = Offset(
                                x = cursorX + col * step + step / 2f,
                                y = startY + row * step + step / 2f,
                            ),
                        )
                    }
                }
                cursorX += digitWidth + gap
            }
        }
    }
}

@Composable
fun SoftPillDateDisplay(
    nowMillis: Long,
    modifier: Modifier = Modifier,
) {
    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val day = cal.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
    val month = (cal.get(Calendar.MONTH) + 1).toString().padStart(2, '0')

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC9CBC3),
                        Color(0xFFD8DAD2),
                        Color(0xFFD0D2CA),
                    )
                )
            )
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = "$day / $month",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 1.5.sp,
            color = Color(0xFF383836),
        )
    }
}

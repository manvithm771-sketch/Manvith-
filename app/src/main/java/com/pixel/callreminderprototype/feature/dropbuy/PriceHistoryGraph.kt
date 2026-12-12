package com.pixel.callreminderprototype.feature.dropbuy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import kotlin.math.max
import kotlin.math.min

@Composable
fun PriceHistoryGraph(
    history: List<DropbuyPricePoint>,
    targetPrice: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier,
) {
    val points = history.sortedBy { it.recordedAt }
    val allValues = points.map { it.price } + targetPrice
    val rawMin = allValues.minOrNull() ?: 0.0
    val rawMax = allValues.maxOrNull() ?: 100.0
    val span = max(1.0, (rawMax - rawMin))
    val chartMin = max(0.0, rawMin - span * 0.15)
    val chartMax = rawMax + span * 0.15
    val chartRange = max(1.0, chartMax - chartMin)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = RemindoColors.UniverseCard,
        border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Price History",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "Target ${DateTimeFormatters.formatPrice(targetPrice, currencySymbol)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RemindoColors.StatusEnabledMint,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (points.isEmpty()) {
                Text(
                    text = "No price snapshots recorded yet.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                )
            } else {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "High ${DateTimeFormatters.formatPrice(points.maxOf { it.price }, currencySymbol)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                    Text(
                        text = "Low ${DateTimeFormatters.formatPrice(points.minOf { it.price }, currencySymbol)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                ) {
                    val padH = 12f
                    val padV = 14f
                    val w = (size.width - padH * 2f).coerceAtLeast(1f)
                    val h = (size.height - padV * 2f).coerceAtLeast(1f)

                    fun yFor(price: Double): Float {
                        val norm = ((price - chartMin) / chartRange).toFloat().coerceIn(0f, 1f)
                        return padV + h * (1f - norm)
                    }

                    // Horizontal grid lines
                    for (i in 0..3) {
                        val gy = padV + (h * i / 3f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(padH, gy),
                            end = Offset(padH + w, gy),
                            strokeWidth = 1.5f,
                        )
                    }

                    // Dashed target price line
                    val targetY = yFor(targetPrice)
                    drawLine(
                        color = RemindoColors.StatusEnabledMint.copy(alpha = 0.85f),
                        start = Offset(padH, targetY),
                        end = Offset(padH + w, targetY),
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
                    )

                    val coords = if (points.size == 1) {
                        val y = yFor(points.first().price)
                        listOf(Offset(padH, y), Offset(padH + w, y))
                    } else {
                        points.mapIndexed { idx, pt ->
                            val x = padH + (w * idx / (points.size - 1).toFloat())
                            Offset(x, yFor(pt.price))
                        }
                    }

                    val linePath = Path().apply {
                        coords.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }

                    val areaPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padV + h)
                        lineTo(coords.first().x, padV + h)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                RemindoColors.TanAccent.copy(alpha = 0.34f),
                                RemindoColors.TanAccent.copy(alpha = 0.02f),
                            )
                        ),
                    )

                    drawPath(
                        path = linePath,
                        color = RemindoColors.TanAccent,
                        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )

                    if (points.size == 1) {
                        val center = Offset(padH + w / 2f, yFor(points.first().price))
                        val hitTarget = points.first().price <= targetPrice
                        drawCircle(
                            color = if (hitTarget) RemindoColors.StatusEnabledMint else RemindoColors.TanAccent,
                            radius = 8f,
                            center = center,
                        )
                    } else {
                        coords.forEachIndexed { idx, pt ->
                            val hitTarget = points[min(idx, points.lastIndex)].price <= targetPrice
                            drawCircle(
                                color = RemindoColors.UniverseCard,
                                radius = 9f,
                                center = pt,
                            )
                            drawCircle(
                                color = if (hitTarget) RemindoColors.StatusEnabledMint else RemindoColors.TanAccent,
                                radius = 6f,
                                center = pt,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = DateTimeFormatters.formatCardDate(points.first().recordedAt),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                    )
                    Text(
                        text = DateTimeFormatters.formatCardDate(points.last().recordedAt),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}

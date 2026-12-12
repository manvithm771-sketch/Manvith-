package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import kotlin.random.Random

private data class DustParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusPx: Float,
    val alpha: Float,
    val warmTint: Boolean,
)

@Composable
fun UniverseDustBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val particles = remember {
        val rng = Random(20261211)
        List(260) {
            DustParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusPx = 0.8f + rng.nextFloat() * 1.9f,
                alpha = 0.06f + rng.nextFloat() * 0.24f,
                warmTint = rng.nextFloat() > 0.72f,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        RemindoColors.UniverseBg,
                        Color(0xFF0A0A0D),
                        RemindoColors.UniverseBg,
                    )
                )
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val color = if (p.warmTint) {
                    RemindoColors.TanAccent.copy(alpha = p.alpha * 0.75f)
                } else {
                    Color.White.copy(alpha = p.alpha)
                }
                drawCircle(
                    color = color,
                    radius = p.radiusPx,
                    center = Offset(size.width * p.xFraction, size.height * p.yFraction),
                )
            }
        }
        content()
    }
}

@Composable
fun RemindoBrandSignature(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .width(190.dp)
            .height(64.dp),
    ) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val ink = Color(0xFF14110F)

        // Stylized cursive "R"
        val rPath = Path().apply {
            moveTo(w * 0.08f, h * 0.72f)
            cubicTo(w * 0.05f, h * 0.28f, w * 0.08f, h * 0.14f, w * 0.16f, h * 0.14f)
            cubicTo(w * 0.27f, h * 0.14f, w * 0.29f, h * 0.36f, w * 0.15f, h * 0.45f)
            lineTo(w * 0.28f, h * 0.76f)
        }
        drawPath(rPath, color = ink, style = stroke)

        // Cursive "emindo.." flow + underline flourish
        val flowPath = Path().apply {
            moveTo(w * 0.24f, h * 0.65f)
            cubicTo(w * 0.30f, h * 0.56f, w * 0.33f, h * 0.73f, w * 0.39f, h * 0.66f)
            cubicTo(w * 0.44f, h * 0.56f, w * 0.48f, h * 0.74f, w * 0.53f, h * 0.63f)
            cubicTo(w * 0.57f, h * 0.52f, w * 0.61f, h * 0.74f, w * 0.66f, h * 0.66f)
            lineTo(w * 0.70f, h * 0.44f)
            lineTo(w * 0.71f, h * 0.72f)
            cubicTo(w * 0.77f, h * 0.56f, w * 0.84f, h * 0.72f, w * 0.89f, h * 0.64f)
        }
        drawPath(flowPath, color = ink, style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Signature underline
        val underline = Path().apply {
            moveTo(w * 0.14f, h * 0.86f)
            quadraticTo(w * 0.50f, h * 0.82f, w * 0.90f, h * 0.86f)
        }
        drawPath(underline, color = ink, style = Stroke(width = 4.2f, cap = StrokeCap.Round))

        // Trailing dots ".."
        drawCircle(color = ink, radius = 3.2f, center = Offset(w * 0.93f, h * 0.70f))
        drawCircle(color = ink, radius = 3.2f, center = Offset(w * 0.97f, h * 0.70f))
    }
}

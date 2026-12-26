// SPDX-FileCopyrightText: Copyright 2026 Starfall / Sakura Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

package org.yuzu.yuzu_emu.ui.compose.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.sin

private data class AmbientStar(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val phaseOffset: Float,
    val baseAlpha: Float,
    val tint: Color
)

private data class FallingStar(
    val startXFrac: Float,
    val startYFrac: Float,
    val lengthPx: Float,
    val speedScale: Float,
    val phaseOffset: Float,
    val strokeWidth: Float,
    val headColor: Color,
    val tailColor: Color
)

@Composable
fun StarfallBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val stars = remember {
        val tints = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFBAE6FD),
            Color(0xFFE9D5FF),
            Color(0xFFFBCFE8)
        )
        List(46) { i ->
            val h1 = ((i * 73 + 19) % 997) / 997f
            val h2 = ((i * 151 + 43) % 991) / 991f
            val h3 = ((i * 29 + 7) % 100) / 100f
            AmbientStar(
                xFrac = h1,
                yFrac = h2,
                radius = 1.4f + (i % 3) * 1.15f,
                phaseOffset = h3 * (2f * PI.toFloat()),
                baseAlpha = 0.25f + (i % 4) * 0.14f,
                tint = tints[i % tints.size]
            )
        }
    }

    val meteors = remember {
        listOf(
            FallingStar(0.18f, -0.05f, 190f, 1.0f, 0.05f, 2.6f, Color(0xFFFFFFFF), Color(0xFF7DD3FC)),
            FallingStar(0.52f, -0.10f, 240f, 1.25f, 0.22f, 3.0f, Color(0xFFF8FAFC), Color(0xFFC084FC)),
            FallingStar(0.84f, 0.02f, 160f, 0.90f, 0.39f, 2.2f, Color(0xFFFFFFFF), Color(0xFF93C5FD)),
            FallingStar(0.35f, 0.08f, 210f, 1.10f, 0.56f, 2.4f, Color(0xFFFEF9C3), Color(0xFFF472B6)),
            FallingStar(0.72f, -0.08f, 260f, 1.35f, 0.71f, 3.2f, Color(0xFFFFFFFF), Color(0xFF7DD3FC)),
            FallingStar(0.96f, 0.18f, 175f, 1.05f, 0.84f, 2.1f, Color(0xFFE0F2FE), Color(0xFFA78BFA)),
            FallingStar(0.64f, 0.12f, 220f, 1.18f, 0.93f, 2.7f, Color(0xFFFFFFFF), Color(0xFF38BDF8))
        )
    }

    val transition = rememberInfiniteTransition(label = "starfall_sky")
    val masterPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starfall_phase"
    )
    val twinklePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF040713),
                        Color(0xFF0A1128),
                        Color(0xFF0E1630),
                        Color(0xFF060A18)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Soft aurora blooms behind frosted glass cards
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2A38BDF8), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.82f, h * 0.14f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x24A855F7), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.48f),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.18f, h * 0.48f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1CF472B6), Color.Transparent),
                    center = Offset(w * 0.65f, h * 0.86f),
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = Offset(w * 0.65f, h * 0.86f)
            )

            // Twinkling ambient starfield
            stars.forEach { star ->
                val pulse = 0.55f + 0.45f * sin(twinklePhase + star.phaseOffset)
                drawCircle(
                    color = star.tint.copy(alpha = (star.baseAlpha * pulse).coerceIn(0.08f, 0.92f)),
                    radius = star.radius * (0.85f + 0.25f * pulse),
                    center = Offset(star.xFrac * w, star.yFrac * h)
                )
            }

            // Diagonal falling stars with luminous gradient trails
            val travelX = w * 0.78f
            val travelY = h * 1.15f
            meteors.forEach { m ->
                val cycle = ((masterPhase * m.speedScale) + m.phaseOffset) % 1f
                // Active streak across 78% of cycle for natural cadence
                val window = (cycle / 0.78f).coerceIn(0f, 1f)
                if (cycle <= 0.78f) {
                    val alpha = sin(window * PI.toFloat()).coerceIn(0f, 1f)
                    val headX = (m.startXFrac * w) - (travelX * window)
                    val headY = (m.startYFrac * h) + (travelY * window)
                    val tailX = headX + m.lengthPx * 0.68f
                    val tailY = headY - m.lengthPx * 0.73f

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                m.headColor.copy(alpha = alpha * 0.95f),
                                m.tailColor.copy(alpha = alpha * 0.48f),
                                Color.Transparent
                            ),
                            start = Offset(headX, headY),
                            end = Offset(tailX, tailY)
                        ),
                        start = Offset(headX, headY),
                        end = Offset(tailX, tailY),
                        strokeWidth = m.strokeWidth,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = m.headColor.copy(alpha = alpha * 0.90f),
                        radius = m.strokeWidth * 1.45f,
                        center = Offset(headX, headY)
                    )
                    drawCircle(
                        color = m.tailColor.copy(alpha = alpha * 0.28f),
                        radius = m.strokeWidth * 4.2f,
                        center = Offset(headX, headY)
                    )
                }
            }
        }
        content()
    }
}

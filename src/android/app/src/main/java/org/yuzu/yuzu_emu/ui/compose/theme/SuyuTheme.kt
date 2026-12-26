// SPDX-FileCopyrightText: Copyright 2026 suyu Emulator Project
// SPDX-License-Identifier: GPL-3.0-or-later

package org.yuzu.yuzu_emu.ui.compose.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object SuyuColors {
    val Background = Color(0xFF050814)
    val Surface = Color(0x9C111930)
    val SurfaceHigh = Color(0xB3192442)
    val GlassFillTop = Color(0x2BFFFFFF)
    val GlassFillBottom = Color(0x0DFFFFFF)
    val GlassTint = Color(0x880B1328)
    val GlassBorderTop = Color(0x5CFFFFFF)
    val GlassBorderMid = Color(0x22FFFFFF)
    val GlassBorderBottom = Color(0x3893C5FD)
    val Outline = Color(0x38E2E8F0)
    val Text = Color(0xFFF4F7FF)
    val TextSoft = Color(0xFFD3DCF2)
    val Muted = Color(0xFF9FB0D1)
    val Accent = Color(0xFF7DD3FC)
    val OnAccent = Color(0xFF041C2C)
    val Violet = Color(0xFFC084FC)
    val Heart = Color(0xFFF472B6)
    val CompatPerfect = Color(0xFF6EE7B7)
    val CompatGreat = Color(0xFF7DD3FC)
    val CompatPlayable = Color(0xFFFCD34D)
}

fun Modifier.iosGlassSurface(
    shape: Shape,
    elevated: Boolean = false,
    accentRim: Boolean = false,
    borderWidth: Dp = 1.dp
): Modifier {
    val tint = if (elevated) SuyuColors.SurfaceHigh else SuyuColors.GlassTint
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            if (accentRim) SuyuColors.Accent.copy(alpha = 0.72f) else SuyuColors.GlassBorderTop,
            SuyuColors.GlassBorderMid,
            if (accentRim) SuyuColors.Violet.copy(alpha = 0.45f) else SuyuColors.GlassBorderBottom
        )
    )
    return this
        .clip(shape)
        .background(tint)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    if (elevated) Color(0x33FFFFFF) else SuyuColors.GlassFillTop,
                    SuyuColors.GlassFillBottom
                )
            )
        )
        .border(borderWidth, borderBrush, shape)
}

fun Modifier.iosSpringPress(
    interactionSource: MutableInteractionSource? = null,
    pressedScale: Float = 0.968f
): Modifier = composed {
    val src = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ios_spring_press"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private val SuyuDarkScheme = darkColorScheme(
    primary = SuyuColors.Accent,
    onPrimary = SuyuColors.OnAccent,
    secondary = SuyuColors.Violet,
    background = SuyuColors.Background,
    onBackground = SuyuColors.Text,
    surface = Color(0xFF0E152B),
    onSurface = SuyuColors.Text,
    surfaceVariant = Color(0xFF17223F),
    onSurfaceVariant = SuyuColors.Muted,
    outline = SuyuColors.Outline
)

@Composable
fun SuyuTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SuyuDarkScheme, content = content)
}

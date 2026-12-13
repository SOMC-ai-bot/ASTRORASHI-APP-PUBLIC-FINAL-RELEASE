package com.astronex.app.ui.components.ai

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astronex.app.ui.theme.MysticRoseOrb
import com.astronex.app.ui.theme.MysticRoseOrbDark

/**
 * Exact native Jetpack Compose implementation of components/ai/GlowingOrb.tsx
 * Used as the central elevated AI Astrologer button in BottomNav and AI screens.
 */
@Composable
fun GlowingOrb(
    size: Dp = 56.dp,
    state: String = "idle",
    interactive: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val isThinking = state == "thinking"
    val infiniteTransition = rememberInfiniteTransition(label = "glowing_orb")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (isThinking) 1.08f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isThinking) 900 else 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )

    Box(
        modifier = Modifier
            .size(size * 1.35f)
            .then(
                if (interactive && onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .testTag("glowing_ai_orb"),
        contentAlignment = Alignment.Center
    ) {
        // Outer ambient radial glow
        Canvas(modifier = Modifier.size(size * 1.35f)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFC24E78).copy(alpha = 0.45f),
                        Color(0xFF8B2F55).copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                radius = this.size.minDimension / 2f
            )
        }

        // Main Orb Body: linear-gradient(135deg, #A63867 0%, #681C3D 50%, #171719 100%)
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MysticRoseOrb,
                            MysticRoseOrbDark,
                            Color(0xFF171719)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(200f, 200f)
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Core highlight + Center cosmic sparkle icon
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height

                // Top-left specular highlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.7f),
                            Color(0xFFD8C58A).copy(alpha = 0.3f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.35f, h * 0.32f),
                        radius = w * 0.28f
                    ),
                    radius = w * 0.28f,
                    center = Offset(w * 0.35f, h * 0.32f)
                )

                // 4-point cosmic sparkle icon (viewBox 0 0 24 24 scaled to 0.42 * size)
                val iconBox = w * 0.42f
                val left = (w - iconBox) / 2f
                val top = (h - iconBox) / 2f
                fun ix(x: Float) = left + (x / 24f) * iconBox
                fun iy(y: Float) = top + (y / 24f) * iconBox

                val sparkle = Path().apply {
                    moveTo(ix(12f), iy(3f))
                    lineTo(ix(9.5f), iy(9.5f))
                    lineTo(ix(3f), iy(12f))
                    lineTo(ix(9.5f), iy(14.5f))
                    lineTo(ix(12f), iy(21f))
                    lineTo(ix(14.5f), iy(14.5f))
                    lineTo(ix(21f), iy(12f))
                    lineTo(ix(14.5f), iy(9.5f))
                    close()
                }
                drawPath(
                    path = sparkle,
                    color = Color.White,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

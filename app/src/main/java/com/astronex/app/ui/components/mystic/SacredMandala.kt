package com.astronex.app.ui.components.mystic

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact native Jetpack Compose implementation of components/mystic/SacredMandala.tsx
 * Preserves the exact viewBox 0 0 500 500 violet/lavender sacred geometry from SacredMandala.tsx lines 3310-3476:
 * 1. Clockwise rotating outer wheel (r=238 #C084FC, r=222 dashed #8B5CF6, 24 radial ticks, 8 cardinal lotus nodes)
 * 2. Counter-clockwise rotating octagram star (2 overlapping squares #A855F7 & #C084FC + r=185 ring)
 * 3. Clockwise rotating hexagram (Shiva-Shakti interlocked triangles #C084FC & #E9D5FF + 16 radial rays + r=120 ring)
 * 4. Central Solar Core (r=52 #C084FC ring, r=28 glowing violet/white core, r=10 white bindu, 8-point inner star)
 */
@Composable
fun SacredMandala(
    size: Dp = 320.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sacred_mandala")

    val cwSlow by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 80000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_cw_80s"
    )
    val ccwMedium by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_ccw_60s"
    )
    val cwFast by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 45000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_cw_45s"
    )
    val corePulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mandala_core_pulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .testTag("sacred_mandala"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val scale = this.size.minDimension / 500f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            fun s(v: Float) = v * scale
            fun pt(x: Float, y: Float) = Offset(center.x + (x - 250f) * scale, center.y + (y - 250f) * scale)

            // Ambient radial backdrop glow (violet/lavender per SacredMandala.tsx line 3323)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9333EA).copy(alpha = 0.25f),
                        Color(0xFF7C3AED).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = s(248f)
                ),
                radius = s(248f),
                center = center
            )

            // 1. OUTER ROTATING WHEEL (Clockwise 80s)
            rotate(degrees = cwSlow, pivot = center) {
                drawCircle(
                    color = Color(0xFFC084FC).copy(alpha = 0.4f),
                    radius = s(238f),
                    center = center,
                    style = Stroke(width = s(1.5f))
                )
                drawCircle(
                    color = Color(0xFF8B5CF6).copy(alpha = 0.6f),
                    radius = s(222f),
                    center = center,
                    style = Stroke(
                        width = s(1f),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(s(6f), s(6f)), 0f)
                    )
                )

                // 24 radial ticks along outer perimeter
                for (i in 0 until 24) {
                    val angleRad = (i * 15.0 * Math.PI) / 180.0
                    val x1 = (250.0 + 222.0 * cos(angleRad)).toFloat()
                    val y1 = (250.0 + 222.0 * sin(angleRad)).toFloat()
                    val x2 = (250.0 + 238.0 * cos(angleRad)).toFloat()
                    val y2 = (250.0 + 238.0 * sin(angleRad)).toFloat()
                    drawLine(
                        color = Color(0xFFE9D5FF),
                        start = pt(x1, y1),
                        end = pt(x2, y2),
                        strokeWidth = if (i % 2 == 0) s(2f) else s(1f)
                    )
                }

                // 8 Cardinal Lotus Nodes
                for (i in 0 until 8) {
                    val angleRad = (i * 45.0 * Math.PI) / 180.0
                    val cx = (250.0 + 205.0 * cos(angleRad)).toFloat()
                    val cy = (250.0 + 205.0 * sin(angleRad)).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFE9D5FF) else Color(0xFFC084FC),
                        radius = s(5f),
                        center = pt(cx, cy)
                    )
                }
            }

            // 2. COUNTER-ROTATING SACRED OCTAGRAM STAR (Counter-clockwise 60s)
            rotate(degrees = ccwMedium, pivot = center) {
                drawCircle(
                    color = Color(0xFFA855F7).copy(alpha = 0.5f),
                    radius = s(185f),
                    center = center,
                    style = Stroke(width = s(1.5f))
                )

                // Square 1 (x=119.2, y=119.2, w=261.6, h=261.6)
                drawRect(
                    color = Color(0xFFA855F7).copy(alpha = 0.7f),
                    topLeft = pt(119.2f, 119.2f),
                    size = Size(s(261.6f), s(261.6f)),
                    style = Stroke(width = s(1.5f))
                )

                // Square 2 (Rotated 45 deg)
                rotate(degrees = 45f, pivot = center) {
                    drawRect(
                        color = Color(0xFFC084FC).copy(alpha = 0.7f),
                        topLeft = pt(119.2f, 119.2f),
                        size = Size(s(261.6f), s(261.6f)),
                        style = Stroke(width = s(1.5f))
                    )
                }
            }

            // 3. INNER ROTATING HEXAGRAM / SHIVA-SHAKTI TRIANGLES (Clockwise 45s)
            rotate(degrees = cwFast, pivot = center) {
                drawCircle(
                    color = Color(0xFFD8B4FE).copy(alpha = 0.6f),
                    radius = s(120f),
                    center = center,
                    style = Stroke(
                        width = s(1.2f),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(s(4f), s(4f)), 0f)
                    )
                )

                // Upward Triangle: 250,130 353.9,310 146.1,310
                val upTri = Path().apply {
                    moveTo(pt(250f, 130f).x, pt(250f, 130f).y)
                    lineTo(pt(353.9f, 310f).x, pt(353.9f, 310f).y)
                    lineTo(pt(146.1f, 310f).x, pt(146.1f, 310f).y)
                    close()
                }
                drawPath(
                    path = upTri,
                    color = Color(0xFFC084FC).copy(alpha = 0.85f),
                    style = Stroke(width = s(1.8f))
                )

                // Downward Triangle: 250,370 353.9,190 146.1,190
                val downTri = Path().apply {
                    moveTo(pt(250f, 370f).x, pt(250f, 370f).y)
                    lineTo(pt(353.9f, 190f).x, pt(353.9f, 190f).y)
                    lineTo(pt(146.1f, 190f).x, pt(146.1f, 190f).y)
                    close()
                }
                drawPath(
                    path = downTri,
                    color = Color(0xFFE9D5FF).copy(alpha = 0.85f),
                    style = Stroke(width = s(1.8f))
                )

                // 16 Fine Radial Rays from Center
                for (i in 0 until 16) {
                    val angleRad = (i * 22.5 * Math.PI) / 180.0
                    val x1 = (250.0 + 48.0 * cos(angleRad)).toFloat()
                    val y1 = (250.0 + 48.0 * sin(angleRad)).toFloat()
                    val x2 = (250.0 + 115.0 * cos(angleRad)).toFloat()
                    val y2 = (250.0 + 115.0 * sin(angleRad)).toFloat()
                    drawLine(
                        color = Color(0xFFC084FC).copy(alpha = 0.55f),
                        start = pt(x1, y1),
                        end = pt(x2, y2),
                        strokeWidth = s(1f)
                    )
                }
            }

            // 4. CENTRAL SOLAR CORE
            drawCircle(
                color = Color(0xFFC084FC),
                radius = s(52f),
                center = center,
                style = Stroke(width = s(2f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        Color(0xFFC084FC),
                        Color(0xFF9333EA).copy(alpha = 0.25f)
                    ),
                    center = center,
                    radius = s(32f * corePulse)
                ),
                radius = s(28f * corePulse),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = s(10f * corePulse),
                center = center
            )

            // 8-point inner star around core: 250,210 258,242 290,250 258,258 250,290 242,258 210,250 242,242
            val coreStar = Path().apply {
                val starPts = listOf(
                    250f to 210f, 258f to 242f, 290f to 250f, 258f to 258f,
                    250f to 290f, 242f to 258f, 210f to 250f, 242f to 242f
                )
                starPts.forEachIndexed { idx, (px, py) ->
                    val p = pt(px, py)
                    if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            drawPath(
                path = coreStar,
                color = Color.White.copy(alpha = 0.95f)
            )
        }
    }
}

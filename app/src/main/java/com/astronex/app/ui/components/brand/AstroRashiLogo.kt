package com.astronex.app.ui.components.brand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ui.theme.*

enum class LogoSize(
    val iconSize: Dp,
    val svgSize: Dp,
    val fontSize: TextUnit,
    val subSize: TextUnit,
    val gap: Dp
) {
    XS(30.dp, 19.dp, 15.sp, 8.sp, 6.dp),
    SM(34.dp, 22.dp, 18.sp, 9.sp, 8.dp),
    MD(42.dp, 26.dp, 20.sp, 10.sp, 10.dp),
    LG(52.dp, 32.dp, 26.sp, 12.sp, 14.dp),
    XL(72.dp, 46.dp, 32.sp, 16.sp, 14.dp)
}

/**
 * Exact native Jetpack Compose implementation of components/brand/AstroRashiLogo.tsx
 * Preserves the exact viewBox 0 0 100 100 geometry, #101722 container, #11A8EB border,
 * orbital dashed circle, 4 cardinal nodes, Ashtakoot diamond, secondary square, crosshairs,
 * and center bindu.
 */
@Composable
fun AstroRashiLogo(
    modifier: Modifier = Modifier,
    size: LogoSize = LogoSize.MD,
    showText: Boolean = true,
    showSubtitle: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .testTag("astrorashi_logo"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(size.gap)
    ) {
        // Matte Blue & Black Geometric Emblem (#101722 box with 1.5dp #11A8EB border)
        Box(
            modifier = Modifier
                .size(size.iconSize)
                .clip(RoundedCornerShape(8.dp))
                .background(AstroSurface)
                .border(1.5.dp, AstroPrimary, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(size.svgSize)) {
                val scaleX = this.size.width / 100f
                val scaleY = this.size.height / 100f
                fun sx(x: Float) = x * scaleX
                fun sy(y: Float) = y * scaleY
                val s = minOf(scaleX, scaleY)

                // 1. Orbital Circle: cx="50" cy="50" r="44" stroke="#41454D" strokeWidth="2.5" strokeDasharray="4 3"
                drawCircle(
                    color = AstroBorder,
                    radius = 44f * s,
                    center = Offset(sx(50f), sy(50f)),
                    style = Stroke(
                        width = 2.5f * s,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 3f * s), 0f)
                    )
                )

                // 2. 4 Cardinal Nodes: (50,6), (94,50), (50,94), (6,50) r="3.5" fill="#11A8EB"
                val cardinalNodes = listOf(
                    Offset(sx(50f), sy(6f)),
                    Offset(sx(94f), sy(50f)),
                    Offset(sx(50f), sy(94f)),
                    Offset(sx(6f), sy(50f))
                )
                cardinalNodes.forEach { pt ->
                    drawCircle(
                        color = AstroPrimary,
                        radius = 3.5f * s,
                        center = pt
                    )
                }

                // 3. Ashtakoot Diamond Star: points="50,14 86,50 50,86 14,50" stroke="#11A8EB" strokeWidth="2.8"
                val diamondPath = Path().apply {
                    moveTo(sx(50f), sy(14f))
                    lineTo(sx(86f), sy(50f))
                    lineTo(sx(50f), sy(86f))
                    lineTo(sx(14f), sy(50f))
                    close()
                }
                drawPath(
                    path = diamondPath,
                    color = AstroPrimary,
                    style = Stroke(width = 2.8f * s)
                )

                // 4. Secondary Square: points="25,25 75,25 75,75 25,75" stroke="#FFFFFF" strokeWidth="1.8" opacity="0.8"
                val squarePath = Path().apply {
                    moveTo(sx(25f), sy(25f))
                    lineTo(sx(75f), sy(25f))
                    lineTo(sx(75f), sy(75f))
                    lineTo(sx(25f), sy(75f))
                    close()
                }
                drawPath(
                    path = squarePath,
                    color = Color.White.copy(alpha = 0.8f),
                    style = Stroke(width = 1.8f * s)
                )

                // 5. Cross Axis: (50,18)->(50,82) and (18,50)->(82,50) stroke="#41454D" strokeWidth="1.5"
                drawLine(
                    color = AstroBorder,
                    start = Offset(sx(50f), sy(18f)),
                    end = Offset(sx(50f), sy(82f)),
                    strokeWidth = 1.5f * s
                )
                drawLine(
                    color = AstroBorder,
                    start = Offset(sx(18f), sy(50f)),
                    end = Offset(sx(82f), sy(50f)),
                    strokeWidth = 1.5f * s
                )

                // 6. Center Bindu: r="6" fill="#11A8EB", r="2.5" fill="#FFFFFF"
                drawCircle(
                    color = AstroPrimary,
                    radius = 6f * s,
                    center = Offset(sx(50f), sy(50f))
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5f * s,
                    center = Offset(sx(50f), sy(50f))
                )
            }
        }

        if (showText) {
            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = AstroTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontInter
                            )
                        ) {
                            append("Astro")
                        }
                        withStyle(
                            SpanStyle(
                                color = AstroPrimary,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontInter
                            )
                        ) {
                            append(" Rashi")
                        }
                    },
                    fontSize = size.fontSize,
                    lineHeight = size.fontSize * 1.15f,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )

                if (showSubtitle) {
                    Text(
                        text = "VEDIC COSMIC INTELLIGENCE",
                        color = AstroTextSecondary,
                        fontSize = size.subSize,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontInter,
                        letterSpacing = 0.7.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

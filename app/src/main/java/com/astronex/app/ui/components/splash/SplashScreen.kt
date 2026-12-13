package com.astronex.app.ui.components.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ui.components.brand.AstroRashiLogo
import com.astronex.app.ui.components.brand.LogoSize
import com.astronex.app.ui.theme.AstroSplashBg
import com.astronex.app.ui.theme.FontSans
import kotlinx.coroutines.delay

/**
 * Exact native Jetpack Compose implementation of components/splash/SplashScreen.tsx
 * Features:
 * - #06070E background with radial orange/violet glow
 * - Top-right "Skip" pill button
 * - Centered AstroRashiLogo(size = LogoSize.XL)
 * - 3 pulsing dots (#F97316, #FDE047, #C084FC)
 * - "Aligning Vedic Ephemeris..." caption
 * - Bottom "Tap anywhere to enter application" hint
 * - 1200ms fade-out / 1400ms auto-advance timer + tap-anywhere dismiss
 */
@Composable
fun SplashScreen(
    onFinish: () -> Unit
) {
    var fadingOut by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (fadingOut) 0f else 1f,
        animationSpec = tween(durationMillis = 300),
        label = "splash_fade"
    )

    LaunchedEffect(Unit) {
        delay(1200L)
        fadingOut = true
        delay(200L)
        onFinish()
    }

    val handleManualSkip = {
        if (!fadingOut) {
            fadingOut = true
            onFinish()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_dots")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AstroSplashBg)
            .alpha(alphaAnim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = handleManualSkip
            )
            .testTag("splash_screen")
    ) {
        // Subtle radial glow behind logo (width 360dp, height 360dp)
        Canvas(
            modifier = Modifier
                .size(360.dp)
                .align(Alignment.Center)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF97316).copy(alpha = 0.25f),
                        Color(0xFF7C3AED).copy(alpha = 0.15f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension / 2f
            )
        }

        // Top-right Skip button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 16.dp, end = 20.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
                .clickable(onClick = handleManualSkip)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = "Skip",
                color = Color(0xFFE2E8F0),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontSans
            )
        }

        // Center Brand Logo + Pulsing Dots + Status Text
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AstroRashiLogo(size = LogoSize.XL)

            Spacer(modifier = Modifier.height(36.dp))

            // 3 pulsing dots (#F97316, #FDE047, #C084FC)
            val dotColors = listOf(
                Color(0xFFF97316),
                Color(0xFFFDE047),
                Color(0xFFC084FC)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dotColors.forEachIndexed { index, dotColor ->
                    val dotScale by infiniteTransition.animateFloat(
                        initialValue = 0.8f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 180, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_scale_$index"
                    )
                    val dotAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.35f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 180, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_alpha_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(dotScale)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "ALIGNING VEDIC EPHEMERIS...",
                fontSize = 12.sp,
                color = Color(0xFFE2E8F0).copy(alpha = 0.65f),
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontSans
            )
        }

        // Bottom tap hint
        Text(
            text = "TAP ANYWHERE TO ENTER APPLICATION",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8).copy(alpha = 0.5f),
            letterSpacing = 0.9.sp,
            fontFamily = FontSans,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        )
    }
}

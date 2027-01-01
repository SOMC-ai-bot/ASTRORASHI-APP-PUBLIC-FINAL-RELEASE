package com.astronex.app.ui.components.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroTextSecondary
import com.astronex.app.ui.theme.FontSerif

private val AuthOrange = Color(0xFFF97316)
private val AuthOrangeDark = Color(0xFFEA580C)
private val AuthCardBg = Color(0xFF0E1017)

/**
 * Shown to guest / anonymous users in place of all detailed Birth Chart interpretations
 * and Vedic analysis content. No restricted text is rendered behind or inside this card.
 */
@Composable
fun BirthChartInterpretationAuthPrompt(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF14111E), AuthCardBg)
                )
            )
            .border(1.5.dp, AuthOrange.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(22.dp)
            .testTag("birth_chart_interpretation_auth_prompt"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(AuthOrange.copy(alpha = 0.16f))
                .border(1.dp, AuthOrange.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked interpretation",
                tint = AuthOrange,
                modifier = Modifier.size(26.dp)
            )
        }

        Text(
            text = "Unlock Your Complete Birth Chart Interpretation",
            color = Color.White,
            fontSize = 20.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontSerif,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Discover what your birth chart says about your personality, career, relationships, finances, and important life themes. Sign in or create your free account to access your personalized astrology interpretation.",
            color = AstroTextSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackButtons = maxWidth < 460.dp || fontScale > 1.15f
            if (stackButtons) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(AuthOrange, AuthOrangeDark)))
                            .clickable(onClick = onSignIn)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("birth_chart_auth_sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign In",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1E2D))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onCreateAccount)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("birth_chart_auth_create_account_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Create Free Account",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(AuthOrange, AuthOrangeDark)))
                            .clickable(onClick = onSignIn)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("birth_chart_auth_sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign In",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1E2D))
                            .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onCreateAccount)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("birth_chart_auth_create_account_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Create Free Account",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Text(
            text = "Included free with every registered account — no subscription required.",
            color = AstroPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Shown to guest / anonymous users in place of the Birth Chart PDF download and share actions.
 */
@Composable
fun BirthChartPdfAuthPrompt(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AuthCardBg)
            .border(1.5.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("birth_chart_pdf_auth_prompt"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AstroPrimary.copy(alpha = 0.16f))
                    .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Birth Chart PDF locked",
                    tint = AstroPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = "Sign in to unlock your Birth Chart PDF.",
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(listOf(AuthOrange, AuthOrangeDark))
                    )
                    .clickable(onClick = onSignIn)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("birth_chart_pdf_sign_in_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign In",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1E2D))
                    .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onCreateAccount)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("birth_chart_pdf_create_account_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    contentDescription = null,
                    tint = AstroPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Create Free Account",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Shown to guest / anonymous users in place of all astrological reports, deep insights,
 * report previews, expandable cards, and PDF/DOC exports.
 */
@Composable
fun LockedInsightsAuthPrompt(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Unlock Your Astrological Insights",
    description: String = "Create your free AstroRashi account or sign in to explore your personalized astrology reports, detailed analysis, and deeper insights."
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF14111E), AuthCardBg)
                )
            )
            .border(1.5.dp, AuthOrange.copy(alpha = 0.48f), RoundedCornerShape(20.dp))
            .padding(22.dp)
            .testTag("locked_insights_auth_prompt"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AuthOrange.copy(alpha = 0.16f))
                .border(1.dp, AuthOrange.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Locked astrological insights",
                tint = AuthOrange,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontSerif,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            color = AstroTextSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.horizontalGradient(listOf(AuthOrange, AuthOrangeDark)))
                    .clickable(onClick = onSignIn)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("locked_insights_sign_in_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign In",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1E2D))
                    .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onCreateAccount)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("locked_insights_create_account_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create Free Account",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


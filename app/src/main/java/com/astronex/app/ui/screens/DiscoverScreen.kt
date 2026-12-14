package com.astronex.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.astronex.app.ads.InlineAdaptiveBanner
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.data.SeedData
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.MysticUiTranslations
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NatalChart
import com.astronex.app.model.NavTab
import com.astronex.app.model.UserProfile
import com.astronex.app.ui.components.charts.AnimatedKundliChart
import com.astronex.app.ui.components.layout.CompanyFooter
import com.astronex.app.ui.components.mystic.MoonPhasesRibbon
import com.astronex.app.ui.components.mystic.MysticCircles
import com.astronex.app.ui.components.mystic.SacredMandala
import com.astronex.app.ui.components.mystic.TestimonialsSection
import com.astronex.app.ui.components.mystic.ZodiacWheelCards
import com.astronex.app.ui.theme.AstroBorder
import com.astronex.app.ui.theme.AstroCard
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.AstroSurface
import com.astronex.app.ui.theme.FontDisplay
import com.astronex.app.ui.theme.FontSans
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    user: UserProfile,
    isAuthenticated: Boolean,
    isAuthHydrated: Boolean,
    activeProfile: BirthProfile,
    natalChart: NatalChart,
    onAskAI: (String) -> Unit,
    onNavigateTab: (NavTab) -> Unit,
    onOpenAuth: () -> Unit,
    t: (String) -> String,
    modifier: Modifier = Modifier
) {
    val language = LocalAppLanguage.current
    val firstName = user.name.trim().split(" ").firstOrNull()
    var timeInfo by remember(firstName, isAuthenticated, language) {
        mutableStateOf(SeedData.getRealTimeGreeting(if (isAuthenticated) firstName else null, language))
    }

    LaunchedEffect(firstName, isAuthenticated, language) {
        while (true) {
            timeInfo = SeedData.getRealTimeGreeting(if (isAuthenticated) firstName else null, language)
            delay(30_000L)
        }
    }

    val sun = remember(natalChart) { natalChart.planets.find { it.name.equals("Sun", ignoreCase = true) } }
    val moon = remember(natalChart) { natalChart.planets.find { it.name.equals("Moon", ignoreCase = true) } }
    val asc = natalChart.ascendant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("discover_screen"),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. Centered Classical Hero Section (Directly on Dark Background per DiscoverScreen.tsx & Reference Screenshot)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = t("home.welcome_to"),
                color = Color(0xFFC084FC),
                fontSize = 12.sp,
                fontFamily = FontSans,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.4.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = t("home.hero_title"),
                color = Color.White,
                fontSize = 30.sp,
                fontFamily = FontDisplay,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Date Badge + Greeting
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = AstroSurface,
                    border = BorderStroke(1.dp, AstroPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AstroPrimary)
                        )
                        Text(
                            text = timeInfo.formattedDate,
                            color = AstroPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontSans,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "${timeInfo.fullGreeting} • ${timeInfo.timeString} (${MysticUiTranslations.periodLabel(timeInfo.periodLabel, language)})",
                    color = Color(0xFFE4DCF9),
                    fontSize = 12.sp,
                    fontFamily = FontSans,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = t("home.hero_desc"),
                color = Color(0xFFA79BBF),
                fontSize = 14.sp,
                fontFamily = FontSans,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Hero Buttons
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isAuthHydrated && !isAuthenticated) {
                    Box(
                        modifier = Modifier
                            .testTag("hero_sign_in_button")
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFF97316), Color(0xFFEA580C))
                                )
                            )
                            .border(1.5.dp, Color(0xFFFB923C), RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenAuth)
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = t("common.sign_in_register"),
                                color = Color.White,
                                fontSize = 14.sp,
                                fontFamily = FontSans,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // .btn-mystic-outline -> 6dp radius, 1dp #41454D border, white text
                OutlinedButton(
                    onClick = { onNavigateTab(NavTab.AI) },
                    modifier = Modifier.testTag("hero_consult_button"),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, AstroBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                        containerColor = Color.Transparent
                    )
                ) {
                    Text(
                        text = t("home.consult_astrologers"),
                        fontSize = 13.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // .btn-mystic-primary -> 6dp radius, solid #11A8EB bg, white text
                Button(
                    onClick = { onNavigateTab(NavTab.CHARTS) },
                    modifier = Modifier.testTag("hero_explore_chart_button"),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstroPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = t("home.explore_birth_chart"),
                        fontSize = 13.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 2. Rotating Sacred Mandala + Pitch Section
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        SacredMandala(size = 280.dp)
                    }
                    Box(modifier = Modifier.weight(1.1f)) {
                        MandalaPitchContent(
                            sunSign = sun?.sign ?: "Leo",
                            moonSign = moon?.sign ?: "Leo",
                            ascSign = asc.sign,
                            onLearnMore = { onNavigateTab(NavTab.AI) },
                            isCentered = false
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    SacredMandala(size = 265.dp)
                    MandalaPitchContent(
                        sunSign = sun?.sign ?: "Leo",
                        moonSign = moon?.sign ?: "Leo",
                        ascSign = asc.sign,
                        onLearnMore = { onNavigateTab(NavTab.AI) },
                        isCentered = true
                    )
                }
            }
        }

        // 3. Real-Time Moon Phases Ribbon
        MoonPhasesRibbon()

        // 4. Interactive Real-Time Animated Kundli Section
        AnimatedKundliChart(
            natalChart = natalChart,
            activeProfile = activeProfile,
            userName = if (isAuthenticated) user.name else "",
            onAskAI = onAskAI
        )

        // 5. Core Feature Portals (Tools / Life Reports / Vedic Panchang)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FeaturePortalCard(
                title = t("nav.tools"),
                badgeText = MysticUiTranslations.badgeToolsCount(language),
                description = t("tools.subtitle"),
                ctaLabel = t("tools.calculate"),
                accentColor = Color(0xFFC084FC),
                icon = Icons.Default.Build,
                onClick = { onNavigateTab(NavTab.TOOLS) },
                testTag = "portal_tools_card"
            )

            FeaturePortalCard(
                title = t("nav.reports"),
                badgeText = MysticUiTranslations.badgeReportsCount(language),
                description = t("reports.subtitle"),
                ctaLabel = t("reports.generate_view"),
                accentColor = Color(0xFFC084FC),
                icon = Icons.Default.Description,
                onClick = { onNavigateTab(NavTab.REPORTS) },
                testTag = "portal_reports_card"
            )

            FeaturePortalCard(
                title = t("nav.panchang"),
                badgeText = t("nav.panchang"),
                description = t("panchang.complete_daily"),
                ctaLabel = t("panchang.title"),
                accentColor = Color(0xFFF97316),
                icon = Icons.Default.CalendarMonth,
                onClick = { onNavigateTab(NavTab.PANCHANG) },
                testTag = "portal_panchang_card"
            )
        }

        // 6. Choose Your Zodiac Sign Grid (12 Interactive Cards)
        ZodiacWheelCards(
            onAskAI = onAskAI,
            onOpenChart = { _ -> onNavigateTab(NavTab.CHARTS) }
        )

        // 7. Two Mystic Circles (Become A Member + Kundli Matching)
        MysticCircles(
            user = user,
            onOpenMembership = { onNavigateTab(NavTab.SUBSCRIPTION) },
            onOpenMatching = { onNavigateTab(NavTab.MATCHING) }
        )

        // 8. Testimonials Section (6 Verbatim Reviews)
        TestimonialsSection()

        // 9. Inline AdMob Banner (screen-eligibility & Ad-Free gated)
        InlineAdaptiveBanner(
            isAdFreeOrPremium = user.isAdFree || user.isPremium,
            screenId = "discover",
            testTag = "discover_ad_banner"
        )

        // 10. Company Footer
        CompanyFooter(onTabChange = onNavigateTab)
    }
}

@Composable
private fun MandalaPitchContent(
    sunSign: String,
    moonSign: String,
    ascSign: String,
    onLearnMore: () -> Unit,
    isCentered: Boolean
) {
    val language = LocalAppLanguage.current
    val locSunSign = LocaleUtils.translateSign(sunSign, language)
    val locMoonSign = LocaleUtils.translateSign(moonSign, language)
    val locAscSign = LocaleUtils.translateSign(ascSign, language)
    val ascPrefix = if (language == LanguageCode.EN) "AC " else "${LocaleUtils.translatePlanet("Ascendant", language)} "

    Column(
        horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(
            text = MysticUiTranslations.mandalaPitchBadge(language),
            color = Color(0xFFC084FC),
            fontSize = 11.sp,
            fontFamily = FontSans,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = MysticUiTranslations.mandalaPitchTitle(language),
            color = Color.White,
            fontSize = 24.sp,
            fontFamily = FontDisplay,
            fontWeight = FontWeight.Bold,
            lineHeight = 32.sp,
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = MysticUiTranslations.mandalaPitchDesc(language),
            color = Color(0xFFA79BBF),
            fontSize = 14.sp,
            fontFamily = FontSans,
            lineHeight = 22.sp,
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start
        )

        Spacer(modifier = Modifier.height(20.dp))

        // .btn-mystic-primary -> solid #11A8EB cyan button, 6dp radius
        Button(
            onClick = onLearnMore,
            modifier = Modifier.testTag("discover_learn_more_button"),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AstroPrimary,
                contentColor = Color.White
            )
        ) {
            Text(
                text = MysticUiTranslations.learnMore(language),
                fontSize = 13.sp,
                fontFamily = FontSans,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Sun / Moon / Ascendant Triad Capsule
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF140C23),
            border = BorderStroke(1.dp, Color(0x33A855F7))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "☀️", fontSize = 13.sp)
                    Text(
                        text = locSunSign,
                        color = Color(0xFFFBBF24),
                        fontSize = 12.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color(0x33A855F7))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🌙", fontSize = 13.sp)
                    Text(
                        text = locMoonSign,
                        color = Color(0xFF38BDF8),
                        fontSize = 12.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color(0x33A855F7))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🧭", fontSize = 13.sp)
                    Text(
                        text = "$ascPrefix$locAscSign",
                        color = Color(0xFF10B981),
                        fontSize = 12.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturePortalCard(
    title: String,
    badgeText: String,
    description: String,
    ctaLabel: String,
    accentColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = AstroCard,
        border = BorderStroke(1.dp, AstroBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Badge (variant="orange" -> #101722 bg, #11A8EB border & text)
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = AstroSurface,
                    border = BorderStroke(1.dp, AstroPrimary)
                ) {
                    Text(
                        text = badgeText,
                        color = AstroPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontSans,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontFamily = FontDisplay,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                color = Color(0xFFA79BBF),
                fontSize = 12.sp,
                fontFamily = FontSans,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = ctaLabel,
                    color = accentColor,
                    fontSize = 12.sp,
                    fontFamily = FontSans,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

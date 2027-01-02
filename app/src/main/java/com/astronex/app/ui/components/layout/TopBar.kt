package com.astronex.app.ui.components.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.astronex.app.data.SeedData
import com.astronex.app.i18n.localizedMessage
import com.astronex.app.i18n.localizedTime
import com.astronex.app.i18n.localizedTitle
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.NavTab
import com.astronex.app.model.UserProfile
import com.astronex.app.ui.components.brand.AstroRashiLogo
import com.astronex.app.ui.components.brand.LogoSize
import com.astronex.app.ui.theme.*

data class NavMenuItem(
    val id: NavTab,
    val label: String,
    val icon: ImageVector,
    val highlight: Boolean = false
)

/**
 * Exact native Jetpack Compose implementation of components/layout/TopBar.tsx
 * Features:
 * - Matte black #050608 header with 1.dp #41454D bottom border
 * - Left: AstroRashiLogo with subtitle "VEDIC COSMIC INTELLIGENCE" always visible
 * - Center (Desktop > 1100.dp): Horizontal navigation pill links
 * - Right: Compact 15-Language Pill (🌐 EN), Pill Sign In Button (#11A8EB, 20.dp radius) or Profile Pill (Arya ⌄),
 *   and Hamburger Menu Trigger (36x36.dp rounded square with rgba(249,115,22,0.1) bg and #11A8EB icon).
 */
@Composable
fun TopBar(
    activeTab: NavTab,
    onTabChange: (NavTab) -> Unit,
    language: LanguageCode,
    onLanguageChange: (LanguageCode) -> Unit,
    isAuthenticated: Boolean,
    isAuthHydrated: Boolean,
    user: UserProfile,
    onOpenAuth: () -> Unit,
    onLogout: () -> Unit,
    t: (String) -> String
) {
    var showLangMenu by remember { mutableStateOf(false) }
    var showProfileMenu by remember { mutableStateOf(false) }
    var showMobileDrawer by remember { mutableStateOf(false) }
    var showNotificationsModal by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(SeedData.SAMPLE_NOTIFICATIONS) }
    val unreadNotificationsCount = notifications.count { !it.isRead }

    // Desktop nav items: Home for guests + Dashboard always accessible (auth-gated for guests)
    val navItems = remember(isAuthenticated, language) {
        buildList {
            if (!isAuthenticated) {
                add(NavMenuItem(NavTab.HOME, t("nav.home"), Icons.Default.Home))
            }
            add(NavMenuItem(NavTab.DASHBOARD, t("nav.dashboard"), Icons.Default.Dashboard))
            add(NavMenuItem(NavTab.CHARTS, t("nav.charts"), Icons.Default.PieChart))
            add(NavMenuItem(NavTab.MATCHING, t("nav.matching"), Icons.Default.Favorite))
            add(NavMenuItem(NavTab.PANCHANG, t("nav.panchang"), Icons.Default.CalendarMonth))
            add(NavMenuItem(NavTab.TOOLS, t("nav.tools"), Icons.Default.Calculate))
            add(NavMenuItem(NavTab.REPORTS, t("nav.reports"), Icons.Default.Description))
            add(NavMenuItem(NavTab.AI, t("nav.ai"), Icons.Default.AutoAwesome))
            add(NavMenuItem(NavTab.CONSULTANTS, t("nav.consultants"), Icons.Default.Forum, highlight = true))
            add(NavMenuItem(NavTab.SUBSCRIPTION, t("nav.subscription"), Icons.Default.WorkspacePremium))
            add(NavMenuItem(NavTab.PROFILE, t("nav.profile"), Icons.Default.Person))
        }
    }

    // Mobile drawer nav items
    val mobileNavItems = remember(isAuthenticated, language) {
        buildList {
            if (!isAuthenticated) {
                add(NavMenuItem(NavTab.HOME, t("nav.home"), Icons.Default.Home))
            }
            add(NavMenuItem(NavTab.DASHBOARD, t("nav.dashboard"), Icons.Default.Dashboard))
            add(NavMenuItem(NavTab.CHARTS, t("nav.charts"), Icons.Default.PieChart))
            add(NavMenuItem(NavTab.MATCHING, t("nav.matching"), Icons.Default.Favorite))
            add(NavMenuItem(NavTab.PANCHANG, t("nav.panchang"), Icons.Default.CalendarMonth))
            add(NavMenuItem(NavTab.TOOLS, t("nav.tools"), Icons.Default.Calculate))
            add(NavMenuItem(NavTab.REPORTS, t("nav.reports"), Icons.Default.Description))
            add(NavMenuItem(NavTab.AI, t("nav.ai"), Icons.Default.AutoAwesome))
            add(NavMenuItem(NavTab.CONSULTANTS, t("nav.consultants"), Icons.Default.Forum, highlight = true))
            add(NavMenuItem(NavTab.SUBSCRIPTION, t("nav.subscription"), Icons.Default.WorkspacePremium))
            add(NavMenuItem(NavTab.PROFILE, t("nav.profile"), Icons.Default.Person))
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(AstroBackground)
            .statusBarsPadding()
            .testTag("top_bar")
    ) {
        val fontScale = LocalDensity.current.fontScale
        val isDesktopWide = maxWidth > 1100.dp
        val isCompactMobile = maxWidth <= 640.dp
        val isTightMobile = maxWidth <= 430.dp
        val isUltraCompact = maxWidth < 355.dp || (maxWidth < 410.dp && fontScale >= 1.25f)

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = when {
                            isTightMobile -> 6.dp
                            isCompactMobile -> 10.dp
                            else -> 20.dp
                        },
                        vertical = if (isCompactMobile) 4.dp else 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isDesktopWide) {
                    // Desktop (> 1100.dp): Logo + Center Pill Nav
                    AstroRashiLogo(
                        size = LogoSize.MD,
                        showSubtitle = true,
                        onClick = {
                            onTabChange(if (isAuthenticated) NavTab.DASHBOARD else NavTab.HOME)
                        }
                    )
                }

                // 2. Center: Desktop Navigation Bar (> 1100.dp)
                if (isDesktopWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstroSurface)
                            .border(1.dp, AstroBorder, RoundedCornerShape(8.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        navItems.forEach { item ->
                            val isActive = activeTab == item.id ||
                                (activeTab == NavTab.DISCOVER && item.id == NavTab.HOME && !isAuthenticated)
                            val bgColor = when {
                                isActive -> AstroPrimary
                                item.highlight -> Color(0xFF192436)
                                else -> Color.Transparent
                            }
                            val borderColor = when {
                                isActive -> AstroPrimary
                                item.highlight -> AstroPrimary
                                else -> Color.Transparent
                            }
                            val textColor = when {
                                isActive -> Color.White
                                item.highlight -> AstroPrimary
                                else -> AstroTextSecondary
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bgColor)
                                    .border(1.dp, borderColor, RoundedCornerShape(6.dp))
                                    .clickable { onTabChange(item.id) }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                                    .testTag("desktop_nav_${item.id.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = textColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = item.label,
                                    color = textColor,
                                    fontSize = 16.sp,
                                    fontWeight = if (isActive || item.highlight) FontWeight.Bold else FontWeight.Bold,
                                    fontFamily = FontSans,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 3. Responsive Action Group + Independent Priority Menu Container
                Row(
                    modifier = if (!isDesktopWide) Modifier.weight(1f) else Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!isDesktopWide) {
                        // Left Brand Logo gets remaining space safely so trailing buttons never squeeze
                        AstroRashiLogo(
                            modifier = Modifier
                                .weight(1f, fill = true)
                                .padding(end = if (isTightMobile) 4.dp else 8.dp),
                            size = when {
                                isTightMobile -> LogoSize.XS
                                isCompactMobile -> LogoSize.SM
                                else -> LogoSize.MD
                            },
                            showText = !isUltraCompact,
                            showSubtitle = !isCompactMobile,
                            onClick = {
                                onTabChange(if (isAuthenticated) NavTab.DASHBOARD else NavTab.HOME)
                            }
                        )
                    }

                    // Secondary Controls: Language + Profile / Sign In
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isTightMobile) 2.dp else 6.dp)
                    ) {
                        // 15-Language Dropdown Selector Pill (48dp min touch target)
                        Box {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { showLangMenu = true }
                                    .testTag("language_selector_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.05f))
                                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                                        .padding(
                                            horizontal = if (isUltraCompact) 9.dp else if (isTightMobile) 7.dp else 10.dp,
                                            vertical = 6.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Language,
                                        contentDescription = t("header.select_language"),
                                        tint = MysticSky,
                                        modifier = Modifier.size(if (isUltraCompact) 16.dp else 13.dp)
                                    )
                                    if (!isUltraCompact) {
                                        Text(
                                            text = language.scriptLabel,
                                            color = Color(0xFFE2E8F0),
                                            fontSize = if (isTightMobile) 13.sp else 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = FontSans,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = showLangMenu,
                                onDismissRequest = { showLangMenu = false },
                                modifier = Modifier
                                    .width(220.dp)
                                    .heightIn(max = 360.dp)
                                    .background(AstroSurface)
                                    .border(1.dp, AstroBorder, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = t("header.select_language"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AstroTextMuted,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                                HorizontalDivider(color = AstroBorder)
                                LanguageCode.entries.forEach { lang ->
                                    val isCurrent = lang == language
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = lang.nativeName,
                                                    color = if (isCurrent) Color.White else AstroTextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                                Text(
                                                    text = lang.englishName,
                                                    color = if (isCurrent) Color.White else AstroTextSecondary,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        },
                                        onClick = {
                                            onLanguageChange(lang)
                                            showLangMenu = false
                                        },
                                        modifier = Modifier
                                            .background(if (isCurrent) AstroPrimary else Color.Transparent)
                                            .testTag("lang_option_${lang.code}")
                                    )
                                }
                            }
                        }

                        // Auth Profile Dropdown Pill OR Guest Profile + Sign In Pill
                        if (isAuthHydrated && isAuthenticated) {
                            Box {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable { showProfileMenu = true }
                                        .testTag("profile_dropdown_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(Color.White.copy(alpha = 0.05f))
                                            .border(1.dp, Color(0xFFFB923C).copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                                            .padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(AstroPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.name.firstOrNull()?.uppercase() ?: "U",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (!isUltraCompact) {
                                            Text(
                                                text = user.name.split(" ").firstOrNull().orEmpty().ifBlank { "User" },
                                                color = Color(0xFFF1F5F9),
                                                fontSize = if (isTightMobile) 14.sp else 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(
                                                    max = when {
                                                        isTightMobile -> 68.dp
                                                        isCompactMobile -> 90.dp
                                                        else -> 140.dp
                                                    }
                                                )
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = showProfileMenu,
                                    onDismissRequest = { showProfileMenu = false },
                                    modifier = Modifier
                                        .width(230.dp)
                                        .background(AstroSurface)
                                        .border(1.dp, AstroBorder, RoundedCornerShape(8.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = user.name,
                                            color = AstroTextPrimary,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = user.email.ifEmpty { t("common.free_tier") },
                                            color = AstroTextSecondary,
                                            fontSize = 14.sp
                                        )
                                    }
                                    HorizontalDivider(color = AstroBorder)
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.Default.Dashboard, null, tint = AstroPrimary, modifier = Modifier.size(15.dp))
                                                Text(t("nav.dashboard"), color = AstroTextPrimary, fontSize = 16.sp)
                                            }
                                        },
                                        onClick = {
                                            showProfileMenu = false
                                            onTabChange(NavTab.DASHBOARD)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.Default.Person, null, tint = AstroPrimary, modifier = Modifier.size(15.dp))
                                                Text(t("nav.profile_settings"), color = AstroTextPrimary, fontSize = 16.sp)
                                            }
                                        },
                                        onClick = {
                                            showProfileMenu = false
                                            onTabChange(NavTab.PROFILE)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.Default.Notifications, null, tint = MysticGold, modifier = Modifier.size(15.dp))
                                                Text(
                                                    text = if (unreadNotificationsCount > 0) "${t("header.cosmic_alerts")} ($unreadNotificationsCount)" else t("header.cosmic_alerts"),
                                                    color = AstroTextPrimary,
                                                    fontSize = 16.sp
                                                )
                                            }
                                        },
                                        onClick = {
                                            showProfileMenu = false
                                            showNotificationsModal = true
                                        }
                                    )
                                    HorizontalDivider(color = AstroBorder)
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = AstroTextPrimary, modifier = Modifier.size(15.dp))
                                                Text(t("common.sign_out"), color = AstroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        },
                                        onClick = {
                                            showProfileMenu = false
                                            onLogout()
                                        }
                                    )
                                }
                            }
                        } else if (isAuthHydrated) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(CircleShape)
                                    .clickable { onTabChange(NavTab.PROFILE) }
                                    .testTag("top_bar_guest_profile_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (activeTab == NavTab.PROFILE) AstroPrimary.copy(alpha = 0.22f)
                                            else Color.White.copy(alpha = 0.06f)
                                        )
                                        .border(
                                            1.dp,
                                            if (activeTab == NavTab.PROFILE) AstroPrimary else Color.White.copy(alpha = 0.14f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = t("nav.profile_settings"),
                                        tint = if (activeTab == NavTab.PROFILE) AstroPrimary else Color(0xFFE2E8F0),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onOpenAuth)
                                    .testTag("top_bar_sign_in_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(AstroPrimary)
                                        .padding(
                                            horizontal = if (isTightMobile) 10.dp else 14.dp,
                                            vertical = 6.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (!isCompactMobile) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = t("common.sign_in"),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = t("common.sign_in"),
                                        color = Color.White,
                                        fontSize = if (isTightMobile) 13.sp else if (isCompactMobile) 14.sp else 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontInter,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = if (isTightMobile) Modifier.widthIn(max = 84.dp) else Modifier
                                    )
                                }
                            }
                        }
                    }
                }

                // Independent Priority Container for Mobile Hamburger Menu Button:
                // Positioned outside the weighted group with requiredSize(48.dp) so sibling controls
                // can NEVER compress, clip, or squeeze it into a thin orange vertical line.
                if (!isDesktopWide) {
                    Spacer(modifier = Modifier.width(if (isTightMobile) 2.dp else 6.dp))
                    Box(
                        modifier = Modifier
                            .requiredSize(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showMobileDrawer = !showMobileDrawer }
                            .testTag("mobile_hamburger_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF97316).copy(alpha = 0.12f))
                                .border(1.dp, Color(0xFFF97316).copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (showMobileDrawer) Icons.Default.Close else Icons.Default.Menu,
                                contentDescription = t("header.toggle_menu"),
                                tint = AstroPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bottom 1dp border (#41454D)
            HorizontalDivider(thickness = 1.dp, color = AstroBorder)
        }
    }

    // Mobile Responsive Slide-In Navigation Drawer (TopBar.tsx lines 411-553)
    if (showMobileDrawer) {
        Dialog(
            onDismissRequest = { showMobileDrawer = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable { showMobileDrawer = false }
                    .testTag("mobile_navigation_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .widthIn(max = 310.dp)
                        .fillMaxWidth(0.84f)
                        .background(AstroBackground)
                        .border(1.dp, AstroBorder)
                        .clickable(enabled = false) {}
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Drawer Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AstroRashiLogo(size = LogoSize.SM, showSubtitle = false)
                        Box(
                            modifier = Modifier
                                .requiredSize(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showMobileDrawer = false }
                                .testTag("close_mobile_drawer_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstroCard)
                                    .border(1.dp, AstroBorder, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Close, contentDescription = t("header.close_menu"), tint = AstroTextPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    HorizontalDivider(color = AstroBorder)

                    // Mobile Navigation Links
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        mobileNavItems.forEach { item ->
                            val isActive = activeTab == item.id
                            val bg = when {
                                isActive -> AstroPrimary
                                item.highlight -> AstroSurface
                                else -> Color.Transparent
                            }
                            val borderCol = when {
                                isActive -> AstroPrimary
                                item.highlight -> AstroPrimary
                                else -> Color.Transparent
                            }
                            val txtCol = when {
                                isActive -> Color.White
                                item.highlight -> AstroPrimary
                                else -> AstroTextSecondary
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .border(1.dp, borderCol, RoundedCornerShape(6.dp))
                                    .clickable {
                                        onTabChange(item.id)
                                        showMobileDrawer = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("drawer_nav_${item.id.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = txtCol,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.label,
                                    color = txtCol,
                                    fontSize = 16.sp,
                                    fontWeight = if (isActive || item.highlight) FontWeight.Bold else FontWeight.Bold,
                                    fontFamily = FontSans
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = AstroBorder)

                    // Drawer Footer: Profile & Sign Out or Sign In
                    if (isAuthenticated) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstroCard)
                                    .border(1.dp, AstroBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        onTabChange(NavTab.PROFILE)
                                        showMobileDrawer = false
                                    }
                                    .padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = AstroTextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t("nav.profile_settings"), color = AstroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstroSurface)
                                    .border(1.dp, AstroBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        showMobileDrawer = false
                                        onLogout()
                                    }
                                    .padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = AstroTextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t("common.sign_out"), color = AstroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstroCard)
                                    .border(1.dp, AstroBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        onTabChange(NavTab.PROFILE)
                                        showMobileDrawer = false
                                    }
                                    .padding(11.dp)
                                    .testTag("drawer_guest_profile_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = AstroPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t("nav.profile_settings"), color = AstroTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AstroPrimary)
                                    .border(1.dp, AstroPrimaryHover, RoundedCornerShape(6.dp))
                                    .clickable {
                                        showMobileDrawer = false
                                        onOpenAuth()
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(t("common.sign_in_register"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsModal) {
        Dialog(
            onDismissRequest = { showNotificationsModal = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 480.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AstroSurface)
                    .border(1.dp, AstroPrimary, RoundedCornerShape(16.dp))
                    .padding(18.dp)
                    .testTag("cosmic_alerts_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = t("header.cosmic_alerts_title"),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = t("header.mark_all_read"),
                        color = AstroPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            notifications = notifications.map { it.copy(isRead = true) }
                        }
                    )
                }

                HorizontalDivider(color = AstroBorder)

                notifications.forEach { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!note.isRead) AstroPrimary.copy(alpha = 0.08f) else Color(0xFF0C0D10))
                            .border(1.dp, if (!note.isRead) AstroPrimary.copy(alpha = 0.3f) else AstroBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                notifications = notifications.map { if (it.id == note.id) it.copy(isRead = true) else it }
                                showNotificationsModal = false
                                when (note.type) {
                                    "transit" -> onTabChange(NavTab.PANCHANG)
                                    "ai" -> onTabChange(NavTab.AI)
                                    else -> onTabChange(NavTab.DASHBOARD)
                                }
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(note.localizedTitle(language), color = if (!note.isRead) MysticGold else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(note.localizedMessage(language), color = AstroTextSecondary, fontSize = 16.sp, lineHeight = 22.sp)
                        Text(note.localizedTime(language), color = AstroTextMuted, fontSize = 14.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AstroPrimary)
                        .clickable { showNotificationsModal = false }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(t("common.close"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

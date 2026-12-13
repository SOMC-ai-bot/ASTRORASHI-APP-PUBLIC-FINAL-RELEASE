package com.astronex.app.ui.components.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.i18n.appT
import com.astronex.app.model.NavTab
import com.astronex.app.ui.components.ai.GlowingOrb
import com.astronex.app.ui.theme.AstroPrimary
import com.astronex.app.ui.theme.FontSans

/**
 * Exact native Jetpack Compose implementation of components/layout/BottomNav.tsx
 * Features:
 * - 5 positions visible on screens < 1024.dp:
 *   1. Home ('home', active color var(--gold-primary) = #11A8EB)
 *   2. Dashboard (isAuthenticated ? 'dashboard' : 'home', active color #11A8EB)
 *   3. Center Elevated AI Orb ('ai', GlowingOrb elevated above the 66.dp bar, label "AI Chat" baseline-aligned)
 *   4. Kundli ('charts', active color #11A8EB)
 *   5. Experts ('consultants', active color #FBBF24)
 * - Inactive color: #8E95A3
 * - Top border: 1px solid rgba(255, 255, 255, 0.08)
 */
@Composable
fun BottomNav(
    activeTab: NavTab,
    isAuthenticated: Boolean,
    onTabChange: (NavTab) -> Unit
) {
    val homeActive = activeTab == NavTab.HOME || activeTab == NavTab.DISCOVER
    val dashboardTarget = if (isAuthenticated) NavTab.DASHBOARD else NavTab.HOME
    val dashboardActive = activeTab == NavTab.DASHBOARD
    val aiActive = activeTab == NavTab.AI
    val chartsActive = activeTab == NavTab.CHARTS
    val expertsActive = activeTab == NavTab.CONSULTANTS

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("bottom_nav")
    ) {
        // 66.dp dark bar surface aligned to bottom so the central orb can rise 16.dp above the top border
        // while staying 100% inside the parent Box's hit-testing bounds.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .align(Alignment.BottomCenter)
                .background(Color(0xF5111214))
        ) {
            HorizontalDivider(
                thickness = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // 1. Home
            BottomNavButton(
                label = appT("nav.home"),
                icon = Icons.Outlined.Home,
                isActive = homeActive,
                activeColor = AstroPrimary,
                testTag = "bottom_nav_home",
                onClick = { onTabChange(NavTab.HOME) }
            )

            // 2. Dashboard
            BottomNavButton(
                label = appT("nav.dashboard"),
                icon = Icons.Outlined.Dashboard,
                isActive = dashboardActive,
                activeColor = AstroPrimary,
                testTag = "bottom_nav_dashboard",
                onClick = { onTabChange(dashboardTarget) }
            )

            // 3. Center Elevated AI Orb ('ai') with "AI Chat" label baseline-aligned with other 4 buttons
            Column(
                modifier = Modifier
                    .widthIn(min = 62.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabChange(NavTab.AI) }
                    .padding(bottom = 4.dp)
                    .testTag("bottom_nav_ai"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                GlowingOrb(
                    size = 40.dp,
                    state = if (aiActive) "thinking" else "idle",
                    interactive = false
                )
                Text(
                    text = appT("nav.ai_chat"),
                    fontSize = 10.sp,
                    fontWeight = if (aiActive) FontWeight.Bold else FontWeight.Medium,
                    color = if (aiActive) AstroPrimary else Color(0xFF8E95A3),
                    fontFamily = FontSans,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 4. Kundli ('charts')
            BottomNavButton(
                label = appT("nav.kundli_short"),
                icon = Icons.Outlined.PieChart,
                isActive = chartsActive,
                activeColor = AstroPrimary,
                testTag = "bottom_nav_charts",
                onClick = { onTabChange(NavTab.CHARTS) }
            )

            // 5. Experts ('consultants')
            BottomNavButton(
                label = appT("nav.experts_short"),
                icon = Icons.Outlined.AutoAwesome,
                isActive = expertsActive,
                activeColor = Color(0xFFFBBF24),
                testTag = "bottom_nav_consultants",
                onClick = { onTabChange(NavTab.CONSULTANTS) }
            )
        }
    }
}

@Composable
private fun BottomNavButton(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val tintColor = if (isActive) activeColor else Color(0xFF8E95A3)
    Column(
        modifier = Modifier
            .widthIn(min = 58.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = tintColor,
            fontFamily = FontSans,
            letterSpacing = 0.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

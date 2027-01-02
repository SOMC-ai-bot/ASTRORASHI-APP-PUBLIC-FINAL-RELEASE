package com.astronex.app.ui.components.layout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import com.astronex.app.BuildConfig
import com.astronex.app.i18n.LocalAppLanguage
import com.astronex.app.i18n.LocaleUtils
import com.astronex.app.i18n.appT
import com.astronex.app.model.NavTab
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.auth.AdminAuthModal
import com.astronex.app.ui.components.auth.AuthEntryScreen
import com.astronex.app.ui.components.auth.AuthModal
import com.astronex.app.ui.components.splash.SplashScreen
import com.astronex.app.ui.screens.AdminDashboardScreen
import com.astronex.app.ui.screens.AiChatScreen
import com.astronex.app.ui.screens.ChartsScreen
import com.astronex.app.ui.screens.ConsultantsScreen
import com.astronex.app.ui.screens.DiscoverScreen
import com.astronex.app.ui.screens.KundliMatchingScreen
import com.astronex.app.ui.screens.PanchangScreen
import com.astronex.app.ui.screens.ProfileSettingsScreen
import com.astronex.app.ui.screens.ReportsScreen
import com.astronex.app.ui.screens.SubscriptionScreen
import com.astronex.app.ui.screens.ToolsDirectoryScreen
import com.astronex.app.ui.screens.UserDashboard
import com.astronex.app.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AstroRashiAppRoot(
    viewModel: AstroRashiViewModel
) {
    val context = LocalContext.current
    val showSplash by viewModel.showSplash.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val language by viewModel.language.collectAsState()
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val isAuthHydrated by viewModel.isAuthHydrated.collectAsState()
    val user by viewModel.user.collectAsState()
    val showAuthModal by viewModel.showAuthModal.collectAsState()
    val authStartInSignUp by viewModel.authStartInSignUp.collectAsState()
    val authPromptReason by viewModel.authPromptReason.collectAsState()
    val hasUnsavedGuestChartEdits by viewModel.hasUnsavedGuestChartEdits.collectAsState()
    val showConfirmSaveGuestChartDialog by viewModel.showConfirmSaveGuestChartDialog.collectAsState()
    val pendingGuestChartForSave by viewModel.pendingGuestChartForSave.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val hasGeneratedBirthChart by viewModel.hasGeneratedBirthChart.collectAsState()
    val openBlankBirthFormRequest by viewModel.openBlankBirthFormRequest.collectAsState()
    val chartSystem by viewModel.chartSystem.collectAsState()
    val preferredChartStyle by viewModel.preferredChartStyle.collectAsState()
    val natalChart by viewModel.natalChart.collectAsState()
    val transits by viewModel.transits.collectAsState()
    val specialists by viewModel.specialists.collectAsState()
    val hasCookieConsent by viewModel.hasCookieConsent.collectAsState()
    val pendingAiPrompt by viewModel.pendingAiPrompt.collectAsState()
    val showAdminAuthModal by viewModel.showAdminAuthModal.collectAsState()
    val showAdminConsole by viewModel.showAdminConsole.collectAsState()
    val isGuestModeEntered by viewModel.isGuestModeEntered.collectAsState()
    val showDashboardAuthDialog by viewModel.showDashboardAuthDialog.collectAsState()

    if (showSplash) {
        SplashScreen(
            onFinish = { viewModel.finishSplash(context) }
        )
        return
    }

    val layoutDirection = if (LocaleUtils.isRtl(language)) LayoutDirection.Rtl else LayoutDirection.Ltr
    if (!isAuthenticated && !isGuestModeEntered) {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalLayoutDirection provides layoutDirection
        ) {
            AuthEntryScreen(
                onContinueAsGuest = { viewModel.enterGuestMode() },
                onGoogleSignInAsync = {
                    val act = context as? Activity
                    if (act != null) viewModel.signInWithGoogleAsync(act) else viewModel.socialLogin("google")
                },
                onEmailLoginAsync = { email, password -> viewModel.firebaseEmailLoginAsync(context, email, password) },
                onEmailRegisterAsync = { name, email, password, confirm -> viewModel.firebaseEmailRegisterAsync(context, name, email, password, confirm) },
                onPasswordResetAsync = { email -> viewModel.sendPasswordResetAsync(context, email) }
            )
        }
        return
    }

    val homeOrDashboard = if (isAuthenticated) NavTab.DASHBOARD else NavTab.HOME
    if (activeTab != homeOrDashboard && !(activeTab == NavTab.DISCOVER && !isAuthenticated)) {
        BackHandler {
            viewModel.setActiveTab(homeOrDashboard)
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides layoutDirection
    ) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AstroShellBg)
            .testTag("app_shell")
    ) {
        val showMobileBottomNav = maxWidth < 1024.dp
        val isImeVisible = WindowInsets.isImeVisible

        Scaffold(
            containerColor = AstroShellBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopBar(
                    activeTab = activeTab,
                    onTabChange = { viewModel.setActiveTab(it) },
                    language = language,
                    onLanguageChange = { viewModel.setLanguage(it, context) },
                    isAuthenticated = isAuthenticated,
                    isAuthHydrated = isAuthHydrated,
                    user = user,
                    onOpenAuth = { viewModel.openAuthModal() },
                    onLogout = { viewModel.logout(context) },
                    t = { key -> viewModel.t(key) }
                )
            },
            bottomBar = {
                if (showMobileBottomNav && !(isImeVisible && activeTab == NavTab.AI)) {
                    BottomNav(
                        activeTab = activeTab,
                        isAuthenticated = isAuthenticated,
                        onTabChange = { viewModel.setActiveTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .widthIn(max = 1280.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp)
                ) {
                    if (showAdminConsole) {
                        AdminDashboardScreen(
                            onExitAdmin = { viewModel.closeAdminConsole() }
                        )
                    } else {
                        when (activeTab) {
                        NavTab.HOME, NavTab.DISCOVER -> {
                            DiscoverScreen(
                                user = user,
                                isAuthenticated = isAuthenticated,
                                isAuthHydrated = isAuthHydrated,
                                activeProfile = activeProfile,
                                natalChart = natalChart,
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                onOpenAuth = { viewModel.openAuthModal() },
                                t = { key -> viewModel.t(key) }
                            )
                        }

                        NavTab.DASHBOARD -> {
                            if (viewModel.isDashboardAuthorized(context)) {
                                UserDashboard(
                                    user = user,
                                    activeProfile = activeProfile,
                                    natalChart = natalChart,
                                    transits = transits,
                                    specialists = specialists,
                                    onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                    onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                    onSelectSpecialist = { id -> viewModel.selectSpecialist(id) },
                                    onSwitchProfile = { id -> viewModel.switchBirthProfile(id) },
                                    hasGeneratedBirthChart = hasGeneratedBirthChart,
                                    onCreateBirthChart = { viewModel.requestOpenBlankBirthChartForm() }
                                )
                            } else {
                                DiscoverScreen(
                                    user = user,
                                    isAuthenticated = false,
                                    isAuthHydrated = isAuthHydrated,
                                    activeProfile = activeProfile,
                                    natalChart = natalChart,
                                    onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                    onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                    onOpenAuth = { viewModel.openAuthModal() },
                                    t = { key -> viewModel.t(key) }
                                )
                            }
                        }

                        NavTab.CHARTS -> {
                            ChartsScreen(
                                user = user,
                                activeProfile = activeProfile,
                                natalChart = natalChart,
                                chartSystem = chartSystem,
                                transits = transits,
                                onSetChartSystem = { sys -> viewModel.setChartSystem(sys) },
                                onSwitchProfile = { id -> viewModel.switchBirthProfile(id) },
                                onAddProfile = { name, relation, date, time, place ->
                                    viewModel.addFamilyProfile(name, relation, date, time, place)
                                },
                                onDeleteProfile = { id -> viewModel.deleteFamilyProfile(id) },
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                defaultChartStyle = preferredChartStyle,
                                isAuthenticated = isAuthenticated,
                                authenticatedOwnerUid = if (isAuthenticated) user.id else null,
                                hasUnsavedGuestChartEdits = hasUnsavedGuestChartEdits,
                                onEditActiveProfile = if (isAuthenticated) {
                                    { name, relation, date, time, place, lat, lon, tz, gender ->
                                        viewModel.updateActiveBirthDetails(
                                            name = name,
                                            relation = relation,
                                            birthDate = date,
                                            birthTime = time,
                                            birthPlace = place,
                                            latitude = lat,
                                            longitude = lon,
                                            timezone = tz,
                                            gender = gender
                                        )
                                    }
                                } else {
                                    null
                                },
                                onSaveToProfile = { viewModel.requestSaveCurrentChartToProfile(context) },
                                onOpenSignIn = { viewModel.openAuthModalForBirthChart(startInSignUp = false) },
                                onOpenCreateAccount = { viewModel.openAuthModalForBirthChart(startInSignUp = true) },
                                hasGeneratedBirthChart = hasGeneratedBirthChart,
                                openBlankBirthForm = openBlankBirthFormRequest,
                                onConsumeOpenBlankBirthForm = { viewModel.consumeOpenBlankBirthChartForm() }
                            )
                        }

                        NavTab.MATCHING -> {
                            KundliMatchingScreen(
                                user = user,
                                activeProfile = activeProfile,
                                isAuthenticated = isAuthenticated,
                                authenticatedOwnerUid = if (isAuthenticated) user.id else null,
                                onAddProfile = { name, relation, date, time, place, lat, lon, tz ->
                                    viewModel.addFamilyProfile(name, relation, date, time, place, lat, lon, tz)
                                },
                                onDeleteProfile = { id -> viewModel.deleteFamilyProfile(id) },
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                onOpenSignIn = { viewModel.openAuthModalForReports(startInSignUp = false) },
                                onOpenCreateAccount = { viewModel.openAuthModalForReports(startInSignUp = true) },
                                onTogglePremiumPreview = { isPro ->
                                    if (BuildConfig.DEBUG) viewModel.setUserPremium(isPro)
                                }
                            )
                        }

                        NavTab.PANCHANG -> {
                            PanchangScreen(
                                activeProfile = activeProfile,
                                user = user
                            )
                        }

                        NavTab.TOOLS -> {
                            ToolsDirectoryScreen(
                                user = user,
                                activeProfile = activeProfile,
                                isAuthenticated = isAuthenticated,
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) }
                            )
                        }

                        NavTab.REPORTS -> {
                            ReportsScreen(
                                user = user,
                                activeProfile = activeProfile,
                                isAuthenticated = isAuthenticated,
                                authenticatedOwnerUid = if (isAuthenticated) user.id else null,
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                onOpenSignIn = { viewModel.openAuthModalForReports(startInSignUp = false) },
                                onOpenCreateAccount = { viewModel.openAuthModalForReports(startInSignUp = true) }
                            )
                        }

                        NavTab.AI -> {
                            AiChatScreen(
                                user = user,
                                activeProfile = activeProfile,
                                viewModel = viewModel,
                                initialPrompt = pendingAiPrompt ?: ""
                            )
                        }

                        NavTab.CONSULTANTS -> {
                            ConsultantsScreen(
                                user = user,
                                activeProfile = activeProfile,
                                isAuthenticated = isAuthenticated,
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) },
                                onAskAI = { prompt -> viewModel.askAiWithPrompt(prompt) },
                                onChatSaved = { viewModel.refreshChatSessionsHistory(context) }
                            )
                        }

                        NavTab.SUBSCRIPTION -> {
                            SubscriptionScreen(
                                user = user,
                                viewModel = viewModel,
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) }
                            )
                        }

                        NavTab.PROFILE -> {
                            ProfileSettingsScreen(
                                user = user,
                                activeProfile = activeProfile,
                                viewModel = viewModel,
                                onNavigateTab = { tab -> viewModel.setActiveTab(tab) }
                            )
                        }
                    }
                }
            }

                CookieConsentBanner(
                    visible = !hasCookieConsent,
                    onAcceptAll = { viewModel.acceptAllCookies(context) },
                    onRejectOptional = { viewModel.rejectOptionalCookies(context) }
                )
            }
        }

        AuthModal(
            isOpen = showAuthModal,
            onClose = { viewModel.closeAuthModal() },
            promptReason = authPromptReason,
            initialSignUpMode = authStartInSignUp,
            onGoogleSignInAsync = {
                val act = context as? Activity
                if (act != null) viewModel.signInWithGoogleAsync(act) else viewModel.socialLogin("google")
            },
            onEmailLoginAsync = { email, password -> viewModel.firebaseEmailLoginAsync(context, email, password) },
            onEmailRegisterAsync = { name, email, password, confirm -> viewModel.firebaseEmailRegisterAsync(context, name, email, password, confirm) },
            onPasswordResetAsync = { email -> viewModel.sendPasswordResetAsync(context, email) }
        )

        AdminAuthModal(
            isOpen = showAdminAuthModal,
            onClose = { viewModel.closeAdminAuthModal() },
            onSuccessAdminLogin = {
                viewModel.closeAdminAuthModal()
                viewModel.openAdminConsole()
            }
        )

        val pendingChart = pendingGuestChartForSave
        if (showConfirmSaveGuestChartDialog && pendingChart != null && isAuthenticated) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissSaveGuestChartDialog() },
                containerColor = AstroSurface,
                title = {
                    Text(
                        text = appT("auth.save_guest_chart_title"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("confirm_save_guest_chart_dialog")
                    )
                },
                text = {
                    val formattedBirthDate = LocaleUtils.formatDate(pendingChart.birthDate, language)
                    Text(
                        text = "${appT("auth.save_guest_chart_desc")} (${pendingChart.name} • $formattedBirthDate • ${pendingChart.birthPlace})",
                        color = AstroTextSecondary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.confirmSaveGuestChartToProfile(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary),
                        modifier = Modifier.testTag("confirm_save_guest_chart_button")
                    ) {
                        Text(appT("auth.save_to_profile"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.dismissSaveGuestChartDialog() },
                        modifier = Modifier.testTag("discard_guest_chart_button")
                    ) {
                        Text(appT("auth.discard_chart"), color = AstroTextSecondary)
                    }
                }
            )
        }
        if (showDashboardAuthDialog) {
            Dialog(
                onDismissRequest = { viewModel.dismissDashboardAuthDialog() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(AstroSurface)
                            .border(1.dp, AstroPrimary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(22.dp)
                            .testTag("dashboard_auth_required_dialog"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .align(Alignment.Center)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AstroPrimary.copy(alpha = 0.14f))
                                    .border(1.dp, AstroPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = null,
                                    tint = AstroPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.dismissDashboardAuthDialog() },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .testTag("dashboard_auth_dismiss_icon_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = appT("common.close"),
                                    tint = AstroTextSecondary
                                )
                            }
                        }

                        Text(
                            text = "Sign In to Access Your Dashboard",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontInter,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Create your free AstroRashi account or sign in to unlock your personalized dashboard, birth chart information, astrology insights, and account features.",
                            color = AstroTextSecondary,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontFamily = FontInter,
                            textAlign = TextAlign.Center
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.requestDashboardSignIn() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_auth_sign_in_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AstroPrimary)
                            ) {
                                Text(
                                    text = "SIGN IN",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontInter
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.requestDashboardCreateAccount() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_auth_create_account_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AstroPrimary.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AstroPrimary)
                            ) {
                                Text(
                                    text = "CREATE FREE ACCOUNT",
                                    color = AstroPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontInter
                                )
                            }

                            TextButton(
                                onClick = { viewModel.dismissDashboardAuthDialog() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("dashboard_auth_close_button")
                            ) {
                                Text(
                                    text = "NOT NOW",
                                    color = AstroTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontInter
                                )
                            }
                        }
                    }
                }
            }
        }
      }
    }
}

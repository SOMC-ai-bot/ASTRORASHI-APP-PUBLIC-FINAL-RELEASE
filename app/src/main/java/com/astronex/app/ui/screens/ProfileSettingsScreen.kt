package com.astronex.app.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astronex.app.ads.AdsManager
import com.astronex.app.billing.PlayBillingManager
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.i18n.appT
import com.astronex.app.model.*
import com.astronex.app.state.AstroRashiViewModel
import com.astronex.app.ui.components.layout.CompanyPolicyModal
import com.astronex.app.ui.components.layout.CompanyPolicyTab
import com.astronex.app.ui.screens.profile.*
import com.astronex.app.ui.theme.*
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProfileSettingsScreen(
    user: UserProfile,
    activeProfile: BirthProfile,
    viewModel: AstroRashiViewModel,
    onNavigateTab: (NavTab) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()
    val billingManager = remember { PlayBillingManager.getInstance(context) }

    val accountState by viewModel.accountState.collectAsState()
    val entitlementTier by viewModel.entitlementTier.collectAsState()
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val selectedLanguage by viewModel.language.collectAsState()
    val selectedAyanamsa by viewModel.ayanamsa.collectAsState()
    val selectedHouseSystem by viewModel.houseSystemPref.collectAsState()
    val preferredChartStyle by viewModel.preferredChartStyle.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val isFirebaseConnected by viewModel.isFirebaseAuthConnected.collectAsState()
    val savedCalculations by viewModel.savedCalculations.collectAsState()
    val chatSessionsHistory by viewModel.chatSessionsHistory.collectAsState()
    val natalChart by viewModel.natalChart.collectAsState()
    val emailVerificationFeedback by viewModel.emailVerificationFeedback.collectAsState()
    val purchasedConsultants by billingManager.purchasedConsultants.collectAsState()

    var saveMessage by remember { mutableStateOf<String?>(null) }
    var activePolicyTab by remember { mutableStateOf<CompanyPolicyTab?>(null) }
    var showEditPersonalDialog by remember { mutableStateOf(false) }
    var showEditBirthDialog by remember(isAuthenticated) { mutableStateOf(false) }
    var showFamilyManagerDialog by remember { mutableStateOf(false) }
    var showChatHistoryDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var isSavingCalc by remember { mutableStateOf(false) }
    var reauthProviders by remember { mutableStateOf<List<String>?>(null) }
    var reauthError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isAuthenticated, isFirebaseConnected) {
        if (isAuthenticated && isFirebaseConnected) {
            viewModel.refreshChatSessionsHistory(context)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null || !isAuthenticated) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val avatarsDir = File(context.filesDir, "avatars").apply { mkdirs() }
                    val safeId = user.id.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "member" }
                    val destFile = File(avatarsDir, "avatar_${safeId}.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
                } catch (_: Throwable) {
                    null
                }
            }
            if (savedPath != null) {
                val res = viewModel.updatePersonalProfile(
                    context = context,
                    name = user.name,
                    phone = user.phone,
                    gender = user.gender,
                    avatarUrl = savedPath
                )
                saveMessage = res.fold(
                    onSuccess = { "Profile photo updated." },
                    onFailure = { err -> err.localizedMessage ?: "Failed to update profile photo." }
                )
            } else {
                saveMessage = "Could not load selected image."
            }
        }
    }

    val handlePickPhoto = {
        if (!isAuthenticated) {
            viewModel.openAuthModal("Sign in or create a free account to customize your profile photo.")
        } else {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    val chartStyleDisplay = when (preferredChartStyle) {
        "south" -> "South Indian Grid"
        "east" -> "East Indian Box"
        "western" -> "Western Wheel"
        else -> "North Indian Diamond"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .testTag("profile_settings_screen"),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Section A — Profile Header (Sign In / Create Account card when signed out, Member card when signed in)
        ProfileHeaderSection(
            user = user,
            accountState = accountState,
            entitlementTier = entitlementTier,
            isAuthenticated = isAuthenticated,
            onOpenAuth = { viewModel.openAuthModal(startInSignUp = false) },
            onOpenSignIn = { viewModel.openAuthModal(startInSignUp = false) },
            onOpenCreateAccount = { viewModel.openAuthModal(startInSignUp = true) },
            onEditPersonalInfo = { showEditPersonalDialog = true },
            onPickPhoto = handlePickPhoto
        )

        if (saveMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AstroSuccess.copy(alpha = 0.15f))
                    .border(1.dp, AstroSuccess.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(12.dp)
                    .testTag("profile_save_banner")
            ) {
                Text(saveMessage!!, color = AstroSuccess, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (isAuthenticated) {
            // Section B — Personal Information (Authenticated only)
            PersonalInformationSection(
                user = user,
                isAuthenticated = isAuthenticated,
                emailVerificationFeedback = emailVerificationFeedback,
                onEditPersonalInfo = { showEditPersonalDialog = true },
                onPickPhoto = handlePickPhoto,
                onSendVerificationEmail = { coroutineScope.launch { viewModel.resendVerificationEmail(context) } },
                onRefreshVerificationStatus = { coroutineScope.launch { viewModel.refreshEmailVerificationStatus(context) } },
                onOpenAuth = { viewModel.openAuthModal() }
            )

            // Section C — Birth Profile & Vedic Context (Authenticated only)
            BirthProfileVedicSection(
                activeProfile = activeProfile,
                isAuthenticated = isAuthenticated,
                isFirebaseConnected = isFirebaseConnected,
                onEditBirthDetails = { showEditBirthDialog = true },
                onSaveChartAction = {
                    val msg = viewModel.requestSaveCurrentChartToProfile(context)
                    if (msg != null) saveMessage = msg
                }
            )

            // Section D — My Astrology Hub (Authenticated only)
            AstrologyHubSection(
                user = user,
                isAuthenticated = isAuthenticated,
                isFirebaseConnected = isFirebaseConnected,
                savedCalculations = savedCalculations,
                chatSessionsHistory = chatSessionsHistory,
                isSavingCalc = isSavingCalc,
                onOpenCharts = { onNavigateTab(NavTab.CHARTS) },
                onOpenReports = { onNavigateTab(NavTab.REPORTS) },
                onOpenFamilyManager = { showFamilyManagerDialog = true },
                onOpenChatHistory = {
                    if (isFirebaseConnected) {
                        viewModel.refreshChatSessionsHistory(context)
                    }
                    showChatHistoryDialog = true
                },
                onSaveCalculationSnapshot = {
                    isSavingCalc = true
                    coroutineScope.launch {
                        val moon = natalChart.planets.firstOrNull { it.name == "Moon" }
                        val summary = "Lagna: ${natalChart.ascendant.sign} | Moon: ${moon?.sign ?: "-"} (${moon?.nakshatra?.name ?: "-"})"
                        val res = viewModel.saveCalculationToCloud(
                            context = context,
                            calculationType = "kundli",
                            title = "Janam Kundli — ${activeProfile.name}",
                            summary = summary
                        )
                        isSavingCalc = false
                        saveMessage = res.fold(
                            onSuccess = { "Saved calculation snapshot to Cloud Firestore." },
                            onFailure = { err -> err.localizedMessage ?: "Failed to save calculation." }
                        )
                    }
                },
                onDeleteCalculation = { calcId ->
                    coroutineScope.launch { viewModel.deleteCalculationFromCloud(context, calcId) }
                }
            )
        }

        // Section E — Subscription & Services
        SubscriptionServicesSection(
            user = user,
            entitlementTier = entitlementTier,
            purchasedConsultantsCount = purchasedConsultants.size,
            onManageSubscription = { onNavigateTab(NavTab.SUBSCRIPTION) },
            onRestorePurchases = {
                billingManager.startConnection {
                    billingManager.queryPurchases { ok ->
                        saveMessage = if (ok) {
                            "Google Play Store purchases refreshed."
                        } else {
                            "Unable to verify Play Store purchases right now."
                        }
                    }
                }
            }
        )

        // Section F — Application Settings (Language, Ephemeris, Notifications, Consent)
        ApplicationSettingsCard(
            selectedLanguage = selectedLanguage,
            selectedAyanamsa = selectedAyanamsa,
            selectedHouseSystem = selectedHouseSystem,
            chartStyleDisplay = chartStyleDisplay,
            notificationsEnabled = notificationsEnabled,
            onSelectLanguage = { lang ->
                viewModel.setLanguage(lang, context)
                saveMessage = "Language updated to ${lang.englishName} (${lang.nativeName})"
            },
            onSelectAyanamsa = {
                viewModel.setAyanamsa(it, context)
                saveMessage = "Ayanamsa updated to $it"
            },
            onSelectHouseSystem = {
                viewModel.setHouseSystem(it, context)
                saveMessage = "House system updated & chart recalculated ($it)"
            },
            onSelectChartStyle = {
                viewModel.setPreferredChartStyle(it, context)
                saveMessage = "Default chart style updated to $it"
            },
            onToggleNotifications = { enabled ->
                viewModel.setNotificationsEnabled(enabled, context)
                saveMessage = if (enabled) "Calendar & transit reminders enabled." else "Reminders muted."
            },
            onReopenCookies = {
                viewModel.reopenCookieConsent()
                saveMessage = "Privacy consent banner reopened."
            },
            onOpenUmpPrivacy = {
                if (activity != null) {
                    AdsManager.showPrivacyOptionsForm(activity) { msg -> saveMessage = msg }
                } else {
                    saveMessage = "Ad privacy options unavailable without Activity context."
                }
            }
        )

        // Section G — Account & Privacy Actions
        AccountPrivacySection(
            isAuthenticated = isAuthenticated,
            onOpenPrivacyPolicy = { activePolicyTab = CompanyPolicyTab.PRIVACY_POLICY },
            onOpenDataRequest = { activePolicyTab = CompanyPolicyTab.PRIVACY_REQUEST },
            onRequestSignOut = { showSignOutDialog = true },
            onRequestDeleteAccount = { showDeleteAccountDialog = true }
        )
    }

    // Dialogs & Modals
    if (showEditPersonalDialog) {
        EditPersonalProfileDialog(
            user = user,
            onDismiss = { showEditPersonalDialog = false },
            onSave = { name, phone, gender ->
                showEditPersonalDialog = false
                coroutineScope.launch {
                    val res = viewModel.updatePersonalProfile(context, name, phone, gender, user.avatar)
                    saveMessage = res.fold(
                        onSuccess = { "Personal profile saved." },
                        onFailure = { err -> err.localizedMessage ?: "Failed to save profile." }
                    )
                }
            }
        )
    }

    if (isAuthenticated && showEditBirthDialog) {
        EditBirthProfileDialog(
            profile = activeProfile,
            onDismiss = { showEditBirthDialog = false },
            onSave = { name, rel, date, time, place, lat, lon, tz, gender ->
                viewModel.updateActiveBirthDetails(name, rel, date, time, place, lat, lon, tz, gender)
                showEditBirthDialog = false
                saveMessage = if (isAuthenticated) {
                    "Birth details updated and synced."
                } else {
                    "Birth details updated for this Guest session (not saved permanently)."
                }
            }
        )
    }

    if (showFamilyManagerDialog) {
        FamilyProfilesManagerDialog(
            profiles = user.savedProfiles,
            activeProfileId = activeProfile.id,
            isAuthenticated = isAuthenticated,
            onDismiss = { showFamilyManagerDialog = false },
            onSwitchProfile = { viewModel.switchBirthProfile(it) },
            onAddProfile = { name, rel, date, time, place, lat, lon, tz ->
                viewModel.addFamilyProfile(name, rel, date, time, place, lat, lon, tz)
                saveMessage = if (isAuthenticated) "Family profile added." else "Temporary profile added for this Guest session."
            },
            onDeleteProfile = { viewModel.deleteFamilyProfile(it) }
        )
    }

    if (showChatHistoryDialog) {
        ChatHistoryManagerDialog(
            isAuthenticated = isAuthenticated,
            sessions = chatSessionsHistory,
            onDismiss = { showChatHistoryDialog = false },
            onDeleteSession = { sessionId ->
                coroutineScope.launch {
                    val res = viewModel.deleteChatSessionFromCloud(context, sessionId)
                    if (res.isFailure) {
                        saveMessage = res.exceptionOrNull()?.localizedMessage ?: "Could not delete session."
                    }
                }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = AstroSurface,
            title = {
                Text(
                    text = "Sign Out of AstroRashi?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("sign_out_confirm_dialog")
                )
            },
            text = {
                Text(
                    text = "You will be signed out of your account. Your saved cloud profiles, calculations, and chats remain safely stored in your account for your next sign-in.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        viewModel.logout(context)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text(appT("common.sign_out"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutDialog = false },
                    modifier = Modifier.testTag("cancel_sign_out_button")
                ) {
                    Text(appT("common.cancel"), color = AstroTextSecondary)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            containerColor = AstroSurface,
            title = {
                Text(
                    text = "Delete Account & All Data?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("delete_account_confirm_dialog")
                )
            },
            text = {
                Text(
                    text = "This permanently deletes your saved birth profiles, kundli calculations, consultation transcripts, and Firebase cloud records. Active Google Play subscriptions must still be cancelled inside Google Play Store.",
                    color = AstroTextSecondary,
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    enabled = !isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = {
                        isDeletingAccount = true
                        coroutineScope.launch {
                            when (val outcome = viewModel.deleteAccountDetailed(context)) {
                                is FirebaseRepository.DeleteCloudOutcome.Deleted -> {
                                    isDeletingAccount = false
                                    showDeleteAccountDialog = false
                                    saveMessage = "Your account and all cloud & local records have been permanently deleted."
                                }
                                is FirebaseRepository.DeleteCloudOutcome.NoCloudAccount -> {
                                    isDeletingAccount = false
                                    showDeleteAccountDialog = false
                                    saveMessage = "All local records have been cleared."
                                }
                                is FirebaseRepository.DeleteCloudOutcome.RequiresRecentLogin -> {
                                    isDeletingAccount = false
                                    showDeleteAccountDialog = false
                                    reauthError = outcome.message
                                    reauthProviders = outcome.providerIds
                                }
                                is FirebaseRepository.DeleteCloudOutcome.Error -> {
                                    isDeletingAccount = false
                                    showDeleteAccountDialog = false
                                    saveMessage = outcome.message
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text(if (isDeletingAccount) "Deleting..." else "Delete Permanently", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false },
                    modifier = Modifier.testTag("cancel_delete_account_button")
                ) {
                    Text("Cancel", color = AstroTextSecondary)
                }
            }
        )
    }

    if (reauthProviders != null) {
        ReauthenticateDeleteDialog(
            providerIds = reauthProviders!!,
            isBusy = isDeletingAccount,
            errorText = reauthError,
            onDismiss = {
                reauthProviders = null
                reauthError = null
            },
            onConfirmPassword = { pwd ->
                isDeletingAccount = true
                reauthError = null
                coroutineScope.launch {
                    val outcome = viewModel.reauthenticateWithPasswordAndDelete(context, pwd)
                    isDeletingAccount = false
                    when (outcome) {
                        is FirebaseRepository.DeleteCloudOutcome.Deleted,
                        is FirebaseRepository.DeleteCloudOutcome.NoCloudAccount -> {
                            reauthProviders = null
                            saveMessage = "Account permanently deleted."
                        }
                        is FirebaseRepository.DeleteCloudOutcome.Error -> reauthError = outcome.message
                        is FirebaseRepository.DeleteCloudOutcome.RequiresRecentLogin -> reauthError = outcome.message
                    }
                }
            },
            onConfirmGoogle = {
                if (activity == null) {
                    reauthError = "Google re-authentication requires an active screen."
                    return@ReauthenticateDeleteDialog
                }
                isDeletingAccount = true
                reauthError = null
                coroutineScope.launch {
                    val outcome = viewModel.reauthenticateWithGoogleAndDelete(activity)
                    isDeletingAccount = false
                    when (outcome) {
                        is FirebaseRepository.DeleteCloudOutcome.Deleted,
                        is FirebaseRepository.DeleteCloudOutcome.NoCloudAccount -> {
                            reauthProviders = null
                            saveMessage = "Account permanently deleted."
                        }
                        is FirebaseRepository.DeleteCloudOutcome.Error -> reauthError = outcome.message
                        is FirebaseRepository.DeleteCloudOutcome.RequiresRecentLogin -> reauthError = outcome.message
                    }
                }
            }
        )
    }

    if (activePolicyTab != null) {
        CompanyPolicyModal(
            initialTab = activePolicyTab!!,
            onClose = { activePolicyTab = null }
        )
    }
}

@Composable
private fun ApplicationSettingsCard(
    selectedLanguage: LanguageCode,
    selectedAyanamsa: String,
    selectedHouseSystem: String,
    chartStyleDisplay: String,
    notificationsEnabled: Boolean,
    onSelectLanguage: (LanguageCode) -> Unit,
    onSelectAyanamsa: (String) -> Unit,
    onSelectHouseSystem: (String) -> Unit,
    onSelectChartStyle: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onReopenCookies: () -> Unit,
    onOpenUmpPrivacy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("application_settings_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(appT("profile.app_settings"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        // Notifications Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0C0D10))
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MysticGold, modifier = Modifier.size(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appT("profile.notifications"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Muhurat & planetary shift reminders", color = AstroTextSecondary, fontSize = 14.sp)
                }
            }
            Switch(
                checked = notificationsEnabled,
                onCheckedChange = onToggleNotifications,
                modifier = Modifier.testTag("profile_notifications_switch")
            )
        }

        // Ephemeris & Calculation Systems
        SettingDropdownRow(
            label = appT("profile.ephemeris_ayanamsa"),
            selected = selectedAyanamsa,
            options = listOf("Chitra Paksha (Lahiri)", "Raman Ayanamsa", "KP True Ayanamsa"),
            onSelect = onSelectAyanamsa
        )
        SettingDropdownRow(
            label = appT("profile.house_system"),
            selected = selectedHouseSystem,
            options = listOf("Whole Sign (Bhavartha)", "Placidus", "Equal House"),
            onSelect = onSelectHouseSystem
        )
        SettingDropdownRow(
            label = appT("profile.chart_style"),
            selected = chartStyleDisplay,
            options = listOf("North Indian Diamond", "South Indian Grid", "East Indian Box", "Western Wheel"),
            onSelect = onSelectChartStyle
        )

        // 15-Language Cosmic Localization
        Text(appT("profile.app_language"), color = AstroTextSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LanguageCode.entries.forEach { lang ->
                val isSelected = selectedLanguage == lang
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) AstroPrimary.copy(alpha = 0.2f) else Color(0xFF0C0D10))
                        .border(1.dp, if (isSelected) AstroPrimary else Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("profile_lang_option_${lang.code}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${lang.nativeName} (${lang.englishName})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = lang.scriptLabel,
                        color = if (isSelected) AstroPrimary else AstroTextSecondary,
                        fontSize = 14.sp,
                        fontFamily = FontMono,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Cookie & UMP Consent Controls
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onReopenCookies)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("manage_privacy_choices_button"),
                contentAlignment = Alignment.Center
            ) {
                Text("Cookie Choices", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenUmpPrivacy)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("ump_privacy_options_button"),
                contentAlignment = Alignment.Center
            ) {
                Text("Ad Consent / UMP", color = AstroTextSecondary, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun AccountPrivacySection(
    isAuthenticated: Boolean,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenDataRequest: () -> Unit,
    onRequestSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF131418))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(18.dp)
            .testTag("account_privacy_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Security, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(18.dp))
            Text(appT("profile.account_privacy"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenPrivacyPolicy)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("open_privacy_policy_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(appT("profile.privacy_policy"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AstroPrimary.copy(alpha = 0.14f))
                    .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenDataRequest)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("open_privacy_request_button"),
                contentAlignment = Alignment.Center
            ) {
                Text("Data / Deletion Request", color = AstroPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }

        if (isAuthenticated) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onRequestSignOut)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("sign_out_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(appT("common.sign_out"), color = Color(0xFFF87171), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF7F1D1D).copy(alpha = 0.25f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onRequestDeleteAccount)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("delete_account_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(appT("profile.delete_account"), color = Color(0xFFFCA5A5), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingDropdownRow(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, color = AstroTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0C0D10))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selected, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = AstroPrimary, modifier = Modifier.size(16.dp))
            }
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, AstroPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEach { opt ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (opt == selected) AstroPrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable {
                                onSelect(opt)
                                expanded = false
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(text = opt, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

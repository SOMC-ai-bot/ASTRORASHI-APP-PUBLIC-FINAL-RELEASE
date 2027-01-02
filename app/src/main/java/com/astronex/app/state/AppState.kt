package com.astronex.app.state

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astronex.app.BuildConfig
import com.astronex.app.ads.AdsManager
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.ChatSessionDoc
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.data.SavedCalculationDoc
import com.astronex.app.data.SeedData
import com.astronex.app.model.*
import com.astronex.app.utils.BirthChartPdfGenerator
import com.astronex.app.utils.KundliMatchPdfGenerator
import com.astronex.app.utils.LifeReportDocGenerator
import com.astronex.app.utils.LifeReportPdfGenerator
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Unified 15-language registry delegating to AppI18n
object I18nRegistry {
    fun t(language: LanguageCode, key: String): String =
        com.astronex.app.i18n.AppI18n.t(language, key)
}

data class AuthActionResponse(
    val success: Boolean,
    val error: String? = null,
    val code: String? = null,
    val needsDomainAllowlist: Boolean = false,
    val isPendingFirebaseProvisioning: Boolean = false
)

class AstroRashiViewModel : ViewModel() {

    companion object {
        const val PREFS_NAME = "astrorashi_prefs"
        const val KEY_SESSION_ACTIVE = "astrorashi_session_active"
        const val KEY_ONBOARDED_V1 = "astronex_onboarded_v1"
        const val KEY_COOKIE_CONSENT = "astrorashi_cookie_consent_v1"
        const val KEY_ANALYTICS_CONSENT = "astronex_analytics_consent"
        const val KEY_LANGUAGE = "astronex_lang_v1"
        const val KEY_SIGNED_OUT = "astrorashi_signed_out"
        const val KEY_EMAIL_SIGNIN_PENDING = "astrorashi_email_signin"
        const val KEY_SAVED_PROFILES = "astronex_saved_profiles_v1"
        const val KEY_ACTIVE_PROFILE_ID = "astronex_active_profile_id_v1"
        const val KEY_AYANAMSA = "astronex_ayanamsa_v1"
        const val KEY_HOUSE_SYSTEM = "astronex_house_system_v1"
        const val KEY_CHART_STYLE = "astronex_chart_style_v1"
        const val ORIGINAL_FIREBASE_PROJECT_ID = "astronex-e7413"
    }

    private var appPrefs: android.content.SharedPreferences? = null
    private var appContextRef: Context? = null
    private var familyProfilesJob: Job? = null
    private var calculationsJob: Job? = null
    private var chatHistoryJob: Job? = null

    private val _firebaseUserId = MutableStateFlow<String?>(null)
    val firebaseUserId: StateFlow<String?> = _firebaseUserId.asStateFlow()

    private val _savedCalculations = MutableStateFlow<List<SavedCalculationDoc>>(emptyList())
    val savedCalculations: StateFlow<List<SavedCalculationDoc>> = _savedCalculations.asStateFlow()

    private val _chatSessionsHistory = MutableStateFlow<List<ChatSessionDoc>>(emptyList())
    val chatSessionsHistory: StateFlow<List<ChatSessionDoc>> = _chatSessionsHistory.asStateFlow()

    private val _cloudError = MutableStateFlow<String?>(null)
    val cloudError: StateFlow<String?> = _cloudError.asStateFlow()

    private val _entitlementSource = MutableStateFlow("none")
    val entitlementSource: StateFlow<String> = _entitlementSource.asStateFlow()

    private val _accountState = MutableStateFlow(AccountState.GUEST)
    val accountState: StateFlow<AccountState> = _accountState.asStateFlow()

    private val _entitlementTier = MutableStateFlow(EntitlementTier.FREE_ENTITLEMENT)
    val entitlementTier: StateFlow<EntitlementTier> = _entitlementTier.asStateFlow()

    // Explicit flag: Real Firebase Authentication is active ONLY when app/google-services.json is configured
    private val _isFirebaseAuthConnected = MutableStateFlow(false)
    val isFirebaseAuthConnected: StateFlow<Boolean> = _isFirebaseAuthConnected.asStateFlow()

    // Tracks whether the current authenticated session is a local seed/demo session vs real Firebase Auth
    private val _authSessionMode = MutableStateFlow("unauthenticated") // "unauthenticated" | "local_seed_demo" | "firebase_cloud"
    val authSessionMode: StateFlow<String> = _authSessionMode.asStateFlow()

    // Splash & Session state from app/page.tsx
    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _isGuestModeEntered = MutableStateFlow(false)
    val isGuestModeEntered: StateFlow<Boolean> = _isGuestModeEntered.asStateFlow()

    private val _isOnboarded = MutableStateFlow(true)
    val isOnboarded: StateFlow<Boolean> = _isOnboarded.asStateFlow()

    // Navigation state from components/layout/AppShell.tsx (12 NavTabs)
    private val _activeTab = MutableStateFlow(NavTab.HOME)
    val activeTab: StateFlow<NavTab> = _activeTab.asStateFlow()

    // Language state (15 languages)
    private val _language = MutableStateFlow(LanguageCode.EN)
    val language: StateFlow<LanguageCode> = _language.asStateFlow()

    // Auth state from lib/state/auth-context.tsx
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isAuthHydrated = MutableStateFlow(true)
    val isAuthHydrated: StateFlow<Boolean> = _isAuthHydrated.asStateFlow()

    private val _user = MutableStateFlow(SeedData.INITIAL_GUEST_USER)
    val user: StateFlow<UserProfile> = _user.asStateFlow()

    // Modals & explicit guest->profile migration state
    private val _showAuthModal = MutableStateFlow(false)
    val showAuthModal: StateFlow<Boolean> = _showAuthModal.asStateFlow()

    private val _authStartInSignUp = MutableStateFlow(false)
    val authStartInSignUp: StateFlow<Boolean> = _authStartInSignUp.asStateFlow()

    private val _authPromptReason = MutableStateFlow<String?>(null)
    val authPromptReason: StateFlow<String?> = _authPromptReason.asStateFlow()

    private val _showDashboardAuthDialog = MutableStateFlow(false)
    val showDashboardAuthDialog: StateFlow<Boolean> = _showDashboardAuthDialog.asStateFlow()

    private val _pendingDashboardNavigationAfterAuth = MutableStateFlow(false)
    val pendingDashboardNavigationAfterAuth: StateFlow<Boolean> = _pendingDashboardNavigationAfterAuth.asStateFlow()

    private val _showAdminAuthModal = MutableStateFlow(false)
    val showAdminAuthModal: StateFlow<Boolean> = _showAdminAuthModal.asStateFlow()

    private val _showAdminConsole = MutableStateFlow(false)
    val showAdminConsole: StateFlow<Boolean> = _showAdminConsole.asStateFlow()

    fun openAdminAuthModal() {
        _showAdminAuthModal.value = true
    }

    fun closeAdminAuthModal() {
        _showAdminAuthModal.value = false
    }

    fun openAdminConsole() {
        _showAdminConsole.value = true
    }

    fun closeAdminConsole() {
        _showAdminConsole.value = false
    }

    private val _hasUnsavedGuestChartEdits = MutableStateFlow(false)
    val hasUnsavedGuestChartEdits: StateFlow<Boolean> = _hasUnsavedGuestChartEdits.asStateFlow()

    private val _pendingGuestChartForSave = MutableStateFlow<BirthProfile?>(null)
    val pendingGuestChartForSave: StateFlow<BirthProfile?> = _pendingGuestChartForSave.asStateFlow()

    private val _showConfirmSaveGuestChartDialog = MutableStateFlow(false)
    val showConfirmSaveGuestChartDialog: StateFlow<Boolean> = _showConfirmSaveGuestChartDialog.asStateFlow()

    private val _emailVerificationFeedback = MutableStateFlow<String?>(null)
    val emailVerificationFeedback: StateFlow<String?> = _emailVerificationFeedback.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    // Astrology state from lib/state/astrology-context.tsx
    private val _activeProfile = MutableStateFlow(SeedData.EMPTY_BIRTH_PROFILE)
    val activeProfile: StateFlow<BirthProfile> = _activeProfile.asStateFlow()

    private val _hasGeneratedBirthChart = MutableStateFlow(false)
    val hasGeneratedBirthChart: StateFlow<Boolean> = _hasGeneratedBirthChart.asStateFlow()

    private val _openBlankBirthFormRequest = MutableStateFlow(false)
    val openBlankBirthFormRequest: StateFlow<Boolean> = _openBlankBirthFormRequest.asStateFlow()

    private val _chartSystem = MutableStateFlow("sidereal")
    val chartSystem: StateFlow<String> = _chartSystem.asStateFlow()

    private val _ayanamsa = MutableStateFlow("Chitra Paksha (Lahiri)")
    val ayanamsa: StateFlow<String> = _ayanamsa.asStateFlow()

    private val _houseSystemPref = MutableStateFlow("Whole Sign (Bhavartha)")
    val houseSystemPref: StateFlow<String> = _houseSystemPref.asStateFlow()

    private val _preferredChartStyle = MutableStateFlow("north")
    val preferredChartStyle: StateFlow<String> = _preferredChartStyle.asStateFlow()

    private val _natalChart = MutableStateFlow(
        AstrologyCalculator.calculateNatalChart(
            BirthProfile(
                id = "uninitialized",
                name = "",
                relation = "Self",
                birthDate = "2000-01-01",
                birthTime = "12:00",
                birthPlace = "",
                latitude = 0.0,
                longitude = 0.0,
                timezone = "UTC",
                gender = null
            ),
            "sidereal"
        )
    )
    val natalChart: StateFlow<NatalChart> = _natalChart.asStateFlow()

    private val _transits = MutableStateFlow<List<TransitEvent>>(emptyList())
    val transits: StateFlow<List<TransitEvent>> = _transits.asStateFlow()

    fun requestOpenBlankBirthChartForm() {
        _openBlankBirthFormRequest.value = true
        _activeTab.value = NavTab.CHARTS
    }

    fun consumeOpenBlankBirthChartForm() {
        _openBlankBirthFormRequest.value = false
    }

    // Consultants state from lib/state/consultant-context.tsx
    private val _specialists = MutableStateFlow(SeedData.AI_SPECIALISTS)
    val specialists: StateFlow<List<AISpecialist>> = _specialists.asStateFlow()

    private val _activeSpecialist = MutableStateFlow(SeedData.AI_SPECIALISTS.first())
    val activeSpecialist: StateFlow<AISpecialist> = _activeSpecialist.asStateFlow()

    // Cookie consent state from lib/cookies/cookie-manager.ts
    private val _hasCookieConsent = MutableStateFlow(false)
    val hasCookieConsent: StateFlow<Boolean> = _hasCookieConsent.asStateFlow()

    private val _analyticsConsent = MutableStateFlow(false)
    val analyticsConsent: StateFlow<Boolean> = _analyticsConsent.asStateFlow()

    // Last AI prompt sent from DiscoverScreen / Kundli / Dashboard
    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    // Persistent AI Chat session timer (15 minutes = 900 seconds), runs ONLY when active
    private val _aiChatTimerSeconds = MutableStateFlow(900)
    val aiChatTimerSeconds: StateFlow<Int> = _aiChatTimerSeconds.asStateFlow()

    private var aiChatTimerJob: Job? = null

    fun startAiChatTimer() {
        if (aiChatTimerJob?.isActive == true) return
        aiChatTimerJob = viewModelScope.launch(Dispatchers.Default) {
            var lastTickMillis = System.currentTimeMillis()
            while (isActive && _aiChatTimerSeconds.value > 0) {
                delay(1000L)
                val nowMillis = System.currentTimeMillis()
                val elapsedSeconds = ((nowMillis - lastTickMillis) / 1000L).toInt()
                if (elapsedSeconds > 0) {
                    _aiChatTimerSeconds.value = (_aiChatTimerSeconds.value - elapsedSeconds).coerceAtLeast(0)
                    lastTickMillis += elapsedSeconds * 1000L
                }
            }
        }
    }

    fun pauseAiChatTimer() {
        aiChatTimerJob?.cancel()
        aiChatTimerJob = null
    }

    private fun recalculateAccountEntitlementState() {
        val state = FeatureAccessPolicy.resolveAccountState(
            isAuthenticated = _isAuthenticated.value,
            isPremiumVerified = _user.value.isPremium
        )
        _accountState.value = state
        _entitlementTier.value = FeatureAccessPolicy.resolveEntitlement(state)
    }

    private fun serializeProfiles(profiles: List<BirthProfile>): String {
        val arr = org.json.JSONArray()
        profiles.forEach { p ->
            val obj = org.json.JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("relation", p.relation)
            obj.put("birthDate", p.birthDate)
            obj.put("birthTime", p.birthTime)
            obj.put("birthPlace", p.birthPlace)
            obj.put("latitude", p.latitude)
            obj.put("longitude", p.longitude)
            obj.put("timezone", p.timezone)
            if (!p.gender.isNullOrBlank()) obj.put("gender", p.gender)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeProfiles(rawJson: String?): List<BirthProfile>? {
        if (rawJson.isNullOrBlank()) return null
        return try {
            val arr = org.json.JSONArray(rawJson)
            val list = mutableListOf<BirthProfile>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    BirthProfile(
                        id = obj.optString("id", "profile_$i"),
                        name = obj.optString("name", ""),
                        relation = obj.optString("relation", "Self"),
                        birthDate = obj.optString("birthDate", ""),
                        birthTime = obj.optString("birthTime", ""),
                        birthPlace = obj.optString("birthPlace", ""),
                        latitude = obj.optDouble("latitude", 0.0),
                        longitude = obj.optDouble("longitude", 0.0),
                        timezone = obj.optString("timezone", ""),
                        gender = obj.optString("gender").takeIf { it.isNotBlank() }
                    )
                )
            }
            if (list.isEmpty()) null else list
        } catch (_: Exception) {
            null
        }
    }

    private fun persistProfilesState() {
        // Strict Guest Privacy: Guests NEVER write profile records to local SharedPreferences.
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        appPrefs?.edit()
            ?.putString(KEY_SAVED_PROFILES, serializeProfiles(_user.value.savedProfiles))
            ?.putString(KEY_ACTIVE_PROFILE_ID, _activeProfile.value.id)
            ?.apply()
    }

    private fun clearLocalUserCaches(
        prefs: android.content.SharedPreferences,
        markSignedOut: Boolean? = null
    ) {
        val preserveKeys = setOf(
            KEY_COOKIE_CONSENT,
            KEY_ANALYTICS_CONSENT,
            KEY_LANGUAGE,
            KEY_SESSION_ACTIVE,
            KEY_ONBOARDED_V1,
            KEY_EMAIL_SIGNIN_PENDING
        )
        val editor = prefs.edit()
        prefs.all.keys
            .filter { (it.startsWith("astronex_") || it.startsWith("astrorashi_")) && it !in preserveKeys }
            .forEach { key -> editor.remove(key) }
        if (markSignedOut != null) {
            editor.putBoolean(KEY_SIGNED_OUT, markSignedOut)
        }
        editor.apply()
    }

    private fun clearLocalAvatarFiles(context: Context?) {
        val dir = context?.filesDir?.let { File(it, "avatars") } ?: return
        if (dir.exists()) {
            dir.listFiles()?.forEach { file ->
                try {
                    file.delete()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun hydrateFromPrefs(context: Context) {
        appContextRef = context.applicationContext
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        appPrefs = prefs
        // Strict Guest Zero-Persistence: Only hydrate privacy/cookie consent on cold start.
        // Never restore fake local_seed_demo profiles or previous user PII for unauthenticated Guests.
        _hasCookieConsent.value = prefs.getBoolean(KEY_COOKIE_CONSENT, false)
        _analyticsConsent.value = prefs.getBoolean(KEY_ANALYTICS_CONSENT, false)
        val savedLangCode = prefs.getString(KEY_LANGUAGE, null)
        if (!savedLangCode.isNullOrBlank()) {
            val restoredLang = LanguageCode.entries.find {
                it.code.equals(savedLangCode, ignoreCase = true)
            } ?: LanguageCode.EN
            _language.value = restoredLang
            _user.value = _user.value.copy(language = restoredLang)
        }

        if (!FirebaseRepository.isFirebaseConfigured(context) ||
            FirebaseRepository.currentSignedInUidOrNull(context) == null
        ) {
            clearLocalUserCaches(prefs, markSignedOut = null)
        }
        recalculateAccountEntitlementState()
        initFirebase(context)
    }

    fun initFirebase(context: Context) {
        val appCtx = context.applicationContext
        val configured = FirebaseRepository.isFirebaseConfigured(appCtx)
        if (!configured) {
            _isFirebaseAuthConnected.value = false
            return
        }
        FirebaseRepository.attachAuthStateListener(
            context = appCtx,
            onAuthenticated = { fbUser ->
                if (fbUser.isAnonymous) {
                    stopCloudObservers()
                    resetSessionToCleanGuest(appCtx, markSignedOut = null)
                    return@attachAuthStateListener
                }
                _isFirebaseAuthConnected.value = true
                _firebaseUserId.value = fbUser.uid
                _cloudError.value = null
                appPrefs?.edit()?.putBoolean(KEY_SIGNED_OUT, false)?.apply()

                if (_hasUnsavedGuestChartEdits.value) {
                    _pendingGuestChartForSave.value = _activeProfile.value
                    _showConfirmSaveGuestChartDialog.value = true
                }

                viewModelScope.launch {
                    val bundle = FirebaseRepository.loadUserBundleFromFirestore(appCtx, fbUser)
                    val baseProfile = bundle?.userProfile ?: UserProfile(
                        id = fbUser.uid,
                        name = fbUser.displayName?.ifBlank { null } ?: "",
                        email = fbUser.email ?: "",
                        phone = fbUser.phoneNumber ?: "",
                        avatar = fbUser.photoUrl?.toString(),
                        birthProfile = SeedData.EMPTY_BIRTH_PROFILE,
                        savedProfiles = emptyList(),
                        language = LanguageCode.EN,
                        isEmailVerified = fbUser.isEmailVerified
                    )
                    if (bundle != null) {
                        _language.value = bundle.userProfile.language
                        _chartSystem.value = bundle.astrologySystem
                        _ayanamsa.value = bundle.ayanamsa
                        _houseSystemPref.value = bundle.houseSystem
                        _preferredChartStyle.value = bundle.preferredChartStyle
                        _notificationsEnabled.value = bundle.userProfile.notificationsEnabled
                        _analyticsConsent.value = bundle.analyticsConsent
                    }
                    val merged = baseProfile.copy(
                        isPremium = _user.value.isPremium,
                        isAdFree = _user.value.isAdFree,
                        planTier = _user.value.planTier,
                        subscriptionPlan = _user.value.subscriptionPlan,
                        isEmailVerified = fbUser.isEmailVerified
                    )
                    setAuthenticatedUser(merged, "firebase_cloud", navigateToDashboard = true)
                    startCloudObservers(appCtx, fbUser.uid)
                    refreshChatSessionsHistory(appCtx)
                }
            },
            onSignedOut = {
                stopCloudObservers()
                if (_authSessionMode.value == "firebase_cloud") {
                    resetSessionToCleanGuest(appCtx, markSignedOut = null)
                }
            }
        )
        val signedOut = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SIGNED_OUT, false)
        if (!signedOut) {
            viewModelScope.launch {
                FirebaseRepository.attemptSilentGoogleSignIn(appCtx)
            }
        }
    }

    private fun startCloudObservers(context: Context, uid: String) {
        stopCloudObservers()
        familyProfilesJob = viewModelScope.launch {
            FirebaseRepository.observeFamilyProfiles(context, uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    _cloudError.value = rootError.localizedMessage ?: "Failed to sync family profiles."
                }
                .collect { profiles ->
                    if (profiles.isNotEmpty()) {
                        _user.value = _user.value.copy(savedProfiles = profiles)
                        if (profiles.none { it.id == _activeProfile.value.id }) {
                            val nextActive = profiles.first()
                            _activeProfile.value = nextActive
                            if (SeedData.isRealCalculatedBirthProfile(nextActive)) {
                                _hasGeneratedBirthChart.value = true
                                recalculateChart(nextActive, _chartSystem.value)
                            } else {
                                _hasGeneratedBirthChart.value = false
                                _transits.value = emptyList()
                            }
                        }
                        persistProfilesState()
                    }
                }
        }
        calculationsJob = viewModelScope.launch {
            FirebaseRepository.observeCalculations(context, uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    _cloudError.value = rootError.localizedMessage ?: "Failed to sync saved calculations."
                }
                .collect { calcs ->
                    _savedCalculations.value = calcs
                }
        }
    }

    private fun stopCloudObservers() {
        familyProfilesJob?.cancel()
        familyProfilesJob = null
        calculationsJob?.cancel()
        calculationsJob = null
        chatHistoryJob?.cancel()
        chatHistoryJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopCloudObservers()
        appContextRef?.let { FirebaseRepository.detachAuthStateListener(it) }
    }

    fun finishSplash(context: Context? = null) {
        _showSplash.value = false
        if (_isAuthenticated.value && (_activeTab.value == NavTab.HOME || _activeTab.value == NavTab.DISCOVER)) {
            _activeTab.value = NavTab.DASHBOARD
        }
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_SESSION_ACTIVE, true)
            ?.putBoolean(KEY_ONBOARDED_V1, true)
            ?.apply()
    }

    fun enterGuestMode() {
        _isGuestModeEntered.value = true
        _activeTab.value = NavTab.HOME
    }

    fun isDashboardAuthorized(context: Context? = appContextRef): Boolean {
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return false
        if (_authSessionMode.value == "firebase_cloud") {
            val ctx = context ?: appContextRef
            if (ctx != null && !FirebaseRepository.isPermanentlySignedIn(ctx)) {
                return false
            }
        }
        return FeatureAccessPolicy.canAccessDashboard(
            isAuthenticated = _isAuthenticated.value,
            isAnonymousSession = false
        )
    }

    // Exact route transition rules from AppShell.tsx lines 45-64 with strict Dashboard gate
    fun setActiveTab(tab: NavTab) {
        if (tab == NavTab.DASHBOARD && !isDashboardAuthorized()) {
            _showDashboardAuthDialog.value = true
            return
        }
        _activeTab.value = tab
    }

    fun dismissDashboardAuthDialog() {
        _showDashboardAuthDialog.value = false
        _pendingDashboardNavigationAfterAuth.value = false
    }

    fun requestDashboardSignIn() {
        _showDashboardAuthDialog.value = false
        _pendingDashboardNavigationAfterAuth.value = true
        openAuthModal(
            reason = "Create your free AstroRashi account or sign in to unlock your personalized dashboard, birth chart information, astrology insights, and account features.",
            startInSignUp = false
        )
    }

    fun requestDashboardCreateAccount() {
        _showDashboardAuthDialog.value = false
        _pendingDashboardNavigationAfterAuth.value = true
        openAuthModal(
            reason = "Create your free AstroRashi account or sign in to unlock your personalized dashboard, birth chart information, astrology insights, and account features.",
            startInSignUp = true
        )
    }

    fun setLanguage(lang: LanguageCode, context: Context? = null) {
        _language.value = lang
        _user.value = _user.value.copy(language = lang)
        val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: appPrefs
        prefs?.edit()?.putString(KEY_LANGUAGE, lang.code)?.apply()
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        val ctx = context?.applicationContext ?: appContextRef
        if (ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch {
                FirebaseRepository.updateUserPreferences(ctx, preferredLanguage = lang.code)
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean, context: Context? = null) {
        _notificationsEnabled.value = enabled
        _user.value = _user.value.copy(notificationsEnabled = enabled)
        if (!_isAuthenticated.value || _authSessionMode.value != "firebase_cloud") return
        val ctx = context?.applicationContext ?: appContextRef ?: return
        viewModelScope.launch {
            FirebaseRepository.updateUserPreferences(ctx, notificationsEnabled = enabled)
        }
    }

    fun openAuthModal(reason: String? = null, startInSignUp: Boolean = false) {
        _authPromptReason.value = reason
        _authStartInSignUp.value = startInSignUp
        _showAuthModal.value = true
    }

    fun openAuthModalForBirthChart(startInSignUp: Boolean = false) {
        openAuthModal(
            reason = "Sign in or create a free account to unlock your complete Birth Chart interpretation and PDF.",
            startInSignUp = startInSignUp
        )
    }

    fun openAuthModalForReports(startInSignUp: Boolean = false) {
        openAuthModal(
            reason = "Create your free AstroRashi account or sign in to explore your personalized astrology reports, detailed analysis, and deeper insights.",
            startInSignUp = startInSignUp
        )
    }

    fun closeAuthModal() {
        _showAuthModal.value = false
        _authPromptReason.value = null
        _authStartInSignUp.value = false
        if (!_isAuthenticated.value) {
            _pendingDashboardNavigationAfterAuth.value = false
        }
    }

    /**
     * Original AuthContext method: sendEmailSignInLink(email)
     */
    fun sendEmailSignInLink(email: String, context: Context? = null): AuthActionResponse {
        val clean = email.trim().lowercase()
        if (clean.isEmpty() || !clean.contains("@")) {
            return AuthActionResponse(
                success = false,
                error = "Please enter a valid email address."
            )
        }
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putString(KEY_EMAIL_SIGNIN_PENDING, clean)
            ?.apply()

        if (!_isFirebaseAuthConnected.value) {
            return AuthActionResponse(
                success = false,
                error = "Firebase Passwordless Email Link (project $ORIGINAL_FIREBASE_PROJECT_ID) is pending native Android Firebase Auth connection.",
                code = "auth/pending-native-firebase",
                isPendingFirebaseProvisioning = true
            )
        }
        return AuthActionResponse(success = true)
    }

    fun socialLogin(provider: String): AuthActionResponse {
        if (provider == "google") {
            if (!_isFirebaseAuthConnected.value) {
                return AuthActionResponse(
                    success = false,
                    error = "Firebase Google Sign-In (project $ORIGINAL_FIREBASE_PROJECT_ID) is pending native Android Firebase Auth & CredentialManager connection.",
                    code = "auth/pending-native-firebase",
                    isPendingFirebaseProvisioning = true
                )
            }
        }
        return AuthActionResponse(
            success = false,
            error = "Sign-in provider '$provider' is pending native Firebase Auth connection.",
            isPendingFirebaseProvisioning = true
        )
    }

    private fun capturePendingGuestChartBeforeSignIn() {
        if (_hasUnsavedGuestChartEdits.value && _pendingGuestChartForSave.value == null) {
            _pendingGuestChartForSave.value = _activeProfile.value
            _showConfirmSaveGuestChartDialog.value = true
        }
    }

    suspend fun firebaseEmailLoginAsync(context: Context, email: String, password: String): AuthActionResponse {
        if (!FirebaseRepository.isFirebaseConfigured(context)) {
            return AuthActionResponse(success = false, error = "Firebase is not configured.")
        }
        capturePendingGuestChartBeforeSignIn()
        val res = FirebaseRepository.signInWithEmailPassword(context, email, password)
        return res.fold(
            onSuccess = { fbUser ->
                _isFirebaseAuthConnected.value = true
                _firebaseUserId.value = fbUser.uid
                appPrefs?.edit()?.putBoolean(KEY_SIGNED_OUT, false)?.apply()
                val bundle = FirebaseRepository.loadUserBundleFromFirestore(context, fbUser)
                val cloudProfile = bundle?.userProfile ?: UserProfile(
                    id = fbUser.uid,
                    name = fbUser.displayName?.ifBlank { null } ?: email.substringBefore('@'),
                    email = fbUser.email ?: email,
                    birthProfile = SeedData.EMPTY_BIRTH_PROFILE,
                    savedProfiles = emptyList(),
                    language = _language.value,
                    isEmailVerified = fbUser.isEmailVerified
                )
                val merged = cloudProfile.copy(
                    isPremium = _user.value.isPremium,
                    isAdFree = _user.value.isAdFree,
                    planTier = _user.value.planTier,
                    subscriptionPlan = _user.value.subscriptionPlan,
                    isEmailVerified = fbUser.isEmailVerified
                )
                setAuthenticatedUser(merged, sessionMode = "firebase_cloud", navigateToDashboard = true)
                startCloudObservers(context.applicationContext, fbUser.uid)
                refreshChatSessionsHistory(context.applicationContext)
                AdsManager.recordAuthTransition()
                closeAuthModal()
                AuthActionResponse(success = true)
            },
            onFailure = { err ->
                AuthActionResponse(success = false, error = err.localizedMessage ?: "Sign in failed.")
            }
        )
    }

    suspend fun firebaseEmailRegisterAsync(
        context: Context,
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): AuthActionResponse {
        if (!FirebaseRepository.isFirebaseConfigured(context)) {
            return AuthActionResponse(success = false, error = "Firebase is not configured.")
        }
        capturePendingGuestChartBeforeSignIn()
        val res = FirebaseRepository.signUpWithEmailPassword(context, name, email, password, confirmPassword)
        return res.fold(
            onSuccess = { fbUser ->
                _isFirebaseAuthConnected.value = true
                _firebaseUserId.value = fbUser.uid
                appPrefs?.edit()?.putBoolean(KEY_SIGNED_OUT, false)?.apply()
                val bundle = FirebaseRepository.loadUserBundleFromFirestore(context, fbUser)
                val cloudProfile = bundle?.userProfile ?: UserProfile(
                    id = fbUser.uid,
                    name = name.ifBlank { fbUser.displayName ?: email.substringBefore('@') },
                    email = fbUser.email ?: email,
                    birthProfile = SeedData.EMPTY_BIRTH_PROFILE,
                    savedProfiles = emptyList(),
                    language = _language.value,
                    isEmailVerified = fbUser.isEmailVerified
                )
                val merged = cloudProfile.copy(
                    isPremium = _user.value.isPremium,
                    isAdFree = _user.value.isAdFree,
                    planTier = _user.value.planTier,
                    subscriptionPlan = _user.value.subscriptionPlan,
                    isEmailVerified = fbUser.isEmailVerified
                )
                setAuthenticatedUser(merged, sessionMode = "firebase_cloud", navigateToDashboard = true)
                startCloudObservers(context.applicationContext, fbUser.uid)
                refreshChatSessionsHistory(context.applicationContext)
                AdsManager.recordAuthTransition()
                closeAuthModal()
                AuthActionResponse(success = true)
            },
            onFailure = { err ->
                AuthActionResponse(success = false, error = err.localizedMessage ?: "Registration failed.")
            }
        )
    }

    suspend fun sendPasswordResetAsync(context: Context, email: String): AuthActionResponse {
        if (!FirebaseRepository.isFirebaseConfigured(context)) {
            return AuthActionResponse(success = false, error = "Firebase is not configured.")
        }
        val res = FirebaseRepository.sendPasswordReset(context, email)
        return res.fold(
            onSuccess = { AuthActionResponse(success = true) },
            onFailure = { err -> AuthActionResponse(success = false, error = err.localizedMessage ?: "Password reset failed.") }
        )
    }

    suspend fun sendEmailSignInLinkAsync(email: String, context: Context): AuthActionResponse {
        val clean = email.trim().lowercase()
        if (clean.isEmpty() || !clean.contains("@")) {
            return AuthActionResponse(success = false, error = "Please enter a valid email address.")
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EMAIL_SIGNIN_PENDING, clean)
            .apply()
        return if (FirebaseRepository.isFirebaseConfigured(context)) {
            FirebaseRepository.sendEmailSignInLink(context, clean)
        } else {
            sendEmailSignInLink(clean, context)
        }
    }

    suspend fun signInWithGoogleAsync(activity: Activity): AuthActionResponse {
        if (!FirebaseRepository.isFirebaseConfigured(activity)) {
            return socialLogin("google")
        }
        capturePendingGuestChartBeforeSignIn()
        val res = FirebaseRepository.signInWithGoogle(activity)
        return res.fold(
            onSuccess = { fbUser ->
                _isFirebaseAuthConnected.value = true
                _firebaseUserId.value = fbUser.uid
                appPrefs?.edit()?.putBoolean(KEY_SIGNED_OUT, false)?.apply()
                val bundle = FirebaseRepository.loadUserBundleFromFirestore(activity, fbUser)
                val cloudProfile = bundle?.userProfile ?: UserProfile(
                    id = fbUser.uid,
                    name = fbUser.displayName?.ifBlank { null } ?: "",
                    email = fbUser.email ?: "",
                    avatar = fbUser.photoUrl?.toString(),
                    birthProfile = SeedData.EMPTY_BIRTH_PROFILE,
                    savedProfiles = emptyList(),
                    language = _language.value,
                    isEmailVerified = fbUser.isEmailVerified
                )
                val merged = cloudProfile.copy(
                    isPremium = _user.value.isPremium,
                    isAdFree = _user.value.isAdFree,
                    planTier = _user.value.planTier,
                    subscriptionPlan = _user.value.subscriptionPlan,
                    isEmailVerified = fbUser.isEmailVerified
                )
                setAuthenticatedUser(merged, sessionMode = "firebase_cloud", navigateToDashboard = true)
                startCloudObservers(activity.applicationContext, fbUser.uid)
                refreshChatSessionsHistory(activity.applicationContext)
                AdsManager.recordAuthTransition()
                closeAuthModal()
                AuthActionResponse(success = true)
            },
            onFailure = { err ->
                AuthActionResponse(
                    success = false,
                    error = err.localizedMessage ?: "Google sign-in failed."
                )
            }
        )
    }

    fun demoLogin(context: Context? = null) {
        if (context != null) {
            appPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        setAuthenticatedUser(
            profile = SeedData.INITIAL_USER,
            sessionMode = "local_seed_demo",
            navigateToDashboard = true
        )
        AdsManager.recordAuthTransition()
        closeAuthModal()
        appPrefs?.edit()
            ?.putBoolean(KEY_SIGNED_OUT, false)
            ?.apply()
        persistProfilesState()
    }

    fun signInAsDemoArya(context: Context? = null) {
        demoLogin(context)
    }

    private fun setAuthenticatedUser(
        profile: UserProfile,
        sessionMode: String,
        navigateToDashboard: Boolean
    ) {
        val previousUid = _user.value.id
        if (previousUid.isNotBlank() && previousUid != profile.id) {
            BirthChartPdfGenerator.clearPrivatePdfCache(appContextRef, previousUid)
            LifeReportPdfGenerator.clearPrivatePdfCache(appContextRef, previousUid)
            LifeReportDocGenerator.clearPrivateDocCache(appContextRef, previousUid)
            KundliMatchPdfGenerator.clearPrivatePdfCache(appContextRef, previousUid)
        }
        val preserveGuestChartOnChartsTab = !_isAuthenticated.value &&
            _activeTab.value == NavTab.CHARTS &&
            _hasGeneratedBirthChart.value &&
            SeedData.isRealCalculatedBirthProfile(_activeProfile.value)
        val preservedProfile = _activeProfile.value
        val preservedChart = _natalChart.value
        val preservedSystem = _chartSystem.value

        _user.value = profile
        _isAuthenticated.value = true
        _isGuestModeEntered.value = false
        _authSessionMode.value = sessionMode
        _notificationsEnabled.value = profile.notificationsEnabled

        if (preserveGuestChartOnChartsTab) {
            // Keep the guest's entered birth details and calculated chart seamlessly unlocked on ChartsScreen.
            _activeProfile.value = preservedProfile
            _natalChart.value = preservedChart
            _chartSystem.value = preservedSystem
            _hasGeneratedBirthChart.value = true
        } else {
            _activeProfile.value = profile.birthProfile
            if (SeedData.isRealCalculatedBirthProfile(profile.birthProfile)) {
                _hasGeneratedBirthChart.value = true
                recalculateChart(profile.birthProfile, _chartSystem.value)
            } else {
                _hasGeneratedBirthChart.value = false
                _transits.value = emptyList()
            }
        }
        recalculateAccountEntitlementState()
        if (navigateToDashboard &&
            (_pendingDashboardNavigationAfterAuth.value ||
                _activeTab.value == NavTab.HOME ||
                _activeTab.value == NavTab.DISCOVER)
        ) {
            _activeTab.value = NavTab.DASHBOARD
        }
        _pendingDashboardNavigationAfterAuth.value = false
        _showDashboardAuthDialog.value = false
    }

    private fun resetSessionToCleanGuest(
        context: Context? = null,
        markSignedOut: Boolean? = true
    ) {
        stopCloudObservers()
        val keepBilling = _entitlementSource.value == "play_billing"
        val billingPrem = if (keepBilling) _user.value.isPremium else false
        val billingAdFree = if (keepBilling) _user.value.isAdFree else false

        _isAuthenticated.value = false
        _isGuestModeEntered.value = false
        _isFirebaseAuthConnected.value = false
        _firebaseUserId.value = null
        _authSessionMode.value = "unauthenticated"
        _savedCalculations.value = emptyList()
        _chatSessionsHistory.value = emptyList()
        _cloudError.value = null
        _pendingAiPrompt.value = null
        _hasUnsavedGuestChartEdits.value = false
        _pendingGuestChartForSave.value = null
        _showConfirmSaveGuestChartDialog.value = false
        _showDashboardAuthDialog.value = false
        _pendingDashboardNavigationAfterAuth.value = false
        _authPromptReason.value = null
        _emailVerificationFeedback.value = null
        val preservedLang = _language.value
        _chartSystem.value = "sidereal"
        _ayanamsa.value = "Chitra Paksha (Lahiri)"
        _houseSystemPref.value = "Whole Sign (Bhavartha)"
        _preferredChartStyle.value = "north"
        _notificationsEnabled.value = true

        _user.value = SeedData.INITIAL_GUEST_USER.copy(
            isPremium = billingPrem,
            isAdFree = billingAdFree,
            planTier = if (billingPrem) PlanTier.PREMIUM else PlanTier.FREE,
            subscriptionPlan = if (billingPrem) "premium_monthly" else "free",
            language = preservedLang
        )
        _activeProfile.value = SeedData.EMPTY_BIRTH_PROFILE
        _hasGeneratedBirthChart.value = false
        _openBlankBirthFormRequest.value = false
        _transits.value = emptyList()
        recalculateAccountEntitlementState()

        val prefs = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: appPrefs
        if (prefs != null) {
            clearLocalUserCaches(prefs, markSignedOut = markSignedOut)
        }
        clearLocalAvatarFiles(context ?: appContextRef)
        val cacheCtx = context ?: appContextRef
        BirthChartPdfGenerator.clearPrivatePdfCache(cacheCtx)
        LifeReportPdfGenerator.clearPrivatePdfCache(cacheCtx)
        LifeReportDocGenerator.clearPrivateDocCache(cacheCtx)
        KundliMatchPdfGenerator.clearPrivatePdfCache(cacheCtx)
    }

    fun logout(context: Context? = null) {
        val wasCloud = _authSessionMode.value == "firebase_cloud"
        val ctx = context?.applicationContext ?: appContextRef
        resetSessionToCleanGuest(ctx, markSignedOut = true)
        AdsManager.recordAuthTransition()
        _activeTab.value = NavTab.HOME
        if (ctx != null && wasCloud) {
            viewModelScope.launch { FirebaseRepository.signOut(ctx) }
        }
    }

    suspend fun deleteAccountDetailed(context: Context): FirebaseRepository.DeleteCloudOutcome {
        val outcome = FirebaseRepository.deleteAccountDetailed(context)
        if (outcome is FirebaseRepository.DeleteCloudOutcome.Deleted ||
            outcome is FirebaseRepository.DeleteCloudOutcome.NoCloudAccount
        ) {
            resetSessionToCleanGuest(context, markSignedOut = true)
            AdsManager.recordAuthTransition()
            _activeTab.value = NavTab.HOME
        }
        return outcome
    }

    suspend fun reauthenticateWithPasswordAndDelete(
        context: Context,
        password: String
    ): FirebaseRepository.DeleteCloudOutcome {
        val reauthRes = FirebaseRepository.reauthenticateWithPassword(context, password)
        if (reauthRes.isFailure) {
            return FirebaseRepository.DeleteCloudOutcome.Error(
                reauthRes.exceptionOrNull()?.localizedMessage ?: "Password verification failed."
            )
        }
        return deleteAccountDetailed(context)
    }

    suspend fun reauthenticateWithGoogleAndDelete(activity: Activity): FirebaseRepository.DeleteCloudOutcome {
        val reauthRes = FirebaseRepository.reauthenticateWithGoogle(activity)
        if (reauthRes.isFailure) {
            return FirebaseRepository.DeleteCloudOutcome.Error(
                reauthRes.exceptionOrNull()?.localizedMessage ?: "Google verification failed."
            )
        }
        return deleteAccountDetailed(activity)
    }

    suspend fun deleteAccountAndData(context: Context): Pair<Boolean, String> {
        return when (val outcome = deleteAccountDetailed(context)) {
            is FirebaseRepository.DeleteCloudOutcome.Deleted -> {
                true to "Your Firebase account, Firestore profiles, and local device records have been permanently deleted."
            }
            is FirebaseRepository.DeleteCloudOutcome.NoCloudAccount -> {
                true to "All local records have been cleared."
            }
            is FirebaseRepository.DeleteCloudOutcome.RequiresRecentLogin -> {
                false to outcome.message
            }
            is FirebaseRepository.DeleteCloudOutcome.Error -> {
                false to outcome.message
            }
        }
    }

    // Guest runtime editing & explicit post-login save confirmation
    fun updateActiveBirthDetails(
        name: String,
        relation: String,
        birthDate: String,
        birthTime: String,
        birthPlace: String,
        latitude: Double,
        longitude: Double,
        timezone: String,
        gender: String? = null
    ) {
        val current = _activeProfile.value
        val safeId = current.id.ifBlank { "profile_${System.currentTimeMillis()}" }
        val updated = current.copy(
            id = safeId,
            name = name.trim(),
            relation = relation.trim().ifBlank { "Self" },
            birthDate = birthDate.trim(),
            birthTime = birthTime.trim(),
            birthPlace = birthPlace.trim(),
            latitude = latitude.coerceIn(-90.0, 90.0),
            longitude = longitude.coerceIn(-180.0, 180.0),
            timezone = timezone.trim(),
            gender = gender?.trim()?.takeIf { it.isNotBlank() }
        )

        val valid = SeedData.isRealCalculatedBirthProfile(updated)
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") {
            _activeProfile.value = updated
            val nextList = if (_user.value.savedProfiles.any { it.id == updated.id }) {
                _user.value.savedProfiles.map { if (it.id == updated.id) updated else it }
            } else {
                listOf(updated)
            }
            _user.value = _user.value.copy(birthProfile = updated, savedProfiles = nextList)
            _hasUnsavedGuestChartEdits.value = true
            _hasGeneratedBirthChart.value = valid
            if (valid) {
                recalculateChart(updated, _chartSystem.value)
            } else {
                _transits.value = emptyList()
            }
        } else {
            val updatedList = if (_user.value.savedProfiles.any { it.id == updated.id }) {
                _user.value.savedProfiles.map { if (it.id == updated.id) updated else it }
            } else {
                _user.value.savedProfiles + updated
            }
            _user.value = _user.value.copy(birthProfile = updated, savedProfiles = updatedList)
            _activeProfile.value = updated
            _hasGeneratedBirthChart.value = valid
            if (valid) {
                recalculateChart(updated, _chartSystem.value)
            } else {
                _transits.value = emptyList()
            }
            persistProfilesState()
            val uid = _firebaseUserId.value
            val ctx = appContextRef
            if (uid != null && ctx != null && _authSessionMode.value == "firebase_cloud") {
                viewModelScope.launch { FirebaseRepository.syncBirthProfile(ctx, uid, updated) }
            }
        }
    }

    fun requestSaveCurrentChartToProfile(context: Context): String? {
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") {
            _hasUnsavedGuestChartEdits.value = true
            _pendingGuestChartForSave.value = _activeProfile.value
            openAuthModal(
                "Create a free AstroRashi account or sign in to securely save your birth chart and access it again later."
            )
            return null
        }
        val uid = _firebaseUserId.value
        val active = _activeProfile.value
        persistProfilesState()
        if (uid != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch {
                FirebaseRepository.syncBirthProfile(context.applicationContext, uid, active)
            }
        }
        return "Birth chart for ${active.name} saved to your AstroRashi profile."
    }

    fun confirmSaveGuestChartToProfile(context: Context) {
        val guestChart = _pendingGuestChartForSave.value ?: return
        val uid = _firebaseUserId.value
        val safeId = if (guestChart.id == SeedData.INITIAL_GUEST_PROFILE.id) {
            "profile_${System.currentTimeMillis()}"
        } else {
            guestChart.id
        }
        val toSave = guestChart.copy(id = safeId)
        val updatedProfiles = (_user.value.savedProfiles.filter { it.id != toSave.id } + toSave)
        _user.value = _user.value.copy(birthProfile = toSave, savedProfiles = updatedProfiles)
        _activeProfile.value = toSave
        recalculateChart(toSave, _chartSystem.value)
        persistProfilesState()

        _hasUnsavedGuestChartEdits.value = false
        _pendingGuestChartForSave.value = null
        _showConfirmSaveGuestChartDialog.value = false

        if (uid != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch {
                FirebaseRepository.syncBirthProfile(context.applicationContext, uid, toSave)
            }
        }
    }

    fun dismissSaveGuestChartDialog() {
        _hasUnsavedGuestChartEdits.value = false
        _pendingGuestChartForSave.value = null
        _showConfirmSaveGuestChartDialog.value = false
    }

    suspend fun updatePersonalProfile(
        context: Context,
        name: String,
        phone: String,
        gender: String,
        avatarUrl: String? = _user.value.avatar
    ): Result<Unit> {
        if (!_isAuthenticated.value) {
            return Result.failure(IllegalStateException("Sign in to save personal details."))
        }
        val cleanName = name.trim().ifBlank { _user.value.name }.take(80)
        val cleanPhone = phone.trim().take(32)
        val cleanGender = gender.trim().take(32)
        _user.value = _user.value.copy(
            name = cleanName,
            phone = cleanPhone,
            gender = cleanGender,
            avatar = avatarUrl
        )
        return if (_authSessionMode.value == "firebase_cloud") {
            FirebaseRepository.updateUserPreferences(
                context = context.applicationContext,
                displayName = cleanName,
                phone = cleanPhone,
                gender = cleanGender,
                avatarUrl = avatarUrl
            )
        } else {
            Result.success(Unit)
        }
    }

    suspend fun resendVerificationEmail(context: Context) {
        val res = FirebaseRepository.sendEmailVerification(context)
        _emailVerificationFeedback.value = res.fold(
            onSuccess = { "Verification email sent to ${_user.value.email}. Check your inbox and tap Refresh Status." },
            onFailure = { err -> err.localizedMessage ?: "Failed to send verification email." }
        )
    }

    suspend fun refreshEmailVerificationStatus(context: Context) {
        val res = FirebaseRepository.reloadCurrentUser(context)
        res.fold(
            onSuccess = { fbUser ->
                val verified = fbUser?.isEmailVerified ?: false
                _user.value = _user.value.copy(isEmailVerified = verified)
                _emailVerificationFeedback.value = if (verified) {
                    "Email address verified."
                } else {
                    "Email is still unverified. Click the link in your inbox, then refresh again."
                }
            },
            onFailure = { err ->
                _emailVerificationFeedback.value = err.localizedMessage ?: "Unable to refresh verification status."
            }
        )
    }

    fun refreshChatSessionsHistory(context: Context) {
        if (!_isAuthenticated.value || _authSessionMode.value != "firebase_cloud") {
            _chatSessionsHistory.value = emptyList()
            return
        }
        chatHistoryJob?.cancel()
        chatHistoryJob = viewModelScope.launch {
            val res = FirebaseRepository.loadChatSessions(context.applicationContext, sessionType = null, maxRecords = 30)
            res.onSuccess { list ->
                _chatSessionsHistory.value = list
            }
        }
    }

    suspend fun deleteChatSessionFromCloud(context: Context, sessionId: String): Result<Unit> {
        if (!_isAuthenticated.value || _authSessionMode.value != "firebase_cloud") {
            return Result.failure(IllegalStateException("Not signed in."))
        }
        val res = FirebaseRepository.deleteChatSession(context.applicationContext, sessionId)
        if (res.isSuccess) {
            _chatSessionsHistory.value = _chatSessionsHistory.value.filterNot { it.id == sessionId }
        }
        return res
    }

    fun switchBirthProfile(profileId: String) {
        val found = _user.value.savedProfiles.find { it.id == profileId } ?: return
        _activeProfile.value = found
        val valid = SeedData.isRealCalculatedBirthProfile(found)
        _hasGeneratedBirthChart.value = valid
        if (valid) {
            recalculateChart(found, _chartSystem.value)
        } else {
            _transits.value = emptyList()
        }
        persistProfilesState()
    }

    fun setChartSystem(system: String) {
        val normalized = when (system.lowercase()) {
            "western", "tropical" -> "tropical"
            else -> "sidereal"
        }
        _chartSystem.value = normalized
        recalculateChart(_activeProfile.value, normalized)
        val ctx = appContextRef
        if (ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch {
                FirebaseRepository.updateUserPreferences(ctx, astrologySystem = normalized)
            }
        }
    }

    fun toggleChartSystem() {
        val next = if (_chartSystem.value == "sidereal") "tropical" else "sidereal"
        setChartSystem(next)
    }

    fun addFamilyProfile(
        name: String,
        relation: String,
        birthDate: String,
        birthTime: String,
        birthPlace: String,
        latitude: Double = 0.0,
        longitude: Double = 0.0,
        timezone: String = "",
        gender: String? = null
    ): BirthProfile {
        val newProfile = BirthProfile(
            id = "profile_${System.currentTimeMillis()}",
            name = name.trim(),
            relation = relation.trim().ifEmpty { "Other" },
            birthDate = birthDate.trim(),
            birthTime = birthTime.trim(),
            birthPlace = birthPlace.trim(),
            latitude = latitude,
            longitude = longitude,
            timezone = timezone,
            gender = gender?.trim()?.takeIf { it.isNotBlank() }
        )
        val updatedList = _user.value.savedProfiles + newProfile
        _user.value = _user.value.copy(savedProfiles = updatedList)
        _activeProfile.value = newProfile
        val valid = SeedData.isRealCalculatedBirthProfile(newProfile)
        _hasGeneratedBirthChart.value = valid
        if (valid) {
            recalculateChart(newProfile, _chartSystem.value)
        } else {
            _transits.value = emptyList()
        }
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") {
            _hasUnsavedGuestChartEdits.value = true
            return newProfile
        }
        persistProfilesState()
        val uid = _firebaseUserId.value
        val ctx = appContextRef
        if (uid != null && ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch { FirebaseRepository.syncBirthProfile(ctx, uid, newProfile) }
        }
        return newProfile
    }

    fun updateFamilyProfile(updated: BirthProfile) {
        val updatedList = _user.value.savedProfiles.map { if (it.id == updated.id) updated else it }
        _user.value = _user.value.copy(savedProfiles = updatedList)
        if (_activeProfile.value.id == updated.id) {
            _activeProfile.value = updated
            val valid = SeedData.isRealCalculatedBirthProfile(updated)
            _hasGeneratedBirthChart.value = valid
            if (valid) {
                recalculateChart(updated, _chartSystem.value)
            } else {
                _transits.value = emptyList()
            }
        }
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") {
            _hasUnsavedGuestChartEdits.value = true
            return
        }
        persistProfilesState()
        val uid = _firebaseUserId.value
        val ctx = appContextRef
        if (uid != null && ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch { FirebaseRepository.syncBirthProfile(ctx, uid, updated) }
        }
    }

    suspend fun saveCalculationToCloud(
        context: Context,
        calculationType: String,
        title: String,
        summary: String
    ): Result<String> {
        if (!_isAuthenticated.value || _authSessionMode.value != "firebase_cloud") {
            return Result.failure(IllegalStateException("Sign in to save calculation history to your cloud account."))
        }
        val profile = _activeProfile.value
        return FirebaseRepository.saveCalculation(
            context = context,
            calculationType = calculationType,
            title = title,
            summary = summary,
            profileName = profile.name,
            birthDate = profile.birthDate
        )
    }

    suspend fun deleteCalculationFromCloud(context: Context, calculationId: String): Result<Unit> {
        if (!_isAuthenticated.value || _authSessionMode.value != "firebase_cloud") {
            return Result.failure(IllegalStateException("Sign in to manage cloud calculation history."))
        }
        return FirebaseRepository.deleteCalculation(context, calculationId)
    }

    fun syncEntitlementsFromBilling(isPremium: Boolean, isAdFree: Boolean) {
        _entitlementSource.value = "play_billing"
        _user.value = _user.value.copy(
            isPremium = isPremium,
            isAdFree = isAdFree || isPremium,
            planTier = if (isPremium) PlanTier.PREMIUM else PlanTier.FREE,
            subscriptionPlan = if (isPremium) "premium_monthly" else "free"
        )
        recalculateAccountEntitlementState()
    }

    fun setUserPremium(isPremium: Boolean) {
        if (!BuildConfig.DEBUG) return
        _entitlementSource.value = "debug_override"
        _user.value = _user.value.copy(
            isPremium = isPremium,
            isAdFree = if (isPremium) true else _user.value.isAdFree,
            planTier = if (isPremium) PlanTier.PREMIUM else PlanTier.FREE,
            subscriptionPlan = if (isPremium) "premium_monthly" else "free"
        )
        recalculateAccountEntitlementState()
    }

    fun setUserAdFree(isAdFree: Boolean) {
        if (!BuildConfig.DEBUG) return
        _entitlementSource.value = "debug_override"
        _user.value = _user.value.copy(
            isAdFree = isAdFree
        )
        recalculateAccountEntitlementState()
    }

    fun deleteFamilyProfile(profileId: String) {
        val targetId = profileId.ifBlank { _activeProfile.value.id }
        val remaining = _user.value.savedProfiles.filter { it.id != targetId }
        val wasActive = _activeProfile.value.id == targetId || remaining.isEmpty()

        if (remaining.isEmpty()) {
            _activeProfile.value = SeedData.EMPTY_BIRTH_PROFILE
            _user.value = _user.value.copy(
                birthProfile = SeedData.EMPTY_BIRTH_PROFILE,
                savedProfiles = emptyList()
            )
            _hasGeneratedBirthChart.value = false
            _transits.value = emptyList()
            _hasUnsavedGuestChartEdits.value = false
            _pendingGuestChartForSave.value = null
        } else {
            val nextProfile = if (wasActive) remaining.first() else _activeProfile.value
            _user.value = _user.value.copy(
                birthProfile = if (_user.value.birthProfile.id == targetId) nextProfile else _user.value.birthProfile,
                savedProfiles = remaining
            )
            if (wasActive) {
                _activeProfile.value = nextProfile
                val valid = SeedData.isRealCalculatedBirthProfile(nextProfile)
                _hasGeneratedBirthChart.value = valid
                if (valid) {
                    recalculateChart(nextProfile, _chartSystem.value)
                } else {
                    _transits.value = emptyList()
                }
            }
        }

        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        persistProfilesState()
        val uid = _firebaseUserId.value
        val ctx = appContextRef
        if (uid != null && ctx != null && _authSessionMode.value == "firebase_cloud" && targetId.isNotBlank()) {
            viewModelScope.launch { FirebaseRepository.deleteBirthProfileFromCloud(ctx, uid, targetId) }
        }
    }

    fun setAyanamsa(value: String, context: Context? = null) {
        _ayanamsa.value = value
        recalculateChart(_activeProfile.value, _chartSystem.value)
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        (context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: appPrefs)
            ?.edit()
            ?.putString(KEY_AYANAMSA, value)
            ?.apply()
        val ctx = context?.applicationContext ?: appContextRef
        if (ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch { FirebaseRepository.updateUserPreferences(ctx, ayanamsa = value) }
        }
    }

    fun setHouseSystem(value: String, context: Context? = null) {
        _houseSystemPref.value = value
        recalculateChart(_activeProfile.value, _chartSystem.value)
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        (context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: appPrefs)
            ?.edit()
            ?.putString(KEY_HOUSE_SYSTEM, value)
            ?.apply()
        val ctx = context?.applicationContext ?: appContextRef
        if (ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch { FirebaseRepository.updateUserPreferences(ctx, houseSystem = value) }
        }
    }

    fun setPreferredChartStyle(style: String, context: Context? = null) {
        val normalized = when {
            style.contains("south", true) -> "south"
            style.contains("east", true) -> "east"
            style.contains("west", true) -> "western"
            else -> "north"
        }
        _preferredChartStyle.value = normalized
        if (!_isAuthenticated.value || _authSessionMode.value == "unauthenticated") return
        (context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) ?: appPrefs)
            ?.edit()
            ?.putString(KEY_CHART_STYLE, normalized)
            ?.apply()
        val ctx = context?.applicationContext ?: appContextRef
        if (ctx != null && _authSessionMode.value == "firebase_cloud") {
            viewModelScope.launch { FirebaseRepository.updateUserPreferences(ctx, preferredChartStyle = normalized) }
        }
    }

    private fun recalculateChart(profile: BirthProfile, system: String) {
        if (!_hasGeneratedBirthChart.value || !SeedData.isRealCalculatedBirthProfile(profile)) {
            _transits.value = emptyList()
            return
        }
        val houseSystem = when {
            _houseSystemPref.value.contains("Placidus", ignoreCase = true) -> "placidus"
            _houseSystemPref.value.contains("Equal", ignoreCase = true) -> "equal"
            system == "tropical" -> "placidus"
            else -> "whole-sign"
        }
        val chart = AstrologyCalculator.calculateNatalChart(profile, system, houseSystem = houseSystem)
        _natalChart.value = chart
        _transits.value = AstrologyCalculator.calculatePersonalTransits(chart)
    }

    fun selectSpecialist(specialistId: String) {
        _specialists.value.find { it.id == specialistId }?.let {
            _activeSpecialist.value = it
        }
    }

    fun askAiWithPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
        _activeTab.value = NavTab.AI
    }

    fun acceptCookies(context: Context? = null) {
        acceptAllCookies(context)
    }

    fun acceptAllCookies(context: Context? = null) {
        _hasCookieConsent.value = true
        _analyticsConsent.value = true
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_COOKIE_CONSENT, true)
            ?.putBoolean(KEY_ANALYTICS_CONSENT, true)
            ?.apply()
        if (_authSessionMode.value == "firebase_cloud") {
            val ctx = context?.applicationContext ?: appContextRef
            if (ctx != null) {
                viewModelScope.launch { FirebaseRepository.updateUserPreferences(ctx, analyticsConsent = true) }
            }
        }
    }

    fun rejectOptionalCookies(context: Context? = null) {
        _hasCookieConsent.value = true
        _analyticsConsent.value = false
        context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_COOKIE_CONSENT, true)
            ?.putBoolean(KEY_ANALYTICS_CONSENT, false)
            ?.apply()
        if (_authSessionMode.value == "firebase_cloud") {
            val ctx = context?.applicationContext ?: appContextRef
            if (ctx != null) {
                viewModelScope.launch { FirebaseRepository.updateUserPreferences(ctx, analyticsConsent = false) }
            }
        }
    }

    fun reopenCookieConsent() {
        _hasCookieConsent.value = false
    }

    fun t(key: String): String = I18nRegistry.t(_language.value, key)
}

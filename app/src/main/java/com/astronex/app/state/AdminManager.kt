package com.astronex.app.state

import com.astronex.app.model.AdminAppConfiguration
import com.astronex.app.model.AdminAuditLogEntry
import com.astronex.app.model.AdminDashboardMetrics
import com.astronex.app.model.AdminUserRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdminManager {
    const val AUTHORIZED_ADMIN_NAME = "Soumick Chakraborty"
    const val AUTHORIZED_ADMIN_EMAIL = "rambogod62977@gmail.com"
    // Secure development / deployment code verify secret
    private const val VALID_ACCESS_CODE = "777297"

    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminSessionEmail = MutableStateFlow<String?>(null)
    val adminSessionEmail: StateFlow<String?> = _adminSessionEmail.asStateFlow()

    private val _failedAttemptsCount = MutableStateFlow(0)
    val failedAttemptsCount: StateFlow<Int> = _failedAttemptsCount.asStateFlow()

    private val _lockoutUntilMillis = MutableStateFlow(0L)
    val lockoutUntilMillis: StateFlow<Long> = _lockoutUntilMillis.asStateFlow()

    private val _auditLogs = MutableStateFlow<MutableList<AdminAuditLogEntry>>(
        mutableListOf(
            AdminAuditLogEntry(
                logId = "log_init_1",
                adminEmail = AUTHORIZED_ADMIN_EMAIL,
                timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
                action = "SYSTEM_INITIALIZE",
                targetResource = "SuperAdminConsole",
                previousValue = null,
                newValue = "Initialized",
                reason = "System boot audit trail",
                status = "SUCCESS"
            )
        )
    )
    val auditLogs: StateFlow<List<AdminAuditLogEntry>> = _auditLogs.asStateFlow()

    private val _appConfig = MutableStateFlow(
        AdminAppConfiguration(
            maintenanceMode = false,
            aiServiceEnabled = true,
            reportsGenerationEnabled = true,
            selectedAiModel = "gemini-2.5-flash",
            fallbackAiModel = "gemini-2.5-flash-lite",
            maxAiTokensPerRequest = 4096,
            adMobBannersEnabled = true,
            adMobInterstitialsEnabled = true
        )
    )
    val appConfig: StateFlow<AdminAppConfiguration> = _appConfig.asStateFlow()

    private val _mockUsers = MutableStateFlow(
        mutableListOf(
            AdminUserRecord(
                uid = "usr_soumick_admin",
                name = AUTHORIZED_ADMIN_NAME,
                email = AUTHORIZED_ADMIN_EMAIL,
                role = "SUPER_ADMIN",
                isVerified = true,
                isSuspended = false,
                joinedAt = "2026-01-15",
                planTier = "premium",
                isPremium = true,
                birthChartsCount = 12,
                reportsGeneratedCount = 10,
                chatSessionsCount = 45
            ),
            AdminUserRecord(
                uid = "usr_ananya_01",
                name = "Ananya Verma",
                email = "ananya.verma@example.com",
                role = "USER",
                isVerified = true,
                isSuspended = false,
                joinedAt = "2026-02-10",
                planTier = "premium",
                isPremium = true,
                birthChartsCount = 3,
                reportsGeneratedCount = 2,
                chatSessionsCount = 14
            ),
            AdminUserRecord(
                uid = "usr_rohan_02",
                name = "Rohan Sharma",
                email = "rohan.sharma@example.com",
                role = "USER",
                isVerified = true,
                isSuspended = false,
                joinedAt = "2026-03-01",
                planTier = "free",
                isPremium = false,
                birthChartsCount = 1,
                reportsGeneratedCount = 0,
                chatSessionsCount = 5
            ),
            AdminUserRecord(
                uid = "usr_priya_03",
                name = "Priya Nair",
                email = "priya.nair@example.com",
                role = "USER",
                isVerified = false,
                isSuspended = true,
                joinedAt = "2026-03-05",
                planTier = "free",
                isPremium = false,
                birthChartsCount = 1,
                reportsGeneratedCount = 0,
                chatSessionsCount = 1
            )
        )
    )
    val mockUsers: StateFlow<List<AdminUserRecord>> = _mockUsers.asStateFlow()

    private val _dashboardMetrics = MutableStateFlow(
        AdminDashboardMetrics(
            totalRegisteredUsers = 1_420,
            guestSessionsCount = 8_930,
            freeUsersCount = 1_280,
            premiumUsersCount = 140,
            activeSubscriptionsCount = 140,
            aiChatRequestsCount = 24_650,
            expertConsultationsCount = 410,
            reportsGeneratedCount = 1_890,
            birthChartsGeneratedCount = 3_420,
            backendHealthStatus = "OPTIMAL (99.98% Uptime)",
            totalRevenueInr = 142_500.0
        )
    )
    val dashboardMetrics: StateFlow<AdminDashboardMetrics> = _dashboardMetrics.asStateFlow()

    // Test Mode simulation state
    private val _testModeSimulatedTier = MutableStateFlow<String?>(null) // null | "free" | "premium" | "ad_free"
    val testModeSimulatedTier: StateFlow<String?> = _testModeSimulatedTier.asStateFlow()

    fun verifyAdminCredentials(nameInput: String, emailInput: String, codeInput: String): Pair<Boolean, String> {
        val now = System.currentTimeMillis()
        if (now < _lockoutUntilMillis.value) {
            val remainingSec = ((_lockoutUntilMillis.value - now) / 1000).coerceAtLeast(1)
            return Pair(false, "Too many failed attempts. Security lockout active for ${remainingSec}s.")
        }

        val nameMatch = nameInput.trim().equals(AUTHORIZED_ADMIN_NAME, ignoreCase = true)
        val emailMatch = emailInput.trim().lowercase(Locale.US) == AUTHORIZED_ADMIN_EMAIL.lowercase(Locale.US)
        val codeMatch = codeInput.trim() == VALID_ACCESS_CODE

        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())

        if (nameMatch && emailMatch && codeMatch) {
            _isAdminAuthenticated.value = true
            _adminSessionEmail.value = AUTHORIZED_ADMIN_EMAIL
            _failedAttemptsCount.value = 0
            _lockoutUntilMillis.value = 0L

            recordAuditLog(
                email = AUTHORIZED_ADMIN_EMAIL,
                action = "ADMIN_LOGIN_SUCCESS",
                targetResource = "SuperAdminConsole",
                prev = "Unauthorized",
                newVal = "SUPER_ADMIN",
                reason = "Successful credential & access code verification",
                status = "SUCCESS"
            )
            return Pair(true, "Admin session established successfully.")
        } else {
            val failed = _failedAttemptsCount.value + 1
            _failedAttemptsCount.value = failed
            if (failed >= 3) {
                // Progressive lockout: 30 seconds after 3 fails
                _lockoutUntilMillis.value = now + 30_000L
            }

            recordAuditLog(
                email = emailInput.ifBlank { "unknown@admin.com" },
                action = "ADMIN_LOGIN_FAILED",
                targetResource = "SuperAdminConsole",
                prev = "Unauthorized",
                newVal = "DENIED",
                reason = "Invalid administrator credentials or access code (Attempt $failed)",
                status = "BLOCKED"
            )
            return Pair(false, "Access denied. Invalid administrator credentials or access code.")
        }
    }

    fun logoutAdmin() {
        if (_adminSessionEmail.value != null) {
            recordAuditLog(
                email = _adminSessionEmail.value!!,
                action = "ADMIN_LOGOUT",
                targetResource = "SuperAdminConsole",
                prev = "SUPER_ADMIN",
                newVal = "Unauthorized",
                reason = "Administrator ended active console session",
                status = "SUCCESS"
            )
        }
        _isAdminAuthenticated.value = false
        _adminSessionEmail.value = null
    }

    fun setTestModeTier(tier: String?) {
        _testModeSimulatedTier.value = tier
        recordAuditLog(
            email = _adminSessionEmail.value ?: AUTHORIZED_ADMIN_EMAIL,
            action = "SET_TEST_MODE_TIER",
            targetResource = "UserSimulationSandbox",
            prev = _testModeSimulatedTier.value,
            newVal = tier ?: "Disabled",
            reason = "Admin toggled test entitlement simulation mode",
            status = "SUCCESS"
        )
    }

    fun updateAppConfig(newConfig: AdminAppConfiguration, reason: String) {
        val prev = _appConfig.value.toString()
        _appConfig.value = newConfig
        recordAuditLog(
            email = _adminSessionEmail.value ?: AUTHORIZED_ADMIN_EMAIL,
            action = "UPDATE_APP_CONFIG",
            targetResource = "RemoteConfig",
            prev = prev,
            newVal = newConfig.toString(),
            reason = reason,
            status = "SUCCESS"
        )
    }

    fun setUserSuspension(uid: String, suspended: Boolean, reason: String) {
        val list = _mockUsers.value.toMutableList()
        val idx = list.indexOfFirst { it.uid == uid }
        if (idx >= 0) {
            val target = list[idx]
            list[idx] = target.copy(isSuspended = suspended)
            _mockUsers.value = list
            recordAuditLog(
                email = _adminSessionEmail.value ?: AUTHORIZED_ADMIN_EMAIL,
                action = if (suspended) "SUSPEND_USER" else "REACTIVATE_USER",
                targetResource = "UserRecord_$uid",
                prev = "suspended=${target.isSuspended}",
                newVal = "suspended=$suspended",
                reason = reason,
                status = "SUCCESS"
            )
        }
    }

    private fun recordAuditLog(
        email: String,
        action: String,
        targetResource: String,
        prev: String?,
        newVal: String?,
        reason: String,
        status: String
    ) {
        val entry = AdminAuditLogEntry(
            logId = "log_${System.currentTimeMillis()}_${(100..999).random()}",
            adminEmail = email,
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
            action = action,
            targetResource = targetResource,
            previousValue = prev,
            newValue = newVal,
            reason = reason,
            status = status
        )
        val currentList = _auditLogs.value.toMutableList()
        currentList.add(0, entry)
        _auditLogs.value = currentList
    }
}

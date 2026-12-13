package com.astronex.app.model

data class AdminUserRecord(
    val uid: String,
    val name: String,
    val email: String,
    val role: String, // "SUPER_ADMIN"
    val isVerified: Boolean,
    val isSuspended: Boolean,
    val joinedAt: String,
    val planTier: String,
    val isPremium: Boolean,
    val birthChartsCount: Int,
    val reportsGeneratedCount: Int,
    val chatSessionsCount: Int
)

data class AdminAuditLogEntry(
    val logId: String,
    val adminEmail: String,
    val timestamp: String,
    val action: String,
    val targetResource: String,
    val previousValue: String?,
    val newValue: String?,
    val reason: String,
    val status: String // "SUCCESS" | "BLOCKED"
)

data class AdminDashboardMetrics(
    val totalRegisteredUsers: Int,
    val guestSessionsCount: Int,
    val freeUsersCount: Int,
    val premiumUsersCount: Int,
    val activeSubscriptionsCount: Int,
    val aiChatRequestsCount: Int,
    val expertConsultationsCount: Int,
    val reportsGeneratedCount: Int,
    val birthChartsGeneratedCount: Int,
    val backendHealthStatus: String,
    val totalRevenueInr: Double
)

data class AdminAppConfiguration(
    val maintenanceMode: Boolean,
    val aiServiceEnabled: Boolean,
    val reportsGenerationEnabled: Boolean,
    val selectedAiModel: String,
    val fallbackAiModel: String,
    val maxAiTokensPerRequest: Int,
    val adMobBannersEnabled: Boolean,
    val adMobInterstitialsEnabled: Boolean
)

package com.astronex.app.model

// Exact 12 NavTab IDs from components/layout/BottomNav.tsx line 20:
// export type NavTab = 'home' | 'dashboard' | 'discover' | 'charts' | 'matching' | 'panchang' | 'tools' | 'reports' | 'ai' | 'consultants' | 'subscription' | 'profile';
enum class NavTab(val id: String, val label: String) {
    HOME("home", "Home"),
    DASHBOARD("dashboard", "Dashboard"),
    DISCOVER("discover", "Discover"),
    CHARTS("charts", "Birth Chart"),
    MATCHING("matching", "Matchmaking"),
    PANCHANG("panchang", "Calendar"),
    TOOLS("tools", "Astrology Tools"),
    REPORTS("reports", "Life Reports"),
    AI("ai", "AI Astrologer"),
    CONSULTANTS("consultants", "Consultants"),
    SUBSCRIPTION("subscription", "Store"),
    PROFILE("profile", "Profile");

    companion object {
        fun fromId(id: String): NavTab = entries.find { it.id == id } ?: HOME
    }
}

// Exact 15 LanguageCodes from types/index.ts & TopBar.tsx lines 41-57 (with script badge label)
enum class LanguageCode(val code: String, val nativeName: String, val englishName: String, val scriptLabel: String) {
    EN("en", "English", "English", "EN"),
    HI("hi", "हिन्दी", "Hindi", "HI"),
    HINGLISH("hinglish", "Hinglish", "Hindi + Eng", "HING"),
    BN("bn", "বাংলা", "Bengali", "BN"),
    TA("ta", "தமிழ்", "Tamil", "TA"),
    TE("te", "తెలుగు", "Telugu", "TE"),
    MR("mr", "मराठी", "Marathi", "MR"),
    GU("gu", "ગુજરાતી", "Gujarati", "GU"),
    KN("kn", "ಕನ್ನಡ", "Kannada", "KN"),
    ML("ml", "മലയാളം", "Malayalam", "ML"),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", "PA"),
    OR("or", "ଓଡ଼ିଆ", "Odia", "OR"),
    AS("as", "অসমীয়া", "Assamese", "AS"),
    UR("ur", "اردو", "Urdu", "UR"),
    AR("ar", "العربية", "Arabic", "AR");
}

enum class PlanTier(val id: String) {
    FREE("free"),
    BASIC("basic"),
    PREMIUM("premium")
}

enum class AccountState {
    GUEST,
    REGISTERED_FREE,
    VERIFIED_PREMIUM
}

enum class EntitlementTier {
    FREE_ENTITLEMENT,
    PREMIUM_ENTITLEMENT
}

object FeatureAccessPolicy {
    fun resolveAccountState(isAuthenticated: Boolean, isPremiumVerified: Boolean): AccountState {
        return when {
            isPremiumVerified -> AccountState.VERIFIED_PREMIUM
            isAuthenticated -> AccountState.REGISTERED_FREE
            else -> AccountState.GUEST
        }
    }

    fun resolveEntitlement(accountState: AccountState): EntitlementTier {
        return if (accountState == AccountState.VERIFIED_PREMIUM) {
            EntitlementTier.PREMIUM_ENTITLEMENT
        } else {
            EntitlementTier.FREE_ENTITLEMENT
        }
    }

    fun canPersistPersonalData(accountState: AccountState): Boolean = accountState != AccountState.GUEST
    fun canSaveChatHistory(accountState: AccountState): Boolean = accountState != AccountState.GUEST
    fun canAccessFreeTools(accountState: AccountState): Boolean = true
    fun canViewBirthChart(accountState: AccountState): Boolean = true
    fun canViewPanchang(accountState: AccountState): Boolean = true
    fun canUseAiWithinFreeLimits(accountState: AccountState): Boolean = true
    fun canAccessPremiumTools(entitlement: EntitlementTier): Boolean = entitlement == EntitlementTier.PREMIUM_ENTITLEMENT

    fun canExportOrShareLifeInsightsPdf(isAuthenticated: Boolean, isPremiumVerified: Boolean): Boolean =
        isAuthenticated && isPremiumVerified

    fun canExportOrShareCosmicBlueprintPdf(isAuthenticated: Boolean, isPremiumVerified: Boolean): Boolean =
        isAuthenticated && isPremiumVerified

    // Birth Chart interpretations & PDFs require a permanent authenticated account (Free OR Premium).
    // Anonymous Firebase sessions and guests are denied.
    fun canViewBirthChartInterpretation(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession

    fun canExportOrShareBirthChartPdf(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession

    // All astrological reports, deep insights, and personalized PDF exports require a registered account.
    // Anonymous Firebase sessions and guests are strictly denied.
    fun canAccessReports(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession

    fun canAccessDeepInsights(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession

    fun canAccessDashboard(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession

    fun canAccessMatchPdf(isAuthenticated: Boolean, isAnonymousSession: Boolean = false): Boolean =
        isAuthenticated && !isAnonymousSession
}

data class BirthProfile(
    val id: String,
    val name: String,
    val relation: String,
    val birthDate: String, // YYYY-MM-DD
    val birthTime: String, // HH:mm
    val birthPlace: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val gender: String? = null
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String = "",
    val gender: String = "",
    val avatar: String? = null,
    val birthProfile: BirthProfile,
    val savedProfiles: List<BirthProfile> = emptyList(),
    val language: LanguageCode = LanguageCode.EN,
    val isPremium: Boolean = false,
    val isAdFree: Boolean = false,
    val planTier: PlanTier = PlanTier.FREE,
    val subscriptionPlan: String = "free",
    val aiCreditsRemaining: Int = 5,
    val joinedAt: String = "",
    val notificationsEnabled: Boolean = true,
    val isEmailVerified: Boolean = false
)

data class NakshatraInfo(
    val number: Int,
    val name: String,
    val sanskritName: String,
    val lord: String,
    val pada: Int,
    val deity: String,
    val symbol: String,
    val quality: String,
    val gana: String = "",
    val nadi: String = "",
    val yoni: String = "",
    val varna: String = "",
    val syllableRoman: String = "",
    val syllableDevanagari: String = "",
    val degreeInNakshatra: Double = 0.0
)

data class PlanetPosition(
    val name: String,
    val symbol: String,
    val sign: String,
    val signSymbol: String,
    val degree: Int,
    val minute: Int,
    val fullDegree: Double,
    val house: Int,
    val isRetrograde: Boolean,
    val element: String,
    val modality: String,
    val ruler: String,
    val dignity: String,
    val interpretation: String,
    val nakshatra: NakshatraInfo? = null,
    val isCombust: Boolean = false,
    val speed: Double = 0.0
)

data class RawPlanetCoordinate(
    val name: String,
    val symbol: String,
    val longitude: Double,
    val isRetrograde: Boolean,
    val speed: Double,
    val isCombust: Boolean
)

data class HouseCusp(
    val house: Int,
    val sign: String,
    val signSymbol: String,
    val degree: Int,
    val ruler: String,
    val theme: String
)

data class AspectData(
    val planet1: String,
    val planet2: String,
    val type: String,
    val symbol: String,
    val angle: Int,
    val orb: Double,
    val isHarmonious: Boolean,
    val description: String
)

data class AscendantInfo(
    val sign: String,
    val signSymbol: String,
    val degree: Int,
    val minute: Int,
    val element: String,
    val ruler: String
)

data class ElementBalance(
    val fire: Int,
    val earth: Int,
    val air: Int,
    val water: Int
)

data class ModalityBalance(
    val cardinal: Int,
    val fixed: Int,
    val mutable: Int
)

data class NatalChart(
    val profileId: String,
    val system: String = "sidereal",
    val ayanamsa: Double = 24.12,
    val ascendant: AscendantInfo,
    val midheaven: AscendantInfo,
    val planets: List<PlanetPosition>,
    val houses: List<HouseCusp>,
    val aspects: List<AspectData>,
    val dominantElement: String,
    val dominantModality: String,
    val dominantPlanet: String,
    val elementBalance: ElementBalance,
    val modalityBalance: ModalityBalance
)

data class NavamsaPlacement(
    val planet: String,
    val symbol: String,
    val d1Sign: String,
    val d9Sign: String,
    val isVargottama: Boolean
)

data class NavamsaChartResult(
    val ascendantD9Sign: String,
    val placements: List<NavamsaPlacement>
)

data class PratyantardashaPeriod(
    val lord: String,
    val startDate: String,
    val endDate: String,
    val isCurrent: Boolean
)

data class AntardashaPeriod(
    val lord: String,
    val startDate: String,
    val endDate: String,
    val isCurrent: Boolean,
    val pratyantardashas: List<PratyantardashaPeriod> = emptyList()
)

data class MahadashaPeriod(
    val lord: String,
    val startDate: String,
    val endDate: String,
    val durationYears: Double,
    val isCurrent: Boolean,
    val antardashas: List<AntardashaPeriod>
)

data class VimshottariDashaData(
    val birthNakshatra: String,
    val birthNakshatraLord: String,
    val balanceYearsAtBirth: Double,
    val currentMahadasha: String,
    val currentAntardasha: String,
    val currentPratyantardasha: String = "",
    val mahadashas: List<MahadashaPeriod>
)

data class DetectedYoga(
    val id: String,
    val name: String,
    val sanskritName: String,
    val category: String,
    val planetsInvolved: List<String>,
    val housesInvolved: List<Int>,
    val strength: String,
    val description: String,
    val lifeImpact: String
)

data class MangalDoshaResult(
    val isManglik: Boolean,
    val marsHouseFromLagna: Int,
    val marsHouseFromMoon: Int,
    val marsSign: String,
    val severity: String,
    val cancellations: List<String>,
    val verdict: String,
    val remedies: List<String>
)

data class KaalSarpDoshaResult(
    val isPresent: Boolean,
    val typeName: String,
    val rahuHouse: Int,
    val ketuHouse: Int,
    val planetsOutsideAxis: List<String>,
    val severity: String,
    val description: String,
    val remedies: List<String>
)

data class SadeSatiPhaseDetail(
    val phase: String,
    val sign: String,
    val status: String,
    val approxPeriod: String,
    val focus: String
)

data class SadeSatiResult(
    val natalMoonSign: String,
    val currentSaturnSign: String,
    val isActive: Boolean,
    val currentPhase: String,
    val intensity: String,
    val summary: String,
    val phases: List<SadeSatiPhaseDetail>,
    val remedies: List<String>
)

data class PitraDoshaResult(
    val isPresent: Boolean,
    val triggers: List<String>,
    val severity: String,
    val description: String,
    val remedies: List<String>
)

data class CharaKarakaItem(
    val code: String,
    val sanskritName: String,
    val title: String,
    val planet: String,
    val sign: String,
    val house: Int,
    val effectiveDegree: Double,
    val formattedDegree: String,
    val signification: String,
    val interpretation: String
)

data class IshtaDevataResult(
    val atmakaraka: String,
    val karakamsaSign: String,
    val twelfthFromKarakamsaSign: String,
    val guidingPlanet: String,
    val primaryDeity: String,
    val mantra: String,
    val spiritualPath: String
)

data class KpSubLordInfo(
    val body: String,
    val sign: String,
    val signLord: String,
    val nakshatra: String,
    val starLord: String,
    val subLord: String,
    val degreeFormatted: String
)

data class AshtakavargaResult(
    val signs: List<String>,
    val bavMatrix: Map<String, List<Int>>,
    val savTotals: List<Int>,
    val totalBindus: Int,
    val strongestSign: String,
    val weakestSign: String
)

data class BhavaChalitHouse(
    val house: Int,
    val sign: String,
    val signSymbol: String,
    val cuspMidDegree: Double,
    val startDegree: Double,
    val endDegree: Double,
    val rashiPlanets: List<String>,
    val bhavaPlanets: List<String>,
    val shiftedPlanets: List<String>
)

data class TransitEvent(
    val id: String,
    val transitPlanet: String,
    val transitSign: String,
    val natalTarget: String,
    val aspectType: String,
    val title: String,
    val intensity: String,
    val category: String,
    val peakDate: String,
    val dateRange: String,
    val summary: String,
    val advice: String
)

data class AISpecialist(
    val id: String,
    val name: String,
    val title: String,
    val tagline: String,
    val badge: String,
    val specialty: String,
    val experience: String,
    val rating: Double,
    val consultationsCount: String,
    val languages: List<String>,
    val avatarColor: Long,
    val accentColor: Long,
    val iconSymbol: String,
    val status: String,
    val isFreeFirstChat: Boolean,
    val sampleQuestions: List<String>
)

data class CommunityComment(
    val id: String,
    val authorName: String,
    val authorSign: String,
    val content: String,
    val createdAt: String
)

data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val authorSunSign: String,
    val authorMoonSign: String,
    val authorAscendant: String,
    val category: String,
    val title: String,
    val content: String,
    val tags: List<String>,
    val likes: Int,
    val isLiked: Boolean,
    val comments: List<CommunityComment>,
    val createdAt: String
)

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: String,
    val time: String,
    val isRead: Boolean
)

data class RealTimeGreetingInfo(
    val greeting: String,
    val dayOfWeek: String,
    val formattedDate: String,
    val timeString: String,
    val fullGreeting: String,
    val periodLabel: String
)

data class KpRulingPlanetsResult(
    val calculatedAt: String,
    val dayLord: String,
    val moonSignLord: String,
    val moonStarLord: String,
    val moonSubLord: String,
    val ascendantSignLord: String,
    val ascendantStarLord: String,
    val ascendantSubLord: String
)

data class KpHoraryResult(
    val horaryNumber: Int,
    val sign: String,
    val signLord: String,
    val nakshatra: String,
    val starLord: String,
    val subLord: String,
    val startingDegree: Double,
    val guidance: String
)

data class ShadbalaRow(
    val planet: String,
    val sthanaBala: Double,
    val digBala: Double,
    val kalaBala: Double,
    val cheshtaBala: Double,
    val naisargikaBala: Double,
    val drikBala: Double,
    val totalRupas: Double,
    val requiredRupas: Double,
    val percentage: Int
)

data class AshtakootScoreItem(
    val koota: String,
    val score: Double,
    val maxScore: Int,
    val area: String,
    val meaning: String,
    val isFavourable: Boolean,
    val details: String
)

data class AshtakootPersonSummary(
    val name: String,
    val moonSign: String,
    val nakshatra: String,
    val pada: Int
)

data class AshtakootDoshaChecks(
    val mangalDoshaA: Boolean,
    val mangalDoshaB: Boolean,
    val nadiDosha: Boolean,
    val bhakootDosha: Boolean,
    val mitigationNotes: List<String>
)

data class KundliMatchResult(
    val personA: AshtakootPersonSummary,
    val personB: AshtakootPersonSummary,
    val totalScore: Double,
    val maxScore: Int,
    val percentage: Int,
    val kootas: List<AshtakootScoreItem>,
    val doshaChecks: AshtakootDoshaChecks,
    val traditionalCompatibilityVerdict: String,
    val relationshipStrengths: List<String>,
    val relationshipCautions: List<String>
)

data class SynastryDimensionItem(
    val id: String,
    val title: String,
    val scorePercent: Int,
    val verdict: String,
    val insight: String
)

data class SynastryAnalysisResult(
    val overallHarmonyPercent: Int,
    val elementDynamic: String,
    val moonVenusChemistry: String,
    val seventhHouseSynergy: String,
    val dashaSyncNote: String,
    val dimensions: List<SynastryDimensionItem>
)

data class CityLocation(
    val id: String,
    val name: String,
    val stateOrRegion: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val utcOffsetHours: Double
) {
    val displayLabel: String
        get() = "$name, $stateOrRegion, $country"
}

data class TimeWindow(
    val start: String,
    val end: String,
    val isActiveNow: Boolean = false
)

data class TithiInfo(
    val number: Int,
    val name: String,
    val paksha: String, // "Shukla" | "Krishna"
    val progressPercent: Int
)

data class PanchangNakshatraInfo(
    val number: Int,
    val name: String,
    val lord: String,
    val pada: Int
)

data class YogaInfo(
    val number: Int,
    val name: String
)

data class KaranaInfo(
    val name: String
)

data class VaraInfo(
    val dayOfWeek: String,
    val planetLord: String
)

data class DailyPanchangData(
    val date: String,
    val locationName: String,
    val sunrise: String,
    val sunset: String,
    val moonrise: String,
    val moonset: String,
    val tithi: TithiInfo,
    val nakshatra: PanchangNakshatraInfo,
    val yoga: YogaInfo,
    val karana: KaranaInfo,
    val vara: VaraInfo,
    val rahuKaal: TimeWindow,
    val yamaganda: TimeWindow,
    val gulika: TimeWindow,
    val abhijitMuhurta: TimeWindow,
    val brahmaMuhurta: TimeWindow,
    val amritKaal: TimeWindow,
    val auspiciousActivities: List<String>,
    val avoidActivities: List<String>,
    val festivalOrSpecialDay: String? = null,
    val vikramSamvat: Int = 2082,
    val shakaSamvat: Int = 1947
)

data class ChoghadiyaPeriod(
    val name: String,
    val sanskritMeaning: String,
    val rulingPlanet: String,
    val nature: String, // "Good" | "Neutral" | "Avoid"
    val startTime: String,
    val endTime: String,
    val isCurrent: Boolean,
    val recommendation: String
)

data class ChoghadiyaData(
    val date: String,
    val dayPeriods: List<ChoghadiyaPeriod>,
    val nightPeriods: List<ChoghadiyaPeriod>
)

data class GowriPeriod(
    val name: String,
    val nature: String, // "Auspicious" | "Neutral" | "Inauspicious"
    val startTime: String,
    val endTime: String,
    val isCurrent: Boolean,
    val bestFor: String
)

data class GowriPanchangData(
    val date: String,
    val dayPeriods: List<GowriPeriod>,
    val nightPeriods: List<GowriPeriod>
)

data class HoraPeriod(
    val index: Int,
    val planet: String,
    val periodType: String, // "Day" | "Night"
    val startTime: String,
    val endTime: String,
    val isCurrent: Boolean,
    val traditionalTheme: String,
    val recommendedActivities: String
)

data class PlanetaryHoraData(
    val date: String,
    val dayLord: String,
    val currentHoraLord: String,
    val dayHoras: List<HoraPeriod>,
    val nightHoras: List<HoraPeriod>
)

data class PanchangCalendarCell(
    val date: Int,
    val dateStr: String,
    val panchang: DailyPanchangData,
    val festival: String?,
    val specialYoga: String?
)



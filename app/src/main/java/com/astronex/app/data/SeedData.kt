package com.astronex.app.data

import com.astronex.app.model.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Exact verbatim seed data from lib/mock/seed-data.ts in 04_RECOVERED_MISSING_ORIGINAL_SOURCE_bd6bf05b.txt
object SeedData {
    val INITIAL_BIRTH_PROFILE = BirthProfile(
        id = "bp-primary-1",
        name = "Arya Sharma",
        relation = "Self",
        birthDate = "1996-09-12",
        birthTime = "14:30",
        birthPlace = "Varanasi, India",
        latitude = 25.3176,
        longitude = 82.9739,
        timezone = "Asia/Kolkata",
        gender = "female"
    )

    val DEFAULT_SAMPLE_PROFILES = listOf(
        BirthProfile(
            id = "profile_default_self",
            name = "Aarav Kumar",
            relation = "Me",
            birthDate = "1996-09-12",
            birthTime = "14:30",
            birthPlace = "Varanasi, India",
            latitude = 25.3176,
            longitude = 82.9739,
            timezone = "Asia/Kolkata",
            gender = "male"
        ),
        BirthProfile(
            id = "profile_partner_sample",
            name = "Priya Sharma",
            relation = "Partner",
            birthDate = "1998-11-24",
            birthTime = "08:15",
            birthPlace = "New Delhi, India",
            latitude = 28.6139,
            longitude = 77.2090,
            timezone = "Asia/Kolkata",
            gender = "female"
        ),
        BirthProfile(
            id = "profile_sibling_sample",
            name = "Rohan Kumar",
            relation = "Sibling",
            birthDate = "2002-04-18",
            birthTime = "18:45",
            birthPlace = "Bengaluru, India",
            latitude = 12.9716,
            longitude = 77.5946,
            timezone = "Asia/Kolkata",
            gender = "male"
        )
    )

    val SECONDARY_PROFILES = listOf(
        BirthProfile(
            id = "bp-partner-2",
            name = "Rohan Verma",
            relation = "Partner",
            birthDate = "1994-11-24",
            birthTime = "08:15",
            birthPlace = "Mumbai, India",
            latitude = 19.076,
            longitude = 72.8777,
            timezone = "Asia/Kolkata",
            gender = "male"
        ),
        BirthProfile(
            id = "bp-friend-3",
            name = "Meera Nair",
            relation = "Friend",
            birthDate = "1997-04-05",
            birthTime = "19:45",
            birthPlace = "Bengaluru, India",
            latitude = 12.9716,
            longitude = 77.5946,
            timezone = "Asia/Kolkata",
            gender = "female"
        )
    )

    val INITIAL_USER = UserProfile(
        id = "usr-astronex-01",
        name = "Arya Sharma",
        email = "arya.sharma@astrorashi.app",
        phone = "+91 98765 43210",
        birthProfile = INITIAL_BIRTH_PROFILE,
        savedProfiles = listOf(INITIAL_BIRTH_PROFILE) + DEFAULT_SAMPLE_PROFILES + SECONDARY_PROFILES,
        language = LanguageCode.EN,
        isPremium = false,
        planTier = PlanTier.FREE,
        subscriptionPlan = "free",
        aiCreditsRemaining = 5,
        joinedAt = "2024-11-10T08:00:00Z"
    )

    val EMPTY_BIRTH_PROFILE = BirthProfile(
        id = "",
        name = "",
        relation = "Self",
        birthDate = "",
        birthTime = "",
        birthPlace = "",
        latitude = 0.0,
        longitude = 0.0,
        timezone = "",
        gender = null
    )

    private val ISO_DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")
    private val HH_MM_REGEX = Regex("^([01]?\\d|2[0-3]):[0-5]\\d$")

    fun isRealCalculatedBirthProfile(profile: BirthProfile): Boolean {
        val name = profile.name.trim()
        val date = profile.birthDate.trim()
        val time = profile.birthTime.trim()
        val place = profile.birthPlace.trim()
        if (name.isEmpty() || name.equals("Guest Traveler", ignoreCase = true)) {
            return false
        }
        if (profile.id == "bp-guest-default" && date == "1998-05-15" && time == "10:30") {
            return false
        }
        if (profile.id == "profile_default_self" && date == "1998-05-15" && time == "10:30" && place == "New Delhi, India") {
            return false
        }
        if (!ISO_DATE_REGEX.matches(date)) return false
        if (!HH_MM_REGEX.matches(time)) return false
        if (place.length < 2) return false
        return true
    }

    val INITIAL_GUEST_PROFILE = BirthProfile(
        id = "bp-guest-default",
        name = "Guest Traveler",
        relation = "Self",
        birthDate = "1998-05-15",
        birthTime = "10:30",
        birthPlace = "New Delhi, India",
        latitude = 28.6139,
        longitude = 77.2090,
        timezone = "Asia/Kolkata",
        gender = "other"
    )

    val INITIAL_GUEST_USER = UserProfile(
        id = "usr-guest-session",
        name = "",
        email = "",
        phone = "",
        birthProfile = EMPTY_BIRTH_PROFILE,
        savedProfiles = emptyList(),
        language = LanguageCode.EN,
        isPremium = false,
        planTier = PlanTier.FREE,
        subscriptionPlan = "free",
        aiCreditsRemaining = 3,
        joinedAt = "2025-01-01T00:00:00Z"
    )

    // Exact 4 AI Specialists from lib/specialists/config.ts
    val AI_SPECIALISTS = listOf(
        AISpecialist(
            id = "spec-pandit-raghav",
            name = "Acharya Raghavendra",
            title = "Vedic Jyotish & Kundli Master",
            tagline = "Deep Parashari & Jaimini birth chart synthesis, Dasha timing & karmic remedies",
            badge = "Most Popular",
            specialty = "Kundli, Career & Dasha Timing",
            experience = "28+ Yrs Vedic Lineage",
            rating = 4.98,
            consultationsCount = "42.5k+",
            languages = listOf("English", "हिन्दी", "Hinglish", "Sanskrit"),
            avatarColor = 0xFFC24E78,
            accentColor = 0xFFD8C58A,
            iconSymbol = "🕉️",
            status = "online",
            isFreeFirstChat = true,
            sampleQuestions = listOf(
                "When will my career breakthrough happen according to my Mahadasha?",
                "Which gemstones or mantras are most auspicious for my Lagna?",
                "What does my 10th house Lord indicate about business vs job?"
            )
        ),
        AISpecialist(
            id = "spec-meera-devi",
            name = "Dr. Meera Devi",
            title = "Relationship, Marriage & Synastry Guide",
            tagline = "Ashtakoot Milan, 7th house Navamsa (D9) soul compatibility & love healing",
            badge = "Love & Marriage",
            specialty = "Marriage, Love & Gun Milan",
            experience = "19+ Yrs Relationship Astrology",
            rating = 4.96,
            consultationsCount = "31.8k+",
            languages = listOf("English", "हिन्दी", "Hinglish"),
            avatarColor = 0xFFD96A8D,
            accentColor = 0xFFF4B400,
            iconSymbol = "🪷",
            status = "online",
            isFreeFirstChat = true,
            sampleQuestions = listOf(
                "What qualities should I look for in a life partner based on my 7th house?",
                "How does Venus in my chart shape my emotional needs in love?",
                "When is the most favorable planetary window for marriage?"
            )
        ),
        AISpecialist(
            id = "spec-tara-numerology",
            name = "Mystic Tara",
            title = "Vedic Numerology & Tarot Oracle",
            tagline = "Chaldean & Mulank/Bhagyank vibration alignment, name correction & daily guidance",
            badge = "Fast Insights",
            specialty = "Numerology, Name & Lucky Dates",
            experience = "15+ Yrs Esoteric Sciences",
            rating = 4.93,
            consultationsCount = "24.1k+",
            languages = listOf("English", "हिन्दी", "Hinglish"),
            avatarColor = 0xFF8B2F55,
            accentColor = 0xFFE6D3A7,
            iconSymbol = "✨",
            status = "online",
            isFreeFirstChat = true,
            sampleQuestions = listOf(
                "What are my lucky dates and numbers this month based on my birth date?",
                "Is my current name vibration aligned with my destiny number?",
                "What is the spiritual message of today's planetary transit for me?"
            )
        ),
        AISpecialist(
            id = "spec-karmic-vashistha",
            name = "Guru Vashistha AI",
            title = "Nakshatra, Past Life & Spiritual Coach",
            tagline = "Rahu-Ketu nodal axis, Atmakaraka soul purpose & Dasha spiritual transformation",
            badge = "Deep Soul",
            specialty = "Rahu-Ketu, Remedies & Dharma",
            experience = "Vedic Sidereal Archive",
            rating = 4.99,
            consultationsCount = "19.4k+",
            languages = listOf("English", "हिन्दी", "Hinglish"),
            avatarColor = 0xFF6B21A8,
            accentColor = 0xFFD8C58A,
            iconSymbol = "🔱",
            status = "online",
            isFreeFirstChat = false,
            sampleQuestions = listOf(
                "What is the karmic lesson of my Rahu and Ketu placements?",
                "What does my birth Nakshatra reveal about my deeper life purpose?",
                "How can I navigate Saturn (Shani) challenges with grace and discipline?"
            )
        )
    )

    val SAMPLE_COMMUNITY_POSTS = listOf(
        CommunityPost(
            id = "post-1",
            authorId = "usr-101",
            authorName = "Kavya Menon",
            authorAvatar = "✨",
            authorSunSign = "Virgo",
            authorMoonSign = "Taurus",
            authorAscendant = "Sagittarius",
            category = "transits",
            title = "How is everyone feeling the current Saturn transit in Pisces?",
            content = "With Saturn moving through the final degrees and shifting focus toward spiritual boundaries and emotional discipline, my 4th house has been super active. Anyone else restructuring their home life or inner routines?",
            tags = listOf("Saturn", "Pisces", "4thHouse", "Transits"),
            likes = 42,
            isLiked = false,
            comments = listOf(
                CommunityComment(
                    id = "c-1",
                    authorName = "Devansh R.",
                    authorSign = "Scorpio",
                    content = "It is transiting my 5th house! Definitely feeling a push to take creative projects much more seriously instead of procrastinating.",
                    createdAt = "2h ago"
                ),
                CommunityComment(
                    id = "c-2",
                    authorName = "Ananya S.",
                    authorSign = "Gemini",
                    content = "10th house transit here. Heavy career responsibilities, but finally seeing concrete recognition for long-term effort.",
                    createdAt = "1h ago"
                )
            ),
            createdAt = "3 hours ago"
        ),
        CommunityPost(
            id = "post-2",
            authorId = "usr-102",
            authorName = "Aarav Kapoor",
            authorAvatar = "🌙",
            authorSunSign = "Leo",
            authorMoonSign = "Scorpio",
            authorAscendant = "Libra",
            category = "placements",
            title = "Sun in Leo + Moon in Scorpio: The Warmth vs Intensity Paradox",
            content = "People first meet my Libra rising and Leo Sun and think I am purely outgoing, but my Scorpio Moon craves deep solitude and transformative conversations. Who else has a Fire Sun + Water Moon combination?",
            tags = listOf("LeoSun", "ScorpioMoon", "BigThree", "NatalChart"),
            likes = 68,
            isLiked = true,
            comments = listOf(
                CommunityComment(
                    id = "c-3",
                    authorName = "Zoya Khan",
                    authorSign = "Aries",
                    content = "Aries Sun, Cancer Moon here! That internal steam engine of fire + water is real. Great intuition when balanced.",
                    createdAt = "4h ago"
                )
            ),
            createdAt = "6 hours ago"
        ),
        CommunityPost(
            id = "post-3",
            authorId = "usr-103",
            authorName = "Rishi Iyer",
            authorAvatar = "🪐",
            authorSunSign = "Capricorn",
            authorMoonSign = "Aquarius",
            authorAscendant = "Taurus",
            category = "compatibility",
            title = "Venus in 7th House Synastry: Immediate familiarity",
            content = "Ran a compatibility report here with my partner and discovered their Venus falls right on my Descendant (7th house cusp). The communication flow score was 91%. Highly recommend checking house overlays!",
            tags = listOf("Synastry", "Venus", "7thHouse", "Relationships"),
            likes = 31,
            isLiked = false,
            comments = emptyList(),
            createdAt = "1 day ago"
        )
    )

    val SAMPLE_NOTIFICATIONS = listOf(
        NotificationItem(
            id = "notif-1",
            title = "Moon enters Taurus today",
            message = "A grounding 48-hour window favors financial planning and sensory rest.",
            type = "transit",
            time = "20m ago",
            isRead = false
        ),
        NotificationItem(
            id = "notif-2",
            title = "Your Daily Cosmic Alignment is ready",
            message = "Focus Score: 88% • Lucky Window: 10:30 AM – 1:15 PM.",
            type = "daily",
            time = "2h ago",
            isRead = false
        ),
        NotificationItem(
            id = "notif-3",
            title = "Venus Trine Natal Jupiter Approaching",
            message = "A harmonious 5-day transit activating your 9th and 1st houses.",
            type = "insight",
            time = "1d ago",
            isRead = true
        )
    )

    // Exact getRealTimeGreeting from lib/utils/time-greeting.ts with 15-language support
    fun getRealTimeGreeting(
        userName: String? = null,
        language: LanguageCode = LanguageCode.EN
    ): RealTimeGreetingInfo {
        val cal = Calendar.getInstance()
        val hours = cal.get(Calendar.HOUR_OF_DAY)

        val (greetingKey, periodLabel) = when (hours) {
            in 5..11 -> "greeting.morning" to "Morning"
            in 12..16 -> "greeting.afternoon" to "Afternoon"
            in 17..20 -> "greeting.evening" to "Evening"
            else -> "greeting.night" to "Night"
        }
        val greeting = com.astronex.app.i18n.AppI18n.t(language, greetingKey)

        val days = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val enDayOfWeek = days[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val dayOfWeek = com.astronex.app.i18n.LocaleUtils.translateWeekday(enDayOfWeek, language)

        val formattedDate = if (language == LanguageCode.EN) {
            val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            "$enDayOfWeek, ${months[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.DAY_OF_MONTH)}"
        } else {
            val sdfIso = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            "$dayOfWeek, ${com.astronex.app.i18n.LocaleUtils.formatDate(sdfIso.format(cal.time), language)}"
        }

        val timeString = if (language == LanguageCode.EN) {
            SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        } else {
            val hm = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            com.astronex.app.i18n.LocaleUtils.formatTime(hm, language)
        }

        val namePart = if (!userName.isNullOrBlank()) ", $userName" else ""
        val fullGreeting = "$greeting$namePart"

        return RealTimeGreetingInfo(
            greeting = greeting,
            dayOfWeek = dayOfWeek,
            formattedDate = formattedDate,
            timeString = timeString,
            fullGreeting = fullGreeting,
            periodLabel = periodLabel
        )
    }
}

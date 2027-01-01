package com.astronex.app.data

import com.astronex.app.model.DailyPanchangData

data class PanchangTimingExplanation(
    val name: String,
    val window: String,
    val badge: String,
    val isFavourable: Boolean,
    val isQuietReflection: Boolean = false,
    val shortExplanation: String
)

data class BeginnerPanchangExplanation(
    val dailyOverview: String,
    val tithiMeaning: String,
    val nakshatraMeaning: String,
    val yogaMeaning: String,
    val karanaMeaning: String,
    val varaMeaning: String,
    val timings: List<PanchangTimingExplanation>,
    val meaningOfTodayPoints: List<String>
)

/**
 * Generates short, simple, beginner-friendly explanations directly from the calculated
 * DailyPanchangData for the selected date and city.
 */
object BeginnerPanchangExplainer {

    fun explain(
        p: DailyPanchangData,
        dateLabel: String,
        cityLabel: String
    ): BeginnerPanchangExplanation {
        val tithiMeaning = tithiTheme(p.tithi.number)
        val nakshatraMeaning = nakshatraTheme(p.nakshatra.name)
        val yogaMeaning = yogaTheme(p.yoga.name)
        val karanaMeaning = karanaTheme(p.karana.name)
        val varaMeaning = varaTheme(p.vara.dayOfWeek)

        val timings = listOf(
            PanchangTimingExplanation(
                name = "Abhijit Muhurat",
                window = "${p.abhijitMuhurta.start} - ${p.abhijitMuhurta.end}",
                badge = "Favourable",
                isFavourable = true,
                shortExplanation = "Traditionally considered a favourable time for beginning important activities."
            ),
            PanchangTimingExplanation(
                name = "Rahu Kaal",
                window = "${p.rahuKaal.start} - ${p.rahuKaal.end}",
                badge = "Avoid",
                isFavourable = false,
                shortExplanation = "Traditionally considered an unfavourable time for starting important activities."
            ),
            PanchangTimingExplanation(
                name = "Amrit Kaal",
                window = "${p.amritKaal.start} - ${p.amritKaal.end}",
                badge = "Favourable",
                isFavourable = true,
                shortExplanation = "Traditionally considered a good window for learning and positive plans."
            ),
            PanchangTimingExplanation(
                name = "Brahma Muhurat",
                window = "${p.brahmaMuhurta.start} - ${p.brahmaMuhurta.end}",
                badge = "Quiet Time",
                isFavourable = true,
                isQuietReflection = true,
                shortExplanation = "Traditionally favoured as a quiet early window for prayer, study, or reflection."
            ),
            PanchangTimingExplanation(
                name = "Yamaganda",
                window = "${p.yamaganda.start} - ${p.yamaganda.end}",
                badge = "Avoid",
                isFavourable = false,
                shortExplanation = "Traditionally better for routine tasks than launching new commitments."
            ),
            PanchangTimingExplanation(
                name = "Gulika Kaal",
                window = "${p.gulika.start} - ${p.gulika.end}",
                badge = "Avoid",
                isFavourable = false,
                shortExplanation = "Traditionally treated as a time to stick with familiar work instead of major starts."
            )
        )

        val specialNote = if (!p.festivalOrSpecialDay.isNullOrBlank()) {
            " Special day: ${p.festivalOrSpecialDay}."
        } else ""

        val dailyOverview = "Favourable time: ${p.abhijitMuhurta.start}–${p.abhijitMuhurta.end}. " +
            "Avoid new starts: ${p.rahuKaal.start}–${p.rahuKaal.end} (Rahu Kaal).$specialNote"

        val goodFocus = if (p.auspiciousActivities.isNotEmpty()) {
            p.auspiciousActivities.take(3).joinToString(", ")
        } else {
            "routine work and simple planning"
        }
        val cautionFocus = if (p.avoidActivities.isNotEmpty()) {
            p.avoidActivities.take(2).joinToString(", ")
        } else {
            "rushed decisions"
        }

        val meaningPoints = listOf(
            "Favourable window: ${p.abhijitMuhurta.start}–${p.abhijitMuhurta.end} for important steps.",
            "Avoid new starts: ${p.rahuKaal.start}–${p.rahuKaal.end} (Rahu Kaal).",
            "Good for: $goodFocus.",
            "Take care with: $cautionFocus."
        )

        return BeginnerPanchangExplanation(
            dailyOverview = dailyOverview,
            tithiMeaning = tithiMeaning,
            nakshatraMeaning = nakshatraMeaning,
            yogaMeaning = yogaMeaning,
            karanaMeaning = karanaMeaning,
            varaMeaning = varaMeaning,
            timings = timings,
            meaningOfTodayPoints = meaningPoints
        )
    }

    private fun tithiTheme(number: Int): String = when (number) {
        1, 16 -> "Good for fresh starts and setting simple goals."
        2, 17 -> "Good for steady progress and planning."
        3, 18 -> "Supports creativity and active work."
        4, 19 -> "Stay patient and avoid arguments."
        5, 20 -> "Good for learning, healing, and talks."
        6, 21 -> "Good for teamwork and practical duties."
        7, 22 -> "Supports travel and friendly plans."
        8, 23 -> "A slower day best for rest and review."
        9, 24 -> "Use patience to finish tough tasks."
        10, 25 -> "Supports work and leadership."
        11, 26 -> "Ekadashi — calm day for simplicity and mindfulness."
        12, 27 -> "Good for family warmth and gratitude."
        13, 28 -> "Good for peace and letting go of stress."
        14, 29 -> "Keep things simple and finish loose ends."
        15 -> "Full Moon — bright day for family and gratitude."
        30 -> "New Moon — quiet day for rest and resetting."
        else -> "Shows today's place in the Moon's monthly cycle."
    }

    private fun nakshatraTheme(name: String): String = when {
        name.contains("Ashwini", true) -> "Quick energy and fresh starts."
        name.contains("Bharani", true) -> "Patience and caring responsibility."
        name.contains("Krittika", true) -> "Clear focus and honesty."
        name.contains("Rohini", true) -> "Growth, comfort, and creativity."
        name.contains("Mrigashira", true) -> "Curiosity, learning, and travel."
        name.contains("Ardra", true) -> "Clearing old things for a fresh start."
        name.contains("Punarvasu", true) -> "Hope and second chances."
        name.contains("Pushya", true) -> "Supportive for learning and steady starts."
        name.contains("Ashlesha", true) -> "Deep thinking and clear boundaries."
        name.contains("Magha", true) -> "Respect, family roots, and elders."
        name.contains("Purva Phalguni", true) -> "Rest, warmth, and social joy."
        name.contains("Uttara Phalguni", true) -> "Fairness and helpful agreements."
        name.contains("Hasta", true) -> "Skill and practical problem-solving."
        name.contains("Chitra", true) -> "Creativity, design, and fresh ideas."
        name.contains("Swati", true) -> "Freedom and peaceful communication."
        name.contains("Vishakha", true) -> "Determination toward long-term goals."
        name.contains("Anuradha", true) -> "Friendship, loyalty, and balance."
        name.contains("Jyeshtha", true) -> "Leadership and mature responsibility."
        name.contains("Mula", true) -> "Getting to the root of a matter."
        name.contains("Purva Ashadha", true) -> "Confidence and clear expression."
        name.contains("Uttara Ashadha", true) -> "Commitment and steady progress."
        name.contains("Shravana", true) -> "Listening, study, and learning."
        name.contains("Dhanishta", true) -> "Teamwork and shared effort."
        name.contains("Shatabhisha", true) -> "Health habits and quiet thinking."
        name.contains("Purva Bhadrapada", true) -> "Reflection and preparing for change."
        name.contains("Uttara Bhadrapada", true) -> "Calm wisdom and steady routines."
        name.contains("Revati", true) -> "Kindness, safe travel, and smooth finishes."
        else -> "Sets the general mood of the day."
    }

    private fun yogaTheme(name: String): String = when {
        name.contains("Siddha", true) || name.contains("Shubha", true) || name.contains("Shiva", true) ||
            name.contains("Sadhya", true) || name.contains("Shobhana", true) || name.contains("Sukarma", true) ||
            name.contains("Brahma", true) || name.contains("Indra", true) || name.contains("Ayushman", true) ||
            name.contains("Saubhagya", true) || name.contains("Dhriti", true) || name.contains("Priti", true) ||
            name.contains("Harshana", true) || name.contains("Vriddhi", true) || name.contains("Variyan", true) ->
            "Favourable pattern for positive effort."
        name.contains("Vaidhriti", true) || name.contains("Vyatipata", true) || name.contains("Ganda", true) ||
            name.contains("Vishkumbha", true) || name.contains("Atiganda", true) || name.contains("Parigha", true) ||
            name.contains("Vajra", true) || name.contains("Shula", true) || name.contains("Vyaghata", true) ->
            "Pause and double-check important choices."
        else ->
            "Neutral Sun–Moon pattern for normal tasks."
    }

    private fun karanaTheme(name: String): String = when {
        name.contains("Vishti", true) || name.contains("Bhadra", true) ->
            "Stick to routine work; pause new launches."
        name.contains("Bava", true) || name.contains("Balava", true) || name.contains("Kaulava", true) ||
            name.contains("Taitila", true) || name.contains("Gara", true) || name.contains("Vanija", true) ->
            "Steady for everyday work and errands."
        else ->
            "Good for wrapping up regular tasks."
    }

    private fun varaTheme(day: String): String = when {
        day.contains("Sunday", true) -> "Energy, confidence, and rest."
        day.contains("Monday", true) -> "Calmness, family, and gentle starts."
        day.contains("Tuesday", true) -> "Courage, fitness, and active tasks."
        day.contains("Wednesday", true) -> "Learning, talking, and planning."
        day.contains("Thursday", true) -> "Wisdom, study, and money planning."
        day.contains("Friday", true) -> "Harmony, relationships, and comfort."
        day.contains("Saturday", true) -> "Patience, organizing, and steady work."
        else -> "Guides the day's overall theme."
    }
}

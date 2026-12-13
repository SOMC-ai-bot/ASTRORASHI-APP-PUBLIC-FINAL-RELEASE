package com.astronex.app.model

data class ReportCatalogueItem(
    val id: String,
    val title: String,
    val category: String, // "Core Blueprints" | "Love & Marriage" | "Timelines & Transits" | "Doshas & Remedies"
    val chapterCount: Int,
    val isFree: Boolean,
    val priceLabel: String,
    val description: String,
    val iconName: String
)

object ReportsEngine {
    val CATALOGUE: List<ReportCatalogueItem> = listOf(
        ReportCatalogueItem(
            "life-insights",
            "Life Insights & Cosmic Blueprint",
            "Core Blueprints",
            10,
            true,
            "Free Report",
            "Master 10-chapter dossier synthesizing Lagna, Moon, Shadbala, all 12 houses, D9, D10, SAV, KP, 120-yr Dasha, Gochar & Jaimini remedies.",
            "WbSunny"
        ),
        ReportCatalogueItem(
            "love-marriage",
            "Love, Marriage & Relational Destiny",
            "Love & Marriage",
            5,
            false,
            "Unlock with Premium (₹59)",
            "5-chapter analysis of 7th house, Venus, Navamsa D9, Upapada Lagna, Mangal verification, and marital timing.",
            "Favorite"
        ),
        ReportCatalogueItem(
            "career-wealth",
            "Career, Dharma & Financial Abundance",
            "Core Blueprints",
            5,
            false,
            "Unlock with Premium (₹59)",
            "5-chapter Dasamsa D10 vocational blueprint, 2nd/11th Dhana Bhavas, Shadbala endurance, and Dasha timing.",
            "Work"
        ),
        ReportCatalogueItem(
            "dosha-remedial",
            "Complete Dosha & Remedial Audit",
            "Doshas & Remedies",
            5,
            false,
            "Unlock with Premium (₹59)",
            "5-chapter verification of Kaal Sarp, Shani Sade Sati phases, Mangal Bhanga, Pitra audit, and balanced Upayas.",
            "Warning"
        ),
        ReportCatalogueItem(
            "vimshottari-timeline",
            "120-Year Vimshottari Dasha Timeline",
            "Timelines & Transits",
            5,
            false,
            "Unlock with Premium (₹59)",
            "5-chapter sequential analysis of all 9 Mahadashas, active Antardashas, Pratyantardashas, and Dasha Sandhi.",
            "Timeline"
        ),
        ReportCatalogueItem(
            "gemstones-mantras",
            "Gemstones, Rudraksha & Sacred Mantras",
            "Doshas & Remedies",
            4,
            false,
            "Unlock with Premium (₹59)",
            "Traditional Trikona gemstone guidance, safety contraindications, Rudraksha pairings, and personal Ishta Devata mantras.",
            "Diamond"
        ),
        ReportCatalogueItem(
            "varshphala",
            "Varshphala (Annual Solar Return)",
            "Timelines & Transits",
            4,
            true,
            "Free Report",
            "4-chapter Tajika annual solar return evaluation, Muntha house progression, Varshesha outlook, and quarterly strategy.",
            "Star"
        ),
        ReportCatalogueItem(
            "transits",
            "Planetary Transits (Gochar) Forecast",
            "Timelines & Transits",
            5,
            false,
            "Unlock with Premium (₹59)",
            "5-chapter live sidereal Gochar evaluation of Saturn, Jupiter, Rahu, Ketu, Tara Bala, and 337-bindu SAV filters.",
            "TrendingUp"
        ),
        ReportCatalogueItem(
            "ashtakoot-matching",
            "Ashtakoot 36-Point Compatibility Report",
            "Love & Marriage",
            4,
            false,
            "Unlock with Premium (₹59)",
            "4-chapter Janma Nakshatra synastry attributes, full 8-Koota breakdown, Nadi/Bhakoot/Mangal checks, and Navamsa sync.",
            "Group"
        ),
        ReportCatalogueItem(
            "numerology-grid",
            "Numerology Blueprint & Lo Shu Grid",
            "Core Blueprints",
            4,
            false,
            "Unlock with Premium (₹59)",
            "4-chapter Mulank, Bhagyank, Kua, Chaldean Name vibration, Lo Shu 3x3 planes of expression, and spatial alignment.",
            "Grid"
        )
    )

    fun generateFullReport(profile: BirthProfile, reportId: String): GeneratedLifeReport {
        val catalogItem = CATALOGUE.find { it.id == reportId } ?: CATALOGUE.first()
        return when (catalogItem.id) {
            "life-insights" -> LifeInsightsReportBuilder.build(profile, catalogItem)
            "love-marriage" -> CareerLoveDoshaReportBuilders.buildLoveMarriage(profile, catalogItem)
            "career-wealth" -> CareerLoveDoshaReportBuilders.buildCareerWealth(profile, catalogItem)
            "dosha-remedial" -> CareerLoveDoshaReportBuilders.buildDoshaRemedial(profile, catalogItem)
            "vimshottari-timeline" -> TimelineRemediesSpecializedBuilders.buildVimshottariTimeline(profile, catalogItem)
            "gemstones-mantras" -> TimelineRemediesSpecializedBuilders.buildGemstonesMantras(profile, catalogItem)
            "varshphala" -> TimelineRemediesSpecializedBuilders.buildVarshphala(profile, catalogItem)
            "transits" -> TimelineRemediesSpecializedBuilders.buildTransits(profile, catalogItem)
            "ashtakoot-matching" -> TimelineRemediesSpecializedBuilders.buildAshtakootMatching(profile, catalogItem)
            "numerology-grid" -> TimelineRemediesSpecializedBuilders.buildNumerologyGrid(profile, catalogItem)
            else -> LifeInsightsReportBuilder.build(profile, catalogItem)
        }
    }
}

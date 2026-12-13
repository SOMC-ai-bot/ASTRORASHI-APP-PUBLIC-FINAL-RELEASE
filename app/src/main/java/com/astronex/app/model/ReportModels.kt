package com.astronex.app.model

import com.astronex.app.data.GemstonePrescription
import com.astronex.app.data.NumerologyResult
import com.astronex.app.data.RudrakshaPrescription
import com.astronex.app.data.TaraChandraResult
import com.astronex.app.data.VarshphalaResult

enum class ReportDiagramType {
    NORTH_INDIAN_D1,
    SOUTH_INDIAN_D1,
    EAST_INDIAN_D1,
    NAVAMSA_D9,
    SHADBALA_BAR,
    ASHTAKAVARGA_BAR,
    DASHA_TIMELINE_BAR,
    TRANSIT_MATRIX,
    ASHTAKOOT_COMPARISON,
    LO_SHU_GRID
}

data class ReportTable(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val columnWeights: List<Float> = emptyList()
)

data class ReportDiagramSpec(
    val type: ReportDiagramType,
    val title: String,
    val caption: String,
    val chart: NatalChart,
    val secondaryChart: NatalChart? = null,
    val shadbala: List<ShadbalaRow> = emptyList(),
    val ashtakavarga: AshtakavargaResult? = null,
    val dasha: VimshottariDashaData? = null,
    val matchResult: KundliMatchResult? = null,
    val numerology: NumerologyResult? = null,
    val transits: List<TransitEvent> = emptyList()
)

data class ReportRemedialItem(
    val category: String,
    val title: String,
    val guidance: String,
    val timing: String
)

data class GeneratedReportChapter(
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val executiveSummary: String = "",
    val contentParagraphs: List<String>,
    val tables: List<ReportTable> = emptyList(),
    val traditionalInsights: List<String> = emptyList(),
    val practicalGuidance: List<String> = emptyList(),
    val chapterDiagram: ReportDiagramSpec? = null,
    val chapterConclusion: String = ""
)

data class GeneratedLifeReport(
    val reportId: String,
    val title: String,
    val subtitle: String = "",
    val badgeText: String = "Chitra Paksha (Lahiri) Sidereal",
    val profileName: String,
    val birthDetailsSummary: String = "",
    val coordinatesSummary: String = "",
    val generatedDate: String,
    val systemNote: String,
    val introductionParagraphs: List<String> = emptyList(),
    val methodologyTable: ReportTable? = null,
    val keyStrengths: List<String> = emptyList(),
    val keyGrowthAreas: List<String> = emptyList(),
    val primaryDiagrams: List<ReportDiagramSpec> = emptyList(),
    val chapters: List<GeneratedReportChapter>,
    val masterRemedies: List<ReportRemedialItem> = emptyList(),
    val overallConclusion: List<String> = emptyList(),
    val disclaimer: String = ""
) {
    fun totalParagraphCount(): Int {
        var count = introductionParagraphs.size + overallConclusion.size
        chapters.forEach { ch ->
            if (ch.executiveSummary.isNotBlank()) count += 1
            count += ch.contentParagraphs.size
            if (ch.chapterConclusion.isNotBlank()) count += 1
        }
        return count
    }

    fun totalBulletCount(): Int {
        var count = keyStrengths.size + keyGrowthAreas.size + masterRemedies.size
        chapters.forEach { ch ->
            count += ch.traditionalInsights.size + ch.practicalGuidance.size
        }
        return count
    }

    fun totalTableCount(): Int {
        val methodCount = if (methodologyTable != null) 1 else 0
        return methodCount + chapters.sumOf { it.tables.size }
    }

    fun totalDiagramCount(): Int {
        return primaryDiagrams.size + chapters.count { it.chapterDiagram != null }
    }

    fun allVisibleStrings(): List<String> = buildList {
        add(title)
        if (subtitle.isNotBlank()) add(subtitle)
        add(profileName)
        if (birthDetailsSummary.isNotBlank()) add(birthDetailsSummary)
        if (coordinatesSummary.isNotBlank()) add(coordinatesSummary)
        add(systemNote)
        addAll(introductionParagraphs)
        methodologyTable?.let { tbl ->
            add(tbl.title)
            addAll(tbl.headers)
            tbl.rows.forEach { addAll(it) }
        }
        addAll(keyStrengths)
        addAll(keyGrowthAreas)
        primaryDiagrams.forEach {
            add(it.title)
            add(it.caption)
        }
        chapters.forEach { ch ->
            add("Chapter ${ch.chapterNumber}: ${ch.title}")
            add(ch.subtitle)
            if (ch.executiveSummary.isNotBlank()) add(ch.executiveSummary)
            addAll(ch.contentParagraphs)
            ch.tables.forEach { tbl ->
                add(tbl.title)
                addAll(tbl.headers)
                tbl.rows.forEach { addAll(it) }
            }
            addAll(ch.traditionalInsights)
            addAll(ch.practicalGuidance)
            ch.chapterDiagram?.let {
                add(it.title)
                add(it.caption)
            }
            if (ch.chapterConclusion.isNotBlank()) add(ch.chapterConclusion)
        }
        masterRemedies.forEach { rem ->
            add("${rem.category}: ${rem.title} — ${rem.guidance} (${rem.timing})")
        }
        addAll(overallConclusion)
        if (disclaimer.isNotBlank()) add(disclaimer)
    }

    fun totalWordCount(): Int {
        return allVisibleStrings()
            .joinToString(" ")
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }
}

data class ReportChartContext(
    val profile: BirthProfile,
    val generatedDate: String,
    val chart: NatalChart,
    val d9Chart: NatalChart,
    val d9Result: NavamsaChartResult,
    val d10Placements: List<Triple<String, String, Int>>,
    val dasha: VimshottariDashaData,
    val yogas: List<DetectedYoga>,
    val mangal: MangalDoshaResult,
    val kaalSarp: KaalSarpDoshaResult,
    val sadeSati: SadeSatiResult,
    val pitra: PitraDoshaResult,
    val shadbala: List<ShadbalaRow>,
    val ashtakavarga: AshtakavargaResult,
    val bhavaChalit: List<BhavaChalitHouse>,
    val karakas: List<CharaKarakaItem>,
    val ishta: IshtaDevataResult,
    val kpSubLords: List<KpSubLordInfo>,
    val transits: List<TransitEvent>,
    val gemstone: GemstonePrescription,
    val rudraksha: RudrakshaPrescription,
    val numerology: NumerologyResult,
    val varshphala: VarshphalaResult,
    val taraChandra: TaraChandraResult,
    val arudhaLagna: Pair<String, Int>,
    val upapadaLagna: Pair<String, Int>
) {
    fun planet(name: String): PlanetPosition? = chart.planets.find { it.name == name }
    fun house(num: Int): HouseCusp? = chart.houses.find { it.house == num }
    fun houseOccupants(num: Int): List<PlanetPosition> = chart.planets.filter { it.house == num }
    fun lordOfHouse(num: Int): String = house(num)?.ruler ?: chart.ascendant.ruler
    fun lordPlacement(num: Int): PlanetPosition? = planet(lordOfHouse(num))
}

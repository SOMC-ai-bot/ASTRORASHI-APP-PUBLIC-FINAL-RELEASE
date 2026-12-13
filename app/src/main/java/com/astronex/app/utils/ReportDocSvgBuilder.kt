package com.astronex.app.utils

import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.*
import kotlin.math.roundToInt

internal object ReportDocSvgBuilder {

    fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    fun buildDiagramSvg(spec: ReportDiagramSpec): String {
        val inner = when (spec.type) {
            ReportDiagramType.NORTH_INDIAN_D1,
            ReportDiagramType.NAVAMSA_D9 -> buildNorthIndianSvg(spec.chart)
            ReportDiagramType.SOUTH_INDIAN_D1 -> buildSouthIndianSvg(spec.chart)
            ReportDiagramType.EAST_INDIAN_D1 -> buildEastIndianSvg(spec.chart)
            ReportDiagramType.SHADBALA_BAR -> buildShadbalaSvg(spec.shadbala)
            ReportDiagramType.ASHTAKAVARGA_BAR -> spec.ashtakavarga?.let { buildAshtakavargaSvg(it) } ?: ""
            ReportDiagramType.DASHA_TIMELINE_BAR -> spec.dasha?.let { buildDashaSvg(it) } ?: ""
            ReportDiagramType.TRANSIT_MATRIX -> buildTransitMatrixSvg(spec.transits)
            ReportDiagramType.ASHTAKOOT_COMPARISON -> spec.matchResult?.let { buildAshtakootSvg(it) } ?: ""
            ReportDiagramType.LO_SHU_GRID -> spec.numerology?.let { buildLoShuSvg(it) } ?: ""
        }
        return """
            <div class="diagram-card">
              <div class="diagram-title">${escapeXml(spec.title)}</div>
              <div class="diagram-caption">${escapeXml(spec.caption)}</div>
              <div class="diagram-wrap">$inner</div>
            </div>
        """.trimIndent()
    }

    private fun buildNorthIndianSvg(chart: NatalChart): String {
        val ascIdx = AstrologyCalculator.ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val coords = listOf(
            Triple(1, 200 to 52, 200 to 108),
            Triple(2, 105 to 36, 105 to 68),
            Triple(3, 34 to 105, 66 to 132),
            Triple(4, 52 to 200, 114 to 200),
            Triple(5, 34 to 295, 66 to 272),
            Triple(6, 105 to 368, 105 to 332),
            Triple(7, 200 to 348, 200 to 292),
            Triple(8, 295 to 368, 295 to 332),
            Triple(9, 366 to 295, 334 to 272),
            Triple(10, 348 to 200, 286 to 200),
            Triple(11, 366 to 105, 334 to 132),
            Triple(12, 295 to 36, 295 to 68)
        )
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 400 400' width='320' height='320' xmlns='http://www.w3.org/2000/svg'>")
        sb.append("<rect x='8' y='8' width='384' height='384' fill='#ffffff' stroke='#c2410c' stroke-width='2'/>")
        sb.append("<line x1='8' y1='8' x2='392' y2='392' stroke='#ea580c' stroke-width='1.3'/>")
        sb.append("<line x1='392' y1='8' x2='8' y2='392' stroke='#ea580c' stroke-width='1.3'/>")
        sb.append("<polygon points='200,8 392,200 200,392 8,200' fill='none' stroke='#c2410c' stroke-width='2'/>")

        coords.forEach { (house, labelPt, planetPt) ->
            val signNum = ((ascIdx + (house - 1)) % 12) + 1
            sb.append("<text x='${labelPt.first}' y='${labelPt.second}' text-anchor='middle' font-size='12' font-weight='700' fill='#0369a1'>$signNum</text>")
            val occ = chart.planets.filter { it.house == house }
            val startY = planetPt.second - ((occ.size - 1) * 13) / 2
            occ.forEachIndexed { i, p ->
                val fill = if (p.isRetrograde) "#b91c1c" else "#0f172a"
                val txt = escapeXml("${p.name.take(2)}${if (p.isRetrograde) "*" else ""} ${p.degree}°")
                sb.append("<text x='${planetPt.first}' y='${startY + i * 13}' text-anchor='middle' font-size='11' font-weight='700' fill='$fill'>$txt</text>")
            }
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildSouthIndianSvg(chart: NatalChart): String {
        val cells = listOf(
            Triple("Pisces", 0, 0), Triple("Aries", 0, 1), Triple("Taurus", 0, 2), Triple("Gemini", 0, 3),
            Triple("Cancer", 1, 3), Triple("Leo", 2, 3), Triple("Virgo", 3, 3), Triple("Libra", 3, 2),
            Triple("Scorpio", 3, 1), Triple("Sagittarius", 3, 0), Triple("Capricorn", 2, 0), Triple("Aquarius", 1, 0)
        )
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 400 400' width='320' height='320' xmlns='http://www.w3.org/2000/svg'>")
        sb.append("<rect x='4' y='4' width='392' height='392' fill='#ffffff' stroke='#c2410c' stroke-width='2'/>")
        val size = 98
        cells.forEach { (sign, r, c) ->
            val x = 4 + c * size
            val y = 4 + r * size
            val isAsc = chart.ascendant.sign == sign
            val bg = if (isAsc) "#ffedd5" else "#ffffff"
            sb.append("<rect x='$x' y='$y' width='$size' height='$size' fill='$bg' stroke='#c2410c' stroke-width='1.2'/>")
            sb.append("<text x='${x + 6}' y='${y + 16}' font-size='10' font-weight='700' fill='#9a3412'>${sign.take(3).uppercase()}${if (isAsc) " ASC" else ""}</text>")
            val occ = chart.planets.filter { it.sign == sign }
            occ.chunked(2).forEachIndexed { idx, pair ->
                val txt = escapeXml(pair.joinToString(" ") { "${it.name.take(2)}${it.degree}°" })
                sb.append("<text x='${x + 6}' y='${y + 34 + idx * 14}' font-size='10' fill='#0f172a'>$txt</text>")
            }
        }
        sb.append("<rect x='102' y='102' width='196' height='196' fill='#fff7ed' stroke='#c2410c' stroke-width='1.2'/>")
        sb.append("<text x='200' y='192' text-anchor='middle' font-size='14' font-weight='700' fill='#9a3412'>South Indian D1</text>")
        sb.append("<text x='200' y='214' text-anchor='middle' font-size='11' fill='#475569'>Lagna: ${escapeXml(chart.ascendant.sign)}</text>")
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildEastIndianSvg(chart: NatalChart): String {
        val signs = listOf(
            Triple("Aries", 200 to 34, 200 to 72), Triple("Taurus", 95 to 28, 95 to 60),
            Triple("Gemini", 36 to 95, 64 to 120), Triple("Cancer", 48 to 200, 92 to 200),
            Triple("Leo", 36 to 305, 64 to 280), Triple("Virgo", 95 to 374, 95 to 340),
            Triple("Libra", 200 to 368, 200 to 326), Triple("Scorpio", 305 to 374, 305 to 340),
            Triple("Sagittarius", 364 to 305, 336 to 280), Triple("Capricorn", 352 to 200, 308 to 200),
            Triple("Aquarius", 364 to 95, 336 to 120), Triple("Pisces", 305 to 28, 305 to 60)
        )
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 400 400' width='320' height='320' xmlns='http://www.w3.org/2000/svg'>")
        sb.append("<rect x='8' y='8' width='384' height='384' fill='#ffffff' stroke='#c2410c' stroke-width='2'/>")
        sb.append("<line x1='135' y1='8' x2='135' y2='392' stroke='#c2410c' stroke-width='1.3'/>")
        sb.append("<line x1='265' y1='8' x2='265' y2='392' stroke='#c2410c' stroke-width='1.3'/>")
        sb.append("<line x1='8' y1='135' x2='392' y2='135' stroke='#c2410c' stroke-width='1.3'/>")
        sb.append("<line x1='8' y1='265' x2='392' y2='265' stroke='#c2410c' stroke-width='1.3'/>")
        sb.append("<line x1='8' y1='8' x2='135' y2='135' stroke='#ea580c' stroke-width='1.2'/>")
        sb.append("<line x1='392' y1='8' x2='265' y2='135' stroke='#ea580c' stroke-width='1.2'/>")
        sb.append("<line x1='8' y1='392' x2='135' y2='265' stroke='#ea580c' stroke-width='1.2'/>")
        sb.append("<line x1='392' y1='392' x2='265' y2='265' stroke='#ea580c' stroke-width='1.2'/>")
        signs.forEach { (sign, lPt, pPt) ->
            val isAsc = chart.ascendant.sign == sign
            sb.append("<text x='${lPt.first}' y='${lPt.second}' text-anchor='middle' font-size='10' font-weight='700' fill='#9a3412'>${sign.take(3).uppercase()}${if (isAsc) "*" else ""}</text>")
            val occ = chart.planets.filter { it.sign == sign }
            val startY = pPt.second - ((occ.size - 1) * 12) / 2
            occ.forEachIndexed { idx, p ->
                sb.append("<text x='${pPt.first}' y='${startY + idx * 12}' text-anchor='middle' font-size='10' fill='#0f172a'>${escapeXml("${p.name.take(2)}${p.degree}°")}</text>")
            }
        }
        sb.append("<text x='200' y='195' text-anchor='middle' font-size='12' font-weight='700' fill='#9a3412'>EAST INDIAN D1</text>")
        sb.append("<text x='200' y='215' text-anchor='middle' font-size='10' fill='#475569'>${escapeXml(chart.ascendant.sign)} Lagna</text>")
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildShadbalaSvg(rows: List<ShadbalaRow>): String {
        val h = (rows.size * 28 + 20).coerceAtLeast(100)
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 560 $h' width='100%' height='$h' xmlns='http://www.w3.org/2000/svg'>")
        rows.forEachIndexed { idx, r ->
            val y = 12 + idx * 28
            val pct = r.percentage.coerceIn(0, 140)
            val fillW = (300.0 * (pct / 120.0).coerceIn(0.06, 1.0)).roundToInt()
            val color = when {
                pct >= 90 -> "#16a34a"
                pct >= 75 -> "#ea580c"
                else -> "#d97706"
            }
            sb.append("<text x='8' y='${y + 13}' font-size='11' font-weight='700' fill='#0f172a'>${escapeXml(r.planet)}</text>")
            sb.append("<rect x='90' y='${y + 3}' width='300' height='12' rx='5' fill='#e2e8f0'/>")
            sb.append("<rect x='90' y='${y + 3}' width='$fillW' height='12' rx='5' fill='$color'/>")
            sb.append("<text x='404' y='${y + 13}' font-size='10.5' fill='#334155'>${r.totalRupas}R (${r.percentage}%)</text>")
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildAshtakavargaSvg(av: AshtakavargaResult): String {
        val maxVal = (av.savTotals.maxOrNull() ?: 40).coerceAtLeast(36)
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 560 190' width='100%' height='190' xmlns='http://www.w3.org/2000/svg'>")
        val thresholdY = 148 - ((28.0 / maxVal) * 124).roundToInt()
        sb.append("<line x1='16' y1='$thresholdY' x2='544' y2='$thresholdY' stroke='#d97706' stroke-dasharray='5,4' stroke-width='1.2'/>")
        val step = 528.0 / 12.0
        av.signs.forEachIndexed { idx, sign ->
            val score = av.savTotals.getOrElse(idx) { 28 }
            val bh = ((score.toDouble() / maxVal) * 124).roundToInt()
            val bx = (16 + idx * step + 8).roundToInt()
            val bw = (step - 16).roundToInt()
            val color = when (sign) {
                av.strongestSign -> "#16a34a"
                av.weakestSign -> "#dc2626"
                else -> if (score >= 28) "#ea580c" else "#f59e0b"
            }
            sb.append("<rect x='$bx' y='${148 - bh}' width='$bw' height='$bh' rx='3' fill='$color'/>")
            sb.append("<text x='${bx + bw / 2}' y='${143 - bh}' text-anchor='middle' font-size='10' font-weight='700' fill='#0f172a'>$score</text>")
            sb.append("<text x='${bx + bw / 2}' y='164' text-anchor='middle' font-size='10' fill='#475569'>${sign.take(2)}</text>")
        }
        sb.append("<text x='16' y='182' font-size='10' fill='#475569'>Dashed = 28 bindus • Peak: ${escapeXml(av.strongestSign)} • Caution: ${escapeXml(av.weakestSign)} (Total ${av.totalBindus})</text>")
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildDashaSvg(dasha: VimshottariDashaData): String {
        val palette = mapOf(
            "Ketu" to "#64748b", "Venus" to "#db2777", "Sun" to "#d97706",
            "Moon" to "#0284c7", "Mars" to "#dc2626", "Rahu" to "#7c3aed",
            "Jupiter" to "#ca8a04", "Saturn" to "#4f46e5", "Mercury" to "#059669"
        )
        val total = dasha.mahadashas.sumOf { it.durationYears }.coerceAtLeast(1.0)
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 560 135' width='100%' height='135' xmlns='http://www.w3.org/2000/svg'>")
        var cx = 12.0
        val usableW = 536.0
        dasha.mahadashas.forEach { m ->
            val sw = (m.durationYears / total) * usableW
            val color = palette[m.lord] ?: "#ea580c"
            val op = if (m.isCurrent) "1" else "0.65"
            sb.append("<rect x='${cx.roundToInt()}' y='8' width='${sw.roundToInt()}' height='26' fill='$color' fill-opacity='$op'/>")
            if (sw > 20) {
                sb.append("<text x='${(cx + sw / 2).roundToInt()}' y='25' text-anchor='middle' font-size='10' font-weight='700' fill='#ffffff'>${m.lord.take(2)}</text>")
            }
            cx += sw
        }
        dasha.mahadashas.forEachIndexed { idx, m ->
            val r = idx / 3
            val c = idx % 3
            val lx = 12 + c * 180
            val ly = 44 + r * 28
            val bg = if (m.isCurrent) "#ffedd5" else "#f8fafc"
            val brd = if (m.isCurrent) "#ea580c" else "#cbd5e1"
            sb.append("<rect x='$lx' y='$ly' width='174' height='24' rx='4' fill='$bg' stroke='$brd'/>")
            sb.append("<text x='${lx + 6}' y='${ly + 11}' font-size='9.5' font-weight='700' fill='#0f172a'>${escapeXml(m.lord)} (${m.durationYears.roundToInt()}y)${if (m.isCurrent) " *" else ""}</text>")
            sb.append("<text x='${lx + 6}' y='${ly + 21}' font-size='8.5' fill='#475569'>${escapeXml(m.startDate)} - ${escapeXml(m.endDate)}</text>")
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildTransitMatrixSvg(transits: List<TransitEvent>): String {
        val items = transits.take(6)
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 560 175' width='100%' height='175' xmlns='http://www.w3.org/2000/svg'>")
        items.forEachIndexed { idx, tr ->
            val r = idx / 2
            val c = idx % 2
            val bx = 8 + c * 274
            val by = 6 + r * 56
            sb.append("<rect x='$bx' y='$by' width='266' height='50' rx='5' fill='#ffffff' stroke='#cbd5e1'/>")
            sb.append("<text x='${bx + 8}' y='${by + 16}' font-size='10.5' font-weight='700' fill='#9a3412'>${escapeXml("${tr.transitPlanet} in ${tr.transitSign} (${tr.intensity})")}</text>")
            sb.append("<text x='${bx + 8}' y='${by + 30}' font-size='9.5' fill='#334155'>${escapeXml(tr.aspectType.take(48))}</text>")
            sb.append("<text x='${bx + 8}' y='${by + 43}' font-size='9' fill='#475569'>${escapeXml(tr.summary.take(54))}</text>")
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildAshtakootSvg(match: KundliMatchResult): String {
        val h = match.kootas.size * 24 + 34
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 560 $h' width='100%' height='$h' xmlns='http://www.w3.org/2000/svg'>")
        sb.append("<text x='8' y='16' font-size='11' font-weight='700' fill='#9a3412'>${escapeXml("${match.personA.name} vs ${match.personB.name}: ${match.totalScore}/${match.maxScore} (${match.percentage}%)")}</text>")
        match.kootas.forEachIndexed { idx, k ->
            val y = 26 + idx * 24
            val frac = if (k.maxScore > 0) (k.score / k.maxScore.toDouble()).coerceIn(0.0, 1.0) else 0.0
            val fw = (270 * frac).roundToInt()
            val color = if (k.isFavourable) "#16a34a" else "#ea580c"
            sb.append("<text x='8' y='${y + 12}' font-size='10.5' fill='#0f172a'>${escapeXml("${k.koota} (${k.area})")}</text>")
            sb.append("<rect x='210' y='${y + 2}' width='270' height='11' rx='4' fill='#e2e8f0'/>")
            if (fw > 0) sb.append("<rect x='210' y='${y + 2}' width='$fw' height='11' rx='4' fill='$color'/>")
            sb.append("<text x='492' y='${y + 12}' font-size='10.5' font-weight='700' fill='#334155'>${k.score}/${k.maxScore}</text>")
        }
        sb.append("</svg>")
        return sb.toString()
    }

    private fun buildLoShuSvg(num: com.astronex.app.data.NumerologyResult): String {
        val matrix = listOf(listOf(4, 9, 2), listOf(3, 5, 7), listOf(8, 1, 6))
        val sb = StringBuilder()
        sb.append("<svg viewBox='0 0 360 270' width='280' height='210' xmlns='http://www.w3.org/2000/svg'>")
        val side = 74
        matrix.forEachIndexed { r, row ->
            row.forEachIndexed { c, d ->
                val count = num.loShuCounts[d] ?: 0
                val x = 68 + c * side
                val y = 10 + r * side
                val bg = if (count > 0) "#ffedd5" else "#f8fafc"
                val txt = if (count > 0) d.toString().repeat(count) else "—"
                sb.append("<rect x='$x' y='$y' width='$side' height='$side' fill='$bg' stroke='#ea580c' stroke-width='1.5'/>")
                sb.append("<text x='${x + side / 2}' y='${y + 42}' text-anchor='middle' font-size='18' font-weight='700' fill='#9a3412'>$txt</text>")
                sb.append("<text x='${x + side / 2}' y='${y + 64}' text-anchor='middle' font-size='9.5' fill='#475569'>Pos $d</text>")
            }
        }
        sb.append("<text x='180' y='254' text-anchor='middle' font-size='10.5' fill='#334155'>Active Planes: ${escapeXml(num.activePlanes.joinToString(" • ").take(70))}</text>")
        sb.append("</svg>")
        return sb.toString()
    }
}

package com.astronex.app.utils

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.*
import kotlin.math.roundToInt

internal object ReportPdfDiagramDrawer {

    fun diagramHeight(type: ReportDiagramType): Float = when (type) {
        ReportDiagramType.NORTH_INDIAN_D1,
        ReportDiagramType.SOUTH_INDIAN_D1,
        ReportDiagramType.EAST_INDIAN_D1,
        ReportDiagramType.NAVAMSA_D9 -> 252f
        ReportDiagramType.ASHTAKAVARGA_BAR,
        ReportDiagramType.SHADBALA_BAR,
        ReportDiagramType.ASHTAKOOT_COMPARISON,
        ReportDiagramType.LO_SHU_GRID -> 212f
        ReportDiagramType.DASHA_TIMELINE_BAR -> 178f
        ReportDiagramType.TRANSIT_MATRIX -> 208f
    }

    fun drawDiagramCard(
        canvas: Canvas,
        spec: ReportDiagramSpec,
        x: Float,
        y: Float,
        width: Float
    ) {
        val height = diagramHeight(spec.type)
        val box = RectF(x, y, x + width, y + height)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFDF9") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDBA74")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(box, 8f, 8f, bgPaint)
        canvas.drawRoundRect(box, 8f, 8f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10f
        }
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8f
        }
        canvas.drawText(spec.title, x + 12f, y + 16f, titlePaint)
        canvas.drawText(spec.caption.take(102), x + 12f, y + 28f, capPaint)

        val contentTop = y + 36f
        val contentHeight = height - 44f
        val contentLeft = x + 12f
        val contentWidth = width - 24f

        when (spec.type) {
            ReportDiagramType.NORTH_INDIAN_D1,
            ReportDiagramType.NAVAMSA_D9 -> {
                val side = minOf(contentWidth, contentHeight)
                val cx = x + (width - side) / 2f
                drawNorthIndian(canvas, spec.chart, cx, contentTop, side)
            }
            ReportDiagramType.SOUTH_INDIAN_D1 -> {
                val side = minOf(contentWidth, contentHeight)
                val cx = x + (width - side) / 2f
                drawSouthIndian(canvas, spec.chart, cx, contentTop, side)
            }
            ReportDiagramType.EAST_INDIAN_D1 -> {
                val side = minOf(contentWidth, contentHeight)
                val cx = x + (width - side) / 2f
                drawEastIndian(canvas, spec.chart, cx, contentTop, side)
            }
            ReportDiagramType.SHADBALA_BAR -> drawShadbalaBars(canvas, spec.shadbala, contentLeft, contentTop, contentWidth, contentHeight)
            ReportDiagramType.ASHTAKAVARGA_BAR -> spec.ashtakavarga?.let { drawAshtakavargaBars(canvas, it, contentLeft, contentTop, contentWidth, contentHeight) }
            ReportDiagramType.DASHA_TIMELINE_BAR -> spec.dasha?.let { drawDashaTimeline(canvas, it, contentLeft, contentTop, contentWidth, contentHeight) }
            ReportDiagramType.TRANSIT_MATRIX -> drawTransitMatrix(canvas, spec.transits, contentLeft, contentTop, contentWidth, contentHeight)
            ReportDiagramType.ASHTAKOOT_COMPARISON -> spec.matchResult?.let { drawAshtakootBars(canvas, it, contentLeft, contentTop, contentWidth, contentHeight) }
            ReportDiagramType.LO_SHU_GRID -> spec.numerology?.let { drawLoShuGrid(canvas, it, contentLeft, contentTop, contentWidth, contentHeight) }
        }
    }

    private fun drawNorthIndian(canvas: Canvas, chart: NatalChart, x: Float, y: Float, size: Float) {
        val ascIdx = AstrologyCalculator.ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        fun sx(v: Float) = x + v * (size / 400f)
        fun sy(v: Float) = y + v * (size / 400f)
        val scale = size / 400f

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFFFF")
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C2410C")
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(sx(8f), sy(8f), sx(392f), sy(392f), boxPaint)
        canvas.drawRect(sx(8f), sy(8f), sx(392f), sy(392f), strokePaint)
        canvas.drawLine(sx(8f), sy(8f), sx(392f), sy(392f), innerPaint)
        canvas.drawLine(sx(392f), sy(8f), sx(8f), sy(392f), innerPaint)

        val diamond = Path().apply {
            moveTo(sx(200f), sy(8f))
            lineTo(sx(392f), sy(200f))
            lineTo(sx(200f), sy(392f))
            lineTo(sx(8f), sy(200f))
            close()
        }
        canvas.drawPath(diamond, strokePaint)

        val coords = listOf(
            Triple(1, 200f to 52f, 200f to 108f),
            Triple(2, 105f to 36f, 105f to 68f),
            Triple(3, 34f to 105f, 66f to 132f),
            Triple(4, 52f to 200f, 114f to 200f),
            Triple(5, 34f to 295f, 66f to 272f),
            Triple(6, 105f to 368f, 105f to 332f),
            Triple(7, 200f to 348f, 200f to 292f),
            Triple(8, 295f to 368f, 295f to 332f),
            Triple(9, 366f to 295f, 334f to 272f),
            Triple(10, 348f to 200f, 286f to 200f),
            Triple(11, 366f to 105f, 334f to 132f),
            Triple(12, 295f to 36f, 295f to 68f)
        )
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0369A1")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 11f * scale
            textAlign = Paint.Align.CENTER
        }
        val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10f * scale
            textAlign = Paint.Align.CENTER
        }

        coords.forEach { (house, labelPt, planetPt) ->
            val signNum = ((ascIdx + (house - 1)) % 12) + 1
            canvas.drawText(signNum.toString(), sx(labelPt.first), sy(labelPt.second), signPaint)
            val occ = chart.planets.filter { it.house == house }
            val startY = planetPt.second - ((occ.size - 1) * 12f) / 2f
            occ.forEachIndexed { i, p ->
                planetPaint.color = if (p.isRetrograde) Color.parseColor("#B91C1C") else Color.parseColor("#0F172A")
                val tag = "${p.name.take(2)}${if (p.isRetrograde) "*" else ""} ${p.degree}°"
                canvas.drawText(tag, sx(planetPt.first), sy(startY + i * 12f), planetPaint)
            }
        }
    }

    private fun drawSouthIndian(canvas: Canvas, chart: NatalChart, x: Float, y: Float, size: Float) {
        val cell = size / 4f
        val signs = listOf(
            Triple("Pisces", 0, 0), Triple("Aries", 0, 1), Triple("Taurus", 0, 2), Triple("Gemini", 0, 3),
            Triple("Cancer", 1, 3), Triple("Leo", 2, 3), Triple("Virgo", 3, 3), Triple("Libra", 3, 2),
            Triple("Scorpio", 3, 1), Triple("Sagittarius", 3, 0), Triple("Capricorn", 2, 0), Triple("Aquarius", 1, 0)
        )
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C2410C")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val ascFill = Paint().apply { color = Color.parseColor("#FFEDD5") }
        val cellFill = Paint().apply { color = Color.WHITE }
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.2f
        }
        val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 7f
        }

        signs.forEach { (sign, r, c) ->
            val cx = x + c * cell
            val cy = y + r * cell
            val isAsc = chart.ascendant.sign == sign
            canvas.drawRect(cx, cy, cx + cell, cy + cell, if (isAsc) ascFill else cellFill)
            canvas.drawRect(cx, cy, cx + cell, cy + cell, borderPaint)
            canvas.drawText(sign.take(3).uppercase() + if (isAsc) " ASC" else "", cx + 4f, cy + 10f, signPaint)
            val occ = chart.planets.filter { it.sign == sign }
            occ.chunked(2).forEachIndexed { rowIdx, pair ->
                val line = pair.joinToString(" ") { "${it.name.take(2)}${it.degree}°" }
                canvas.drawText(line, cx + 4f, cy + 20f + rowIdx * 9.5f, planetPaint)
            }
        }
        val centerBox = RectF(x + cell, y + cell, x + 3 * cell, y + 3 * cell)
        canvas.drawRect(centerBox, cellFill)
        canvas.drawRect(centerBox, borderPaint)
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("South Indian D1", x + size / 2f, y + size / 2f - 4f, centerPaint)
        centerPaint.textSize = 8f
        centerPaint.color = Color.parseColor("#475569")
        canvas.drawText("Lagna: ${chart.ascendant.sign}", x + size / 2f, y + size / 2f + 10f, centerPaint)
    }

    private fun drawEastIndian(canvas: Canvas, chart: NatalChart, x: Float, y: Float, size: Float) {
        val scale = size / 400f
        fun sx(v: Float) = x + v * scale
        fun sy(v: Float) = y + v * scale
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C2410C")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val bg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(sx(8f), sy(8f), sx(392f), sy(392f), bg)
        canvas.drawRect(sx(8f), sy(8f), sx(392f), sy(392f), stroke)
        canvas.drawLine(sx(135f), sy(8f), sx(135f), sy(392f), stroke)
        canvas.drawLine(sx(265f), sy(8f), sx(265f), sy(392f), stroke)
        canvas.drawLine(sx(8f), sy(135f), sx(392f), sy(135f), stroke)
        canvas.drawLine(sx(8f), sy(265f), sx(392f), sy(265f), stroke)
        canvas.drawLine(sx(8f), sy(8f), sx(135f), sy(135f), stroke)
        canvas.drawLine(sx(392f), sy(8f), sx(265f), sy(135f), stroke)
        canvas.drawLine(sx(8f), sy(392f), sx(135f), sy(265f), stroke)
        canvas.drawLine(sx(392f), sy(392f), sx(265f), sy(265f), stroke)

        val eastSigns = listOf(
            Triple("Aries", 200f to 36f, 200f to 76f),
            Triple("Taurus", 95f to 30f, 95f to 64f),
            Triple("Gemini", 36f to 95f, 64f to 120f),
            Triple("Cancer", 48f to 200f, 92f to 200f),
            Triple("Leo", 36f to 305f, 64f to 280f),
            Triple("Virgo", 95f to 372f, 95f to 338f),
            Triple("Libra", 200f to 366f, 200f to 326f),
            Triple("Scorpio", 305f to 372f, 305f to 338f),
            Triple("Sagittarius", 364f to 305f, 336f to 280f),
            Triple("Capricorn", 352f to 200f, 308f to 200f),
            Triple("Aquarius", 364f to 95f, 336f to 120f),
            Triple("Pisces", 305f to 30f, 305f to 64f)
        )
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.5f * scale
            textAlign = Paint.Align.CENTER
        }
        val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9f * scale
            textAlign = Paint.Align.CENTER
        }
        eastSigns.forEach { (sign, lPt, pPt) ->
            val isAsc = chart.ascendant.sign == sign
            canvas.drawText(sign.take(3).uppercase() + if (isAsc) "*" else "", sx(lPt.first), sy(lPt.second), signPaint)
            val occ = chart.planets.filter { it.sign == sign }
            val startY = pPt.second - ((occ.size - 1) * 11f) / 2f
            occ.forEachIndexed { idx, p ->
                canvas.drawText("${p.name.take(2)}${p.degree}°", sx(pPt.first), sy(startY + idx * 11f), planetPaint)
            }
        }
        canvas.drawText("EAST D1", sx(200f), sy(196f), signPaint)
        canvas.drawText(chart.ascendant.sign, sx(200f), sy(214f), planetPaint)
    }

    private fun drawShadbalaBars(canvas: Canvas, rows: List<ShadbalaRow>, x: Float, y: Float, w: Float, h: Float) {
        if (rows.isEmpty()) return
        val rowStep = (h / rows.size).coerceAtMost(24f)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.5f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }
        val trackPaint = Paint().apply { color = Color.parseColor("#E2E8F0") }
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        rows.forEachIndexed { idx, r ->
            val ry = y + idx * rowStep + 4f
            val barX = x + 62f
            val barW = (w - 154f).coerceAtLeast(80f)
            val pct = r.percentage.coerceIn(0, 140)
            val fillW = barW * (pct / 120f).coerceIn(0.06f, 1f)
            barPaint.color = when {
                pct >= 90 -> Color.parseColor("#16A34A")
                pct >= 75 -> Color.parseColor("#EA580C")
                else -> Color.parseColor("#D97706")
            }
            canvas.drawText(r.planet, x, ry + 8f, labelPaint)
            canvas.drawRoundRect(RectF(barX, ry + 1f, barX + barW, ry + 10f), 4f, 4f, trackPaint)
            canvas.drawRoundRect(RectF(barX, ry + 1f, barX + fillW, ry + 10f), 4f, 4f, barPaint)
            canvas.drawText("${r.totalRupas}R (${r.percentage}%)", x + w, ry + 8f, valPaint)
        }
    }

    private fun drawAshtakavargaBars(canvas: Canvas, av: AshtakavargaResult, x: Float, y: Float, w: Float, h: Float) {
        val maxVal = (av.savTotals.maxOrNull() ?: 40).coerceAtLeast(36)
        val chartH = h - 30f
        val baseY = y + chartH
        val step = w / 12f
        val barW = step * 0.62f

        val thresholdY = baseY - (28f / maxVal) * (chartH - 16f)
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D97706")
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
        }
        canvas.drawLine(x, thresholdY, x + w, thresholdY, dashPaint)

        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        av.signs.forEachIndexed { idx, sign ->
            val score = av.savTotals.getOrElse(idx) { 28 }
            val bh = (score.toFloat() / maxVal) * (chartH - 16f)
            val bx = x + idx * step + (step - barW) / 2f
            barPaint.color = when (sign) {
                av.strongestSign -> Color.parseColor("#16A34A")
                av.weakestSign -> Color.parseColor("#DC2626")
                else -> if (score >= 28) Color.parseColor("#EA580C") else Color.parseColor("#F59E0B")
            }
            canvas.drawRoundRect(RectF(bx, baseY - bh, bx + barW, baseY), 3f, 3f, barPaint)
            canvas.drawText(score.toString(), bx + barW / 2f, baseY - bh - 3f, numPaint)
            canvas.drawText(sign.take(2), bx + barW / 2f, baseY + 11f, signPaint)
        }
        signPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Dashed = 28 bindus • Peak: ${av.strongestSign} • Caution: ${av.weakestSign} (Total ${av.totalBindus})", x, y + h - 2f, signPaint)
    }

    private fun drawDashaTimeline(canvas: Canvas, dasha: VimshottariDashaData, x: Float, y: Float, w: Float, h: Float) {
        val palette = mapOf(
            "Ketu" to "#64748B", "Venus" to "#DB2777", "Sun" to "#D97706",
            "Moon" to "#0284C7", "Mars" to "#DC2626", "Rahu" to "#7C3AED",
            "Jupiter" to "#CA8A04", "Saturn" to "#4F46E5", "Mercury" to "#059669"
        )
        val total = dasha.mahadashas.sumOf { it.durationYears }.coerceAtLeast(1.0)
        var cx = x
        val segPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val segText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        dasha.mahadashas.forEach { m ->
            val sw = ((m.durationYears / total) * w).toFloat()
            val c = Color.parseColor(palette[m.lord] ?: "#EA580C")
            segPaint.color = c
            segPaint.alpha = if (m.isCurrent) 255 else 175
            canvas.drawRect(cx, y + 4f, cx + sw, y + 28f, segPaint)
            if (sw > 18f) {
                canvas.drawText(m.lord.take(2), cx + sw / 2f, y + 19f, segText)
            }
            cx += sw
        }

        val colW = w / 3f
        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 7.8f }
        dasha.mahadashas.forEachIndexed { idx, m ->
            val r = idx / 3
            val c = idx % 3
            val lx = x + c * colW
            val ly = y + 44f + r * 30f
            val cardRect = RectF(lx + 2f, ly, lx + colW - 4f, ly + 25f)
            val cardFill = Paint().apply {
                color = if (m.isCurrent) Color.parseColor("#FFEDD5") else Color.parseColor("#F8FAFC")
            }
            val cardStroke = Paint().apply {
                color = if (m.isCurrent) Color.parseColor("#EA580C") else Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = if (m.isCurrent) 1.3f else 0.7f
            }
            canvas.drawRoundRect(cardRect, 4f, 4f, cardFill)
            canvas.drawRoundRect(cardRect, 4f, 4f, cardStroke)
            legendPaint.color = Color.parseColor("#0F172A")
            legendPaint.typeface = if (m.isCurrent) Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) else Typeface.DEFAULT
            canvas.drawText("${m.lord} (${m.durationYears.roundToInt()}y)${if (m.isCurrent) " ★" else ""}", lx + 8f, ly + 11f, legendPaint)
            legendPaint.color = Color.parseColor("#475569")
            legendPaint.typeface = Typeface.DEFAULT
            canvas.drawText("${m.startDate} → ${m.endDate}", lx + 8f, ly + 21f, legendPaint)
        }
    }

    private fun drawTransitMatrix(canvas: Canvas, transits: List<TransitEvent>, x: Float, y: Float, w: Float, h: Float) {
        val items = transits.take(6)
        val colW = w / 2f
        val boxH = (h - 8f) / 3f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.2f
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 7.4f
        }
        items.forEachIndexed { idx, tr ->
            val r = idx / 2
            val c = idx % 2
            val bx = x + c * colW
            val by = y + r * boxH
            val rect = RectF(bx + 2f, by + 2f, bx + colW - 4f, by + boxH - 4f)
            canvas.drawRoundRect(rect, 5f, 5f, Paint().apply { color = Color.WHITE })
            canvas.drawRoundRect(rect, 5f, 5f, Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            })
            canvas.drawText("${tr.transitPlanet} in ${tr.transitSign} (${tr.intensity})", bx + 8f, by + 15f, titlePaint)
            canvas.drawText(tr.aspectType.take(46), bx + 8f, by + 27f, subPaint)
            canvas.drawText(tr.summary.take(52), bx + 8f, by + 39f, subPaint)
        }
    }

    private fun drawAshtakootBars(canvas: Canvas, match: KundliMatchResult, x: Float, y: Float, w: Float, h: Float) {
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.8f
        }
        canvas.drawText("${match.personA.name} vs ${match.personB.name} — Total: ${match.totalScore}/${match.maxScore} (${match.percentage}%)", x, y + 10f, headPaint)
        val listTop = y + 20f
        val step = ((h - 24f) / match.kootas.size.coerceAtLeast(1)).coerceAtMost(20f)
        val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A"); textSize = 8f }
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155"); textSize = 8f; textAlign = Paint.Align.RIGHT }
        val track = Paint().apply { color = Color.parseColor("#E2E8F0") }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        match.kootas.forEachIndexed { idx, k ->
            val ry = listTop + idx * step
            val bx = x + 98f
            val bw = (w - 148f).coerceAtLeast(60f)
            val frac = if (k.maxScore > 0) (k.score / k.maxScore.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
            fill.color = if (k.isFavourable) Color.parseColor("#16A34A") else Color.parseColor("#EA580C")
            canvas.drawText("${k.koota} (${k.area})", x, ry + 8f, lblPaint)
            canvas.drawRoundRect(RectF(bx, ry + 1f, bx + bw, ry + 9f), 3f, 3f, track)
            if (frac > 0f) canvas.drawRoundRect(RectF(bx, ry + 1f, bx + bw * frac, ry + 9f), 3f, 3f, fill)
            canvas.drawText("${k.score}/${k.maxScore}", x + w, ry + 8f, scorePaint)
        }
    }

    private fun drawLoShuGrid(canvas: Canvas, num: com.astronex.app.data.NumerologyResult, x: Float, y: Float, w: Float, h: Float) {
        val gridSide = minOf(w * 0.56f, h - 26f)
        val gx = x + (w - gridSide) / 2f
        val cell = gridSide / 3f
        val matrix = listOf(listOf(4, 9, 2), listOf(3, 5, 7), listOf(8, 1, 6))
        val fillActive = Paint().apply { color = Color.parseColor("#FFEDD5") }
        val fillEmpty = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val border = Paint().apply { color = Color.parseColor("#EA580C"); style = Paint.Style.STROKE; strokeWidth = 1f }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 13f
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        matrix.forEachIndexed { r, row ->
            row.forEachIndexed { c, digit ->
                val count = num.loShuCounts[digit] ?: 0
                val cx = gx + c * cell
                val cy = y + r * cell
                canvas.drawRect(cx, cy, cx + cell, cy + cell, if (count > 0) fillActive else fillEmpty)
                canvas.drawRect(cx, cy, cx + cell, cy + cell, border)
                val label = if (count > 0) digit.toString().repeat(count) else "—"
                canvas.drawText(label, cx + cell / 2f, cy + cell / 2f + 2f, valPaint)
                canvas.drawText("Pos $digit", cx + cell / 2f, cy + cell - 6f, subPaint)
            }
        }
        canvas.drawText("Active Planes: ${num.activePlanes.joinToString(" • ").take(88)}", x + w / 2f, y + h - 4f, subPaint)
    }
}

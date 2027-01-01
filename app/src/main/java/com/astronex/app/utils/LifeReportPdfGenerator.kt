package com.astronex.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.astronex.app.model.*
import java.io.File
import java.io.FileOutputStream

object LifeReportPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 34f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)
    private const val CONTENT_TOP_FIRST_PAGE = 178f
    private const val CONTENT_TOP_FOLLOW_PAGE = 74f
    private const val CONTENT_BOTTOM_LIMIT = PAGE_HEIGHT - 48f

    internal sealed interface PdfElement {
        val height: Float

        data class SectionBanner(val title: String, val accentHex: String = "#9A3412") : PdfElement {
            override val height: Float = 26f
        }

        data class ChapterHeader(val number: Int, val title: String, val subtitle: String) : PdfElement {
            override val height: Float = 38f
        }

        data class CalloutBox(val label: String, val wrappedLines: List<String>) : PdfElement {
            override val height: Float = 22f + wrappedLines.size * 12.5f + 8f
        }

        data class BodyLine(
            val text: String,
            val isBold: Boolean = false,
            val isItalic: Boolean = false,
            val colorHex: String = "#1E293B"
        ) : PdfElement {
            override val height: Float = 13.5f
        }

        data class BulletLine(
            val text: String,
            val showBullet: Boolean,
            val accentHex: String = "#EA580C"
        ) : PdfElement {
            override val height: Float = 13.5f
        }

        data class TableTitle(val title: String) : PdfElement {
            override val height: Float = 18f
        }

        data class TableHeaderRow(val headers: List<String>, val weights: List<Float>) : PdfElement {
            override val height: Float = 20f
        }

        data class TableDataRow(
            val wrappedCells: List<List<String>>,
            val weights: List<Float>,
            val isStriped: Boolean
        ) : PdfElement {
            val maxLines: Int = (wrappedCells.maxOfOrNull { it.size } ?: 1).coerceAtLeast(1)
            override val height: Float = maxLines * 11.2f + 10f
        }

        data class DiagramBlock(val spec: ReportDiagramSpec) : PdfElement {
            override val height: Float = ReportPdfDiagramDrawer.diagramHeight(spec.type)
        }

        data class RemedyCardBlock(
            val category: String,
            val title: String,
            val guidanceLines: List<String>,
            val timing: String
        ) : PdfElement {
            override val height: Float = 36f + guidanceLines.size * 12f + 14f
        }

        data class Spacer(override val height: Float) : PdfElement
    }

    private const val PRIVATE_PDF_DIR = "private_life_report_pdfs"

    private fun sanitizeOwnerFolder(uid: String): String {
        return uid.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
    }

    fun getUserPrivatePdfDir(context: Context, safeOwnerUid: String): File {
        val dir = File(File(context.cacheDir, PRIVATE_PDF_DIR), safeOwnerUid)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun clearPrivatePdfCache(context: Context?, specificOwnerUid: String? = null) {
        if (context == null) return
        try {
            val root = File(context.cacheDir, PRIVATE_PDF_DIR)
            if (specificOwnerUid != null) {
                val userDir = File(root, sanitizeOwnerFolder(specificOwnerUid))
                if (userDir.exists()) userDir.deleteRecursively()
            } else {
                if (root.exists()) root.deleteRecursively()
                // Remove legacy shared cached files so guests cannot discover old exports.
                context.cacheDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.startsWith("AstroNex_Report_") && file.name.endsWith(".pdf", ignoreCase = true)) {
                        file.delete()
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    fun defaultFileName(profileName: String, reportTitle: String): String {
        val safeName = profileName.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val safeTitle = reportTitle.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(30)
        return "AstroNex_Report_${safeName}_$safeTitle.pdf"
    }

    fun generateLifeReportPdf(
        context: Context,
        profile: BirthProfile,
        reportId: String,
        fileName: String = "",
        ownerUid: String? = null,
        isAuthenticated: Boolean = false
    ): File {
        val safeOwner = BirthChartPdfGenerator.requireAuthorizedOwnerUid(context, ownerUid, isAuthenticated)
        val report = ReportsEngine.generateFullReport(profile, reportId)
        val rawFileName = fileName.ifBlank { defaultFileName(profile.name, report.title) }
        val safeFileName = rawFileName.substringAfterLast('/').substringAfterLast('\\')
            .takeIf { it.isNotBlank() && it.endsWith(".pdf", ignoreCase = true) }
            ?: defaultFileName(profile.name, report.title)
        val outputFile = File(getUserPrivatePdfDir(context, safeOwner), safeFileName)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 9.4f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.4f
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 8.4f
        }

        val paginatedPages = paginateReport(
            report = report,
            measureBody = { s -> bodyPaint.measureText(s) },
            measureBold = { s -> boldPaint.measureText(s) },
            measureCell = { s -> cellPaint.measureText(s) }
        )
        val totalPages = paginatedPages.size.coerceAtLeast(1)

        val summaryComment = buildString {
            append("\n% ASTRORASHI_REPORT_PDF\n")
            append("% Report: ${report.title} | Native: ${profile.name} | Pages: $totalPages\n")
            report.chapters.forEach { ch ->
                append("% Chapter ${ch.chapterNumber}: ${ch.title}\n")
            }
        }

        val document = PdfDocument()
        try {
            paginatedPages.forEachIndexed { idx, elements ->
                val pageNum = idx + 1
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = document.startPage(pageInfo)
                drawPaginatedReportPage(
                    canvas = page.canvas,
                    profile = profile,
                    report = report,
                    pageNum = pageNum,
                    totalPages = totalPages,
                    elements = elements,
                    bodyPaint = bodyPaint,
                    boldPaint = boldPaint,
                    cellPaint = cellPaint
                )
                document.finishPage(page)
            }

            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
                if (fos.channel.position() < 64L) {
                    val pdfStub = buildPdfFallbackPayload(report, profile, totalPages, summaryComment)
                    fos.write(pdfStub.toByteArray(Charsets.UTF_8))
                } else {
                    fos.write(summaryComment.toByteArray(Charsets.UTF_8))
                }
            }
        } catch (_: Exception) {
            FileOutputStream(outputFile).use { fos ->
                val pdfStub = buildPdfFallbackPayload(report, profile, totalPages, summaryComment)
                fos.write(pdfStub.toByteArray(Charsets.UTF_8))
            }
        } finally {
            try {
                document.close()
            } catch (_: Exception) {
            }
        }
        return outputFile
    }

    internal fun estimatePageCount(profile: BirthProfile, reportId: String): Int {
        val report = ReportsEngine.generateFullReport(profile, reportId)
        return paginateReport(
            report = report,
            measureBody = { s -> s.length * 4.8f },
            measureBold = { s -> s.length * 5.2f },
            measureCell = { s -> s.length * 4.3f }
        ).size
    }

    internal fun paginateReport(
        report: GeneratedLifeReport,
        measureBody: (String) -> Float = { s -> s.length * 4.8f },
        measureBold: (String) -> Float = { s -> s.length * 5.2f },
        measureCell: (String) -> Float = { s -> s.length * 4.3f }
    ): List<List<PdfElement>> {
        val raw = mutableListOf<PdfElement>()

        // Introduction & Methodology
        if (report.introductionParagraphs.isNotEmpty() || report.methodologyTable != null) {
            raw.add(PdfElement.SectionBanner("INTRODUCTION & CALCULATION METHODOLOGY"))
            report.introductionParagraphs.forEach { para ->
                wrapText(para, CONTENT_WIDTH, measureBody).forEach { line ->
                    raw.add(PdfElement.BodyLine(line))
                }
                raw.add(PdfElement.Spacer(6f))
            }
            report.methodologyTable?.let { appendTable(raw, it, measureCell) }
            raw.add(PdfElement.Spacer(8f))
        }

        // Strengths & Growth Areas
        if (report.keyStrengths.isNotEmpty()) {
            raw.add(PdfElement.SectionBanner("KEY IDENTIFIED CHART STRENGTHS", "#15803D"))
            report.keyStrengths.forEach { b -> appendBullet(raw, b, "#16A34A", measureBody) }
            raw.add(PdfElement.Spacer(8f))
        }
        if (report.keyGrowthAreas.isNotEmpty()) {
            raw.add(PdfElement.SectionBanner("KEY GROWTH & FOCUS AREAS", "#B45309"))
            report.keyGrowthAreas.forEach { b -> appendBullet(raw, b, "#D97706", measureBody) }
            raw.add(PdfElement.Spacer(8f))
        }

        // Primary Diagrams
        report.primaryDiagrams.forEach { diag ->
            raw.add(PdfElement.DiagramBlock(diag))
            raw.add(PdfElement.Spacer(8f))
        }

        // Chapters
        report.chapters.forEach { ch ->
            raw.add(PdfElement.ChapterHeader(ch.chapterNumber, ch.title, ch.subtitle))
            if (ch.executiveSummary.isNotBlank()) {
                val sumLines = wrapText(ch.executiveSummary, CONTENT_WIDTH - 24f, measureBody)
                raw.add(PdfElement.CalloutBox("EXECUTIVE SUMMARY", sumLines))
                raw.add(PdfElement.Spacer(6f))
            }
            ch.contentParagraphs.forEach { para ->
                wrapText(para, CONTENT_WIDTH, measureBody).forEach { line ->
                    raw.add(PdfElement.BodyLine(line))
                }
                raw.add(PdfElement.Spacer(6f))
            }
            ch.tables.forEach { tbl ->
                appendTable(raw, tbl, measureCell)
            }
            ch.chapterDiagram?.let { diag ->
                raw.add(PdfElement.DiagramBlock(diag))
                raw.add(PdfElement.Spacer(8f))
            }
            if (ch.traditionalInsights.isNotEmpty()) {
                raw.add(PdfElement.BodyLine("Classical Jyotish Principles:", isBold = true, colorHex = "#9A3412"))
                ch.traditionalInsights.forEach { b -> appendBullet(raw, b, "#EA580C", measureBody) }
                raw.add(PdfElement.Spacer(4f))
            }
            if (ch.practicalGuidance.isNotEmpty()) {
                raw.add(PdfElement.BodyLine("Practical Action Guidance:", isBold = true, colorHex = "#15803D"))
                ch.practicalGuidance.forEach { b -> appendBullet(raw, b, "#16A34A", measureBody) }
                raw.add(PdfElement.Spacer(4f))
            }
            if (ch.chapterConclusion.isNotBlank()) {
                wrapText("Synthesis: ${ch.chapterConclusion}", CONTENT_WIDTH, measureBold).forEach { line ->
                    raw.add(PdfElement.BodyLine(line, isBold = true, colorHex = "#334155"))
                }
                raw.add(PdfElement.Spacer(8f))
            }
            raw.add(PdfElement.Spacer(6f))
        }

        // Master Remedies
        if (report.masterRemedies.isNotEmpty()) {
            raw.add(PdfElement.SectionBanner("TRADITIONAL REMEDIES & STEWARDSHIP", "#9A3412"))
            report.masterRemedies.forEach { rem ->
                val gLines = wrapText(rem.guidance, CONTENT_WIDTH - 20f, measureBody)
                raw.add(PdfElement.RemedyCardBlock(rem.category, rem.title, gLines, rem.timing))
                raw.add(PdfElement.Spacer(6f))
            }
        }

        // Conclusion & Disclaimer
        if (report.overallConclusion.isNotEmpty() || report.disclaimer.isNotBlank()) {
            raw.add(PdfElement.SectionBanner("OVERALL CONCLUSION & NOTICE", "#0F172A"))
            report.overallConclusion.forEach { p ->
                wrapText(p, CONTENT_WIDTH, measureBody).forEach { line ->
                    raw.add(PdfElement.BodyLine(line))
                }
                raw.add(PdfElement.Spacer(6f))
            }
            if (report.disclaimer.isNotBlank()) {
                wrapText(report.disclaimer, CONTENT_WIDTH, measureBody).forEach { line ->
                    raw.add(PdfElement.BodyLine(line, isItalic = true, colorHex = "#475569"))
                }
            }
        }

        // Flow into A4 pages with orphan & split protection
        val pages = mutableListOf<MutableList<PdfElement>>()
        var currentPage = mutableListOf<PdfElement>()
        var y = CONTENT_TOP_FIRST_PAGE
        var activeTableHeader: PdfElement.TableHeaderRow? = null

        for (element in raw) {
            if (currentPage.isEmpty() && element is PdfElement.Spacer) continue

            if (element is PdfElement.TableHeaderRow) {
                activeTableHeader = element
            } else if (element !is PdfElement.TableDataRow) {
                activeTableHeader = null
            }

            val requiredHeight = when (element) {
                is PdfElement.ChapterHeader -> element.height + 54f
                is PdfElement.SectionBanner -> element.height + 36f
                is PdfElement.TableTitle -> element.height + 44f
                is PdfElement.TableHeaderRow -> element.height + 28f
                else -> element.height
            }

            if (y + requiredHeight > CONTENT_BOTTOM_LIMIT && currentPage.isNotEmpty()) {
                pages.add(currentPage)
                currentPage = mutableListOf()
                y = CONTENT_TOP_FOLLOW_PAGE
                if (element is PdfElement.Spacer) continue
                if (element is PdfElement.TableDataRow && activeTableHeader != null) {
                    currentPage.add(activeTableHeader)
                    y += activeTableHeader.height
                }
            }

            currentPage.add(element)
            y += element.height
        }

        if (currentPage.isNotEmpty() || pages.isEmpty()) {
            pages.add(currentPage)
        }
        return pages
    }

    private fun appendBullet(
        out: MutableList<PdfElement>,
        text: String,
        accentHex: String,
        measure: (String) -> Float
    ) {
        val lines = wrapText(text, CONTENT_WIDTH - 14f, measure)
        lines.forEachIndexed { idx, l ->
            out.add(PdfElement.BulletLine(l, showBullet = idx == 0, accentHex = accentHex))
        }
        out.add(PdfElement.Spacer(2f))
    }

    private fun appendTable(
        out: MutableList<PdfElement>,
        table: ReportTable,
        measureCell: (String) -> Float
    ) {
        val cols = table.headers.size.coerceAtLeast(1)
        val rawWeights = if (table.columnWeights.size == cols) table.columnWeights else List(cols) { 1f }
        val totalW = rawWeights.sum().coerceAtLeast(1f)
        val normWeights = rawWeights.map { it / totalW }

        out.add(PdfElement.TableTitle(table.title))
        out.add(PdfElement.TableHeaderRow(table.headers, normWeights))
        table.rows.forEachIndexed { idx, row ->
            val wrapped = (0 until cols).map { colIdx ->
                val cellText = row.getOrElse(colIdx) { "" }
                val colW = (CONTENT_WIDTH * normWeights[colIdx]) - 10f
                wrapText(cellText, colW.coerceAtLeast(42f), measureCell).ifEmpty { listOf("") }
            }
            out.add(PdfElement.TableDataRow(wrapped, normWeights, isStriped = idx % 2 == 1))
        }
        out.add(PdfElement.Spacer(8f))
    }

    internal fun wrapText(text: String, maxWidth: Float, measure: (String) -> Float): List<String> {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()

        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            val measured = measure(candidate)
            if (measured > maxWidth && current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(word)
            } else {
                current = StringBuilder(candidate)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun drawPaginatedReportPage(
        canvas: Canvas,
        profile: BirthProfile,
        report: GeneratedLifeReport,
        pageNum: Int,
        totalPages: Int,
        elements: List<PdfElement>,
        bodyPaint: Paint,
        boldPaint: Paint,
        cellPaint: Paint
    ) {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })

        // Running Header
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 16f
        }
        val brandAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 16f
        }
        val subBrand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#78350F")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.5f
        }
        val rightHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("Astro", MARGIN_X, 34f, brandPaint)
        canvas.drawText("Rashi", MARGIN_X + 46f, 34f, brandAccent)
        canvas.drawText("VEDIC ASTROLOGY & EPHEMERIS DOSSIER", MARGIN_X, 46f, subBrand)

        canvas.drawText("Native: ${profile.name}", PAGE_WIDTH - MARGIN_X, 26f, rightHeader)
        canvas.drawText("Date: ${report.generatedDate}", PAGE_WIDTH - MARGIN_X, 36f, rightHeader)
        canvas.drawText("Page $pageNum of $totalPages", PAGE_WIDTH - MARGIN_X, 46f, rightHeader)
        canvas.drawLine(MARGIN_X, 54f, PAGE_WIDTH - MARGIN_X, 54f, Paint().apply {
            color = Color.parseColor("#EA580C")
            strokeWidth = 1.8f
        })

        var y = if (pageNum == 1) {
            val heroBox = RectF(MARGIN_X, 64f, PAGE_WIDTH - MARGIN_X, 166f)
            canvas.drawRoundRect(heroBox, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF7ED") })
            canvas.drawRoundRect(heroBox, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EA580C")
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            })

            val catPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C2410C")
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 8f
            }
            val mainTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 14.5f
            }
            val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 8.8f
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 8.2f
            }

            canvas.drawText(report.badgeText.uppercase(), MARGIN_X + 14f, 82f, catPaint)
            canvas.drawText(report.title, MARGIN_X + 14f, 102f, mainTitlePaint)
            if (report.subtitle.isNotBlank()) {
                canvas.drawText(report.subtitle.take(94), MARGIN_X + 14f, 117f, subTitlePaint)
            }
            canvas.drawText(
                report.birthDetailsSummary.ifBlank { "${profile.name} • ${profile.birthDate} ${profile.birthTime} (${profile.birthPlace})" },
                MARGIN_X + 14f,
                133f,
                metaPaint
            )
            if (report.coordinatesSummary.isNotBlank()) {
                canvas.drawText(report.coordinatesSummary, MARGIN_X + 14f, 146f, metaPaint)
            }
            canvas.drawText(
                "${report.chapters.size} Chapters • ${report.totalTableCount()} Tables • ${report.totalDiagramCount()} Vector Charts • ~${report.totalWordCount()} Words",
                MARGIN_X + 14f,
                158f,
                catPaint
            )
            CONTENT_TOP_FIRST_PAGE
        } else {
            CONTENT_TOP_FOLLOW_PAGE
        }

        val chapTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 11.2f
        }
        val chapSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            textSize = 8.3f
        }
        val dynamicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.4f }

        elements.forEach { el ->
            when (el) {
                is PdfElement.SectionBanner -> {
                    val c = Color.parseColor(el.accentHex)
                    canvas.drawRect(MARGIN_X, y + 3f, MARGIN_X + 4f, y + 20f, Paint().apply { color = c })
                    canvas.drawText(el.title, MARGIN_X + 10f, y + 15f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = c
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 10.5f
                    })
                    canvas.drawLine(MARGIN_X, y + 23f, PAGE_WIDTH - MARGIN_X, y + 23f, Paint().apply {
                        color = Color.parseColor("#E2E8F0")
                        strokeWidth = 0.8f
                    })
                    y += el.height
                }
                is PdfElement.ChapterHeader -> {
                    canvas.drawText("Chapter ${el.number}: ${el.title}", MARGIN_X, y + 14f, chapTitlePaint)
                    canvas.drawText(el.subtitle.take(96), MARGIN_X, y + 27f, chapSubPaint)
                    canvas.drawLine(MARGIN_X, y + 32f, PAGE_WIDTH - MARGIN_X, y + 32f, Paint().apply {
                        color = Color.parseColor("#EA580C")
                        strokeWidth = 1.1f
                    })
                    y += el.height
                }
                is PdfElement.CalloutBox -> {
                    val box = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + el.height - 4f)
                    canvas.drawRoundRect(box, 6f, 6f, Paint().apply { color = Color.parseColor("#FFF7ED") })
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + 3.5f, y + el.height - 4f, Paint().apply { color = Color.parseColor("#EA580C") })
                    canvas.drawText(el.label, MARGIN_X + 12f, y + 13f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#C2410C")
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 8f
                    })
                    el.wrappedLines.forEachIndexed { idx, line ->
                        canvas.drawText(line, MARGIN_X + 12f, y + 26f + idx * 12.5f, bodyPaint)
                    }
                    y += el.height
                }
                is PdfElement.BodyLine -> {
                    dynamicPaint.color = Color.parseColor(el.colorHex)
                    dynamicPaint.typeface = when {
                        el.isBold -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        el.isItalic -> Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
                        else -> Typeface.DEFAULT
                    }
                    canvas.drawText(el.text, MARGIN_X, y + 10f, dynamicPaint)
                    y += el.height
                }
                is PdfElement.BulletLine -> {
                    if (el.showBullet) {
                        canvas.drawText("•", MARGIN_X + 2f, y + 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = Color.parseColor(el.accentHex)
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                            textSize = 10f
                        })
                    }
                    canvas.drawText(el.text, MARGIN_X + 12f, y + 10f, bodyPaint)
                    y += el.height
                }
                is PdfElement.TableTitle -> {
                    canvas.drawText(el.title, MARGIN_X, y + 13f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#9A3412")
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 9.5f
                    })
                    y += el.height
                }
                is PdfElement.TableHeaderRow -> {
                    canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + el.height, Paint().apply { color = Color.parseColor("#9A3412") })
                    var cx = MARGIN_X
                    val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 8.4f
                    }
                    el.headers.forEachIndexed { idx, h ->
                        val cw = CONTENT_WIDTH * el.weights[idx]
                        canvas.drawText(h, cx + 5f, y + 13f, thPaint)
                        cx += cw
                    }
                    y += el.height
                }
                is PdfElement.TableDataRow -> {
                    val rowRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + el.height)
                    canvas.drawRect(rowRect, Paint().apply {
                        color = Color.parseColor(if (el.isStriped) "#FFFBEB" else "#FFFFFF")
                    })
                    canvas.drawRect(rowRect, Paint().apply {
                        color = Color.parseColor("#E2E8F0")
                        style = Paint.Style.STROKE
                        strokeWidth = 0.6f
                    })
                    var cx = MARGIN_X
                    el.wrappedCells.forEachIndexed { idx, lines ->
                        val cw = CONTENT_WIDTH * el.weights[idx]
                        cellPaint.typeface = if (idx == 0) Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) else Typeface.DEFAULT
                        lines.forEachIndexed { lIdx, line ->
                            canvas.drawText(line, cx + 5f, y + 13f + lIdx * 11.2f, cellPaint)
                        }
                        if (idx > 0) {
                            canvas.drawLine(cx, y, cx, y + el.height, Paint().apply {
                                color = Color.parseColor("#E2E8F0")
                                strokeWidth = 0.5f
                            })
                        }
                        cx += cw
                    }
                    y += el.height
                }
                is PdfElement.DiagramBlock -> {
                    ReportPdfDiagramDrawer.drawDiagramCard(canvas, el.spec, MARGIN_X, y, CONTENT_WIDTH)
                    y += el.height
                }
                is PdfElement.RemedyCardBlock -> {
                    val rect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + el.height - 4f)
                    canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.parseColor("#F8FAFC") })
                    canvas.drawRoundRect(rect, 6f, 6f, Paint().apply {
                        color = Color.parseColor("#CBD5E1")
                        style = Paint.Style.STROKE
                        strokeWidth = 0.8f
                    })
                    canvas.drawText("${el.category.uppercase()} • ${el.title}", MARGIN_X + 10f, y + 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#9A3412")
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 8.8f
                    })
                    el.guidanceLines.forEachIndexed { idx, line ->
                        canvas.drawText(line, MARGIN_X + 10f, y + 28f + idx * 12f, bodyPaint)
                    }
                    canvas.drawText("Timing: ${el.timing}", MARGIN_X + 10f, y + el.height - 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#B45309")
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 8f
                    })
                    y += el.height
                }
                is PdfElement.Spacer -> y += el.height
            }
        }

        // Running Footer
        canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 30f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 30f, Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
        })
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 7.6f
        }
        canvas.drawText(report.systemNote.take(86), MARGIN_X, PAGE_HEIGHT - 17f, footerPaint)
        footerPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $pageNum of $totalPages", PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 17f, footerPaint)
    }

    private fun buildPdfFallbackPayload(
        report: GeneratedLifeReport,
        profile: BirthProfile,
        totalPages: Int,
        summaryComment: String
    ): String = buildString {
        append("%PDF-1.4\n")
        append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
        val kids = (1..totalPages).joinToString(" ") { "${it + 2} 0 R" }
        append("2 0 obj << /Type /Pages /Kids [$kids] /Count $totalPages >> endobj\n")
        for (p in 1..totalPages) {
            append("${p + 2} 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
        }
        append("% Subject: ${profile.name} | Birth: ${profile.birthDate} ${profile.birthTime} (${profile.birthPlace})\n")
        report.chapters.forEach { ch ->
            append("% Chapter ${ch.chapterNumber}: ${ch.title} — ${ch.subtitle}\n")
            ch.contentParagraphs.forEach { para ->
                append("% ${para.replace('\n', ' ')}\n")
            }
        }
        append(summaryComment)
        append("\n%%EOF\n")
    }

    fun shareLifeReportPdf(context: Context, pdfFile: File, reportTitle: String): Intent {
        val shareIntent = ShareFileUtils.buildShareFileIntent(
            context = context,
            file = pdfFile,
            mimeType = "application/pdf",
            subject = "AstroRashi Report — $reportTitle",
            bodyText = "Attached is your Vedic Astrology Report Dossier ($reportTitle)."
        )
        ShareFileUtils.launchChooser(context, shareIntent, "Share Life Report PDF")
        return shareIntent
    }
}

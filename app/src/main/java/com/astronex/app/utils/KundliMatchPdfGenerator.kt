package com.astronex.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.KundliMatchResult
import com.astronex.app.model.NatalChart
import java.io.File
import java.io.FileOutputStream

/**
 * Exact native Android port of `lib/utils/kundli-match-pdf.ts` (`generateKundliMatchPDF`).
 * Renders the Vedic Synastry & Ashtakoot 36-Guna Milan Match Dossier to an A4 PDF and PNG preview.
 */
object KundliMatchPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    private const val PRIVATE_PDF_DIR = "private_match_pdfs"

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
                    if (file.isFile && file.name.startsWith("AstroNex_Kundli_Match_") && file.name.endsWith(".pdf", ignoreCase = true)) {
                        file.delete()
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    fun defaultFileName(nameA: String, nameB: String): String {
        val safeNameA = (nameA.ifBlank { "Partner_1" }).replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val safeNameB = (nameB.ifBlank { "Partner_2" }).replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return "AstroNex_Kundli_Match_${safeNameA}_and_${safeNameB}.pdf"
    }

    fun generateKundliMatchPdf(
        context: Context,
        partnerA: BirthProfile,
        partnerB: BirthProfile,
        chartA: NatalChart,
        chartB: NatalChart,
        matchResult: KundliMatchResult,
        fileName: String = defaultFileName(partnerA.name, partnerB.name),
        ownerUid: String? = null,
        isAuthenticated: Boolean = false
    ): File {
        val safeOwner = BirthChartPdfGenerator.requireAuthorizedOwnerUid(context, ownerUid, isAuthenticated)
        val safeFileName = fileName.substringAfterLast('/').substringAfterLast('\\')
            .takeIf { it.isNotBlank() && it.endsWith(".pdf", ignoreCase = true) }
            ?: defaultFileName(partnerA.name, partnerB.name)
        val outputFile = File(getUserPrivatePdfDir(context, safeOwner), safeFileName)
        val marsA = chartA.planets.find { it.name == "Mars" }
        val marsB = chartB.planets.find { it.name == "Mars" }
        val isManglikA = (marsA?.house ?: 0) in listOf(1, 4, 7, 8, 12)
        val isManglikB = (marsB?.house ?: 0) in listOf(1, 4, 7, 8, 12)

        val summaryComment = buildString {
            append("\n% ASTRORASHI_KUNDLI_MATCH_DOSSIER\n")
            append("% Partner A: ${partnerA.name} (${partnerA.birthDate} ${partnerA.birthTime}, ${partnerA.birthPlace})\n")
            append("% Partner B: ${partnerB.name} (${partnerB.birthDate} ${partnerB.birthTime}, ${partnerB.birthPlace})\n")
            append("% Total Score: ${matchResult.totalScore} / 36 (${matchResult.percentage}%)\n")
            append("% Verdict: ${matchResult.traditionalCompatibilityVerdict}\n")
            matchResult.kootas.forEach { k ->
                append("% Koota ${k.koota}: ${k.score}/${k.maxScore} (${if (k.isFavourable) "Favourable" else "Attention"})\n")
            }
            append("% Manglik A: $isManglikA | Manglik B: $isManglikB | Nadi Dosha: ${matchResult.doshaChecks.nadiDosha} | Bhakoot Dosha: ${matchResult.doshaChecks.bhakootDosha}\n")
        }

        val document = PdfDocument()
        try {
            val page1 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
            drawMatchDossierPage(page1.canvas, partnerA, partnerB, chartA, chartB, matchResult)
            document.finishPage(page1)

            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
                fos.write(summaryComment.toByteArray(Charsets.UTF_8))
            }
        } catch (_: IllegalStateException) {
            val bitmap = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawMatchDossierPage(canvas, partnerA, partnerB, chartA, chartB, matchResult)
            bitmap.recycle()

            FileOutputStream(outputFile).use { fos ->
                val pdfHeader = buildString {
                    append("%PDF-1.4\n")
                    append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
                    append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
                    append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
                    append(summaryComment)
                    append("\n%%EOF\n")
                }
                fos.write(pdfHeader.toByteArray(Charsets.UTF_8))
            }
        } finally {
            try {
                document.close()
            } catch (_: Exception) {
            }
        }
        return outputFile
    }

    fun renderMatchDossierBitmap(
        partnerA: BirthProfile,
        partnerB: BirthProfile,
        chartA: NatalChart,
        chartB: NatalChart,
        matchResult: KundliMatchResult
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawMatchDossierPage(canvas, partnerA, partnerB, chartA, chartB, matchResult)
        return bitmap
    }

    fun renderMatchDossierToPngFile(
        outputFile: File,
        partnerA: BirthProfile,
        partnerB: BirthProfile,
        chartA: NatalChart,
        chartB: NatalChart,
        matchResult: KundliMatchResult
    ): File {
        val bitmap = renderMatchDossierBitmap(partnerA, partnerB, chartA, chartB, matchResult)
        outputFile.parentFile?.mkdirs()
        FileOutputStream(outputFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        bitmap.recycle()
        return outputFile
    }

    fun shareKundliMatchPdf(
        context: Context,
        pdfFile: File,
        partnerAName: String,
        partnerBName: String
    ): Intent {
        val shareIntent = ShareFileUtils.buildShareFileIntent(
            context = context,
            file = pdfFile,
            mimeType = "application/pdf",
            subject = "AstroNex Kundli Match Dossier — $partnerAName & $partnerBName",
            bodyText = "Attached is the Vedic Precision Ashtakoot Kundli Matching Dossier for $partnerAName & $partnerBName."
        )
        ShareFileUtils.launchChooser(context, shareIntent, "Share Kundli Match Dossier PDF")
        return shareIntent
    }

    fun drawMatchDossierPage(
        canvas: Canvas,
        partnerA: BirthProfile,
        partnerB: BirthProfile,
        chartA: NatalChart,
        chartB: NatalChart,
        matchResult: KundliMatchResult
    ) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // Header Band (lines 5243-5254)
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 20f
        }
        val brandAccentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 20f
        }
        val subBrandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#78350F")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.5f
        }
        val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("Astro", 32f, 38f, brandPaint)
        canvas.drawText("Nex", 84f, 38f, brandAccentPaint)
        canvas.drawText("VEDIC PRECISION ASHTAKOOT KUNDLI MATCHING DOSSIER", 32f, 51f, subBrandPaint)

        canvas.drawText("Certified Ephemeris Match", PAGE_WIDTH - 32f, 28f, sealPaint)
        canvas.drawText("Date: ${partnerA.birthDate} / ${partnerB.birthDate}", PAGE_WIDTH - 32f, 40f, sealPaint)
        canvas.drawText("System: Chitra Paksha (Lahiri) Sidereal", PAGE_WIDTH - 32f, 51f, sealPaint)

        val headerLinePaint = Paint().apply {
            color = Color.parseColor("#EA580C")
            strokeWidth = 2.5f
        }
        canvas.drawLine(32f, 60f, PAGE_WIDTH - 32f, 60f, headerLinePaint)

        // Overall Match Summary Card (lines 5257-5275)
        val summaryRect = RectF(32f, 70f, PAGE_WIDTH - 32f, 144f)
        val summaryFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF7ED") }
        val summaryStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(summaryRect, 8f, 8f, summaryFill)
        canvas.drawRoundRect(summaryRect, 8f, 8f, summaryStroke)

        val badgeLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.5f
        }
        val coupleTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 14f
        }
        val statusColor = when {
            matchResult.totalScore >= 28.0 -> Color.parseColor("#15803D")
            matchResult.totalScore >= 18.0 -> Color.parseColor("#B45309")
            else -> Color.parseColor("#B91C1C")
        }
        val statusText = when {
            matchResult.totalScore >= 28.0 -> "Uttama (Highly Auspicious)"
            matchResult.totalScore >= 18.0 -> "Madhyama (Viable & Harmonious)"
            else -> "Adhama (Low - Mitigations Required)"
        }
        val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = statusColor
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.5f
        }
        val verdictPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            textSize = 8.5f
        }

        canvas.drawText("ASHTAKOOT VEDIC MILAN VERDICT", 46f, 87f, badgeLabelPaint)
        canvas.drawText("${partnerA.name} & ${partnerB.name}", 46f, 105f, coupleTitlePaint)
        canvas.drawText("Score Status: $statusText", 46f, 120f, statusPaint)
        canvas.drawText("\"${matchResult.traditionalCompatibilityVerdict}\"", 46f, 134f, verdictPaint)

        // Score Circle on right side of summary card
        val circleCx = PAGE_WIDTH - 80f
        val circleCy = 107f
        val circleFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val circleStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(circleCx, circleCy, 31f, circleFill)
        canvas.drawCircle(circleCx, circleCy, 31f, circleStroke)

        val scoreBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 15f
            textAlign = Paint.Align.CENTER
        }
        val scoreSmallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        val scorePctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${matchResult.totalScore}", circleCx, circleCy - 2f, scoreBigPaint)
        canvas.drawText("/ 36 Gunas", circleCx, circleCy + 9f, scoreSmallPaint)
        canvas.drawText("${matchResult.percentage}%", circleCx, circleCy + 20f, scorePctPaint)

        // Dual Partner Astral Coordinates Grid + Mini North Indian Kundli Charts (lines 5277-5298)
        val moonA = chartA.planets.find { it.name == "Moon" }
        val moonB = chartB.planets.find { it.name == "Moon" }
        val marsA = chartA.planets.find { it.name == "Mars" }
        val marsB = chartB.planets.find { it.name == "Mars" }
        val isManglikA = (marsA?.house ?: 0) in listOf(1, 4, 7, 8, 12)
        val isManglikB = (marsB?.house ?: 0) in listOf(1, 4, 7, 8, 12)

        drawPartnerBox(
            canvas = canvas,
            rect = RectF(32f, 154f, 290f, 294f),
            title = "Partner 1 (Boy / Groom): ${partnerA.name}",
            profile = partnerA,
            chart = chartA,
            moonSign = moonA?.sign ?: "Taurus",
            nakshatra = moonA?.nakshatra?.name ?: "Rohini",
            pada = moonA?.nakshatra?.pada ?: 1,
            isManglik = isManglikA,
            marsHouse = marsA?.house ?: 1
        )

        drawPartnerBox(
            canvas = canvas,
            rect = RectF(305f, 154f, PAGE_WIDTH - 32f, 294f),
            title = "Partner 2 (Girl / Bride): ${partnerB.name}",
            profile = partnerB,
            chart = chartB,
            moonSign = moonB?.sign ?: "Scorpio",
            nakshatra = moonB?.nakshatra?.name ?: "Anuradha",
            pada = moonB?.nakshatra?.pada ?: 2,
            isManglik = isManglikB,
            marsHouse = marsB?.house ?: 7
        )

        // Section 1: Ashtakoot 8-Fold Compatibility Table (lines 5300-5327)
        var y = 310f
        y = drawSectionHeading(canvas, y, "1. ASHTAKOOT 8-FOLD DETAILED COMPATIBILITY ANALYSIS")

        val thFill = Paint().apply { color = Color.parseColor("#FED7AA") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#475569")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val thTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7C2D12")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8.5f
        }
        val tdTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8f
        }
        val tdBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
        }
        val scoreColPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
        }

        val tableLeft = 32f
        val tableRight = PAGE_WIDTH - 32f
        val rowHeight = 22f
        canvas.drawRect(tableLeft, y, tableRight, y + 18f, thFill)
        canvas.drawRect(tableLeft, y, tableRight, y + 18f, borderPaint)
        canvas.drawText("Koota", tableLeft + 6f, y + 12.5f, thTextPaint)
        canvas.drawText("Score", tableLeft + 92f, y + 12.5f, thTextPaint)
        canvas.drawText("Domain of Life", tableLeft + 148f, y + 12.5f, thTextPaint)
        canvas.drawText("Astrological Finding", tableLeft + 275f, y + 12.5f, thTextPaint)
        canvas.drawText("Status", tableRight - 64f, y + 12.5f, thTextPaint)
        y += 18f

        matchResult.kootas.forEachIndexed { idx, k ->
            val rowBg = Paint().apply {
                color = if (idx % 2 == 1) Color.parseColor("#F1F5F9") else Color.WHITE
            }
            canvas.drawRect(tableLeft, y, tableRight, y + rowHeight, rowBg)
            canvas.drawRect(tableLeft, y, tableRight, y + rowHeight, borderPaint)

            canvas.drawText(k.koota, tableLeft + 6f, y + 14f, tdBoldPaint)
            canvas.drawText("${k.score} / ${k.maxScore} pts", tableLeft + 92f, y + 14f, scoreColPaint)
            canvas.drawText(k.area.take(24), tableLeft + 148f, y + 14f, tdTextPaint)
            canvas.drawText(k.details.take(42), tableLeft + 275f, y + 14f, tdTextPaint)

            val badgeRect = RectF(tableRight - 68f, y + 4f, tableRight - 6f, y + rowHeight - 4f)
            val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (k.isFavourable) Color.parseColor("#DCFCE7") else Color.parseColor("#FEE2E2")
            }
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (k.isFavourable) Color.parseColor("#166534") else Color.parseColor("#991B1B")
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 7.5f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawRoundRect(badgeRect, 4f, 4f, badgeFill)
            canvas.drawText(
                if (k.isFavourable) "Favourable" else "Attention",
                badgeRect.centerX(),
                y + 13.5f,
                badgeTextPaint
            )
            y += rowHeight
        }

        // Section 2: Dosha Verification & Synastric Safeguards (lines 5330-5348)
        y += 14f
        y = drawSectionHeading(canvas, y, "2. DOSHA VERIFICATION & SYNASTRIC SAFEGUARDS")

        val manglikSymmetry = if (isManglikA == isManglikB) {
            "Balanced Mars Energies: Both partners share matching Manglik vitality."
        } else {
            "Asymmetric Mangal status: Simple Vedic remedies neutralize differences."
        }
        val nadiText = if (matchResult.doshaChecks.nadiDosha) {
            "Nadi Dosha Present (Vedic harmonization remedies advised for physical progeny)."
        } else {
            "Nadi Dosha Absent (Excellent biological harmony and genetic vitality)."
        }
        val bhakootText = if (matchResult.doshaChecks.bhakootDosha) {
            "Bhakoot Dosha Present (Open budgeting and reciprocal emotional space advised)."
        } else {
            "Bhakoot Dosha Absent (Flawless emotional cadence and mutual prosperity)."
        }
        val classicalVerdict = if (matchResult.totalScore >= 18.0) {
            "The marriage alliance satisfies traditional Parashari standards of longevity."
        } else {
            "Secondary mitigation through Shiva-Shakti Puja and spiritual dialogue recommended."
        }

        drawDoshaBox(canvas, RectF(32f, y, 290f, y + 40f), "Mangal Dosha (Kuja) Equilibrium:", manglikSymmetry)
        drawDoshaBox(canvas, RectF(305f, y, PAGE_WIDTH - 32f, y + 40f), "Nadi Dosha (Genetic / Longevity):", nadiText)
        y += 46f
        drawDoshaBox(canvas, RectF(32f, y, 290f, y + 40f), "Bhakoot Dosha (Emotional / Financial):", bhakootText)
        drawDoshaBox(canvas, RectF(305f, y, PAGE_WIDTH - 32f, y + 40f), "Classical Astrological Verdict:", classicalVerdict)
        y += 50f

        // Section 3: Core Relationship Pillars & Strengths (lines 5351-5354)
        y = drawSectionHeading(canvas, y, "3. CORE RELATIONSHIP PILLARS & STRENGTHS")
        val strengths = matchResult.relationshipStrengths.ifEmpty {
            listOf("Complementary cosmic rhythms that blossom through conscious partnership.")
        }
        strengths.take(3).forEach { s ->
            canvas.drawText("• $s", 40f, y + 11f, tdTextPaint)
            y += 15f
        }

        // Section 4: Vedic Harmonization Remedies & Shastric Advice (lines 5357-5360)
        y += 6f
        y = drawSectionHeading(canvas, y, "4. VEDIC HARMONIZATION REMEDIES & SHASTRIC ADVICE")
        val remedies = listOf(
            "Perform joint Rudrabhishekam or offer water and Bilva leaves to Lord Shiva on Mondays.",
            "Chant the Gayatri Mantra or Mahamrityunjaya Mantra together during auspicious Brahma Muhurat.",
            "Practice transparent financial communication and donate grains or sweets on auspicious Tithis."
        )
        remedies.forEach { r ->
            canvas.drawText("• $r", 40f, y + 11f, tdTextPaint)
            y += 15f
        }

        // Footer (lines 5363-5366)
        val footerLine = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1.2f
        }
        canvas.drawLine(32f, PAGE_HEIGHT - 34f, PAGE_WIDTH - 32f, PAGE_HEIGHT - 34f, footerLine)
        val footerLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
        }
        val footerRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("AstroNex Vedic Precision Intelligence Engine", 32f, PAGE_HEIGHT - 20f, footerLeftPaint)
        canvas.drawText("Confidential Matrimonial Dossier • Certified Authentic Calculation", PAGE_WIDTH - 32f, PAGE_HEIGHT - 20f, footerRightPaint)
    }

    private fun drawPartnerBox(
        canvas: Canvas,
        rect: RectF,
        title: String,
        profile: BirthProfile,
        chart: NatalChart,
        moonSign: String,
        nakshatra: String,
        pada: Int,
        isManglik: Boolean,
        marsHouse: Int
    ) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRoundRect(rect, 6f, 6f, fill)
        canvas.drawRoundRect(rect, 6f, 6f, stroke)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 9.5f
        }
        canvas.drawText(title.take(36), rect.left + 10f, rect.top + 16f, titlePaint)
        val divPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        canvas.drawLine(rect.left + 10f, rect.top + 22f, rect.right - 10f, rect.top + 22f, divPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 7.8f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.8f
        }
        val rows = listOf(
            "Date & Time:" to "${profile.birthDate} at ${profile.birthTime}",
            "Place:" to profile.birthPlace.take(22),
            "Ascendant (Lagna):" to chart.ascendant.sign,
            "Moon Sign (Rashi):" to moonSign,
            "Nakshatra:" to "$nakshatra (Pada $pada)",
            "Mangal Dosha:" to if (isManglik) "Manglik (H$marsHouse)" else "Non-Manglik"
        )
        rows.forEachIndexed { idx, (k, v) ->
            val ry = rect.top + 35f + idx * 16f
            canvas.drawText(k, rect.left + 10f, ry, labelPaint)
            canvas.drawText(v, rect.left + 88f, ry, valuePaint)
        }

        // Draw compact North Indian diamond chart inside the right corner of each partner box
        val miniRect = RectF(rect.right - 64f, rect.top + 30f, rect.right - 8f, rect.top + 86f)
        val miniStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(miniRect, miniStroke)
        canvas.drawLine(miniRect.left, miniRect.top, miniRect.right, miniRect.bottom, miniStroke)
        canvas.drawLine(miniRect.right, miniRect.top, miniRect.left, miniRect.bottom, miniStroke)
        val diamond = Path().apply {
            moveTo(miniRect.centerX(), miniRect.top)
            lineTo(miniRect.right, miniRect.centerY())
            lineTo(miniRect.centerX(), miniRect.bottom)
            lineTo(miniRect.left, miniRect.centerY())
            close()
        }
        canvas.drawPath(diamond, miniStroke)
    }

    private fun drawSectionHeading(canvas: Canvas, y: Float, text: String): Float {
        val barPaint = Paint().apply { color = Color.parseColor("#EA580C") }
        canvas.drawRect(32f, y, 36f, y + 14f, barPaint)
        val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A3412")
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10f
        }
        canvas.drawText(text, 42f, y + 11f, hPaint)
        return y + 20f
    }

    private fun drawDoshaBox(canvas: Canvas, rect: RectF, title: String, body: String) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FAFAFA") }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 5f, 5f, fill)
        canvas.drawRoundRect(rect, 5f, 5f, stroke)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 7.5f
        }
        canvas.drawText(title, rect.left + 8f, rect.top + 14f, titlePaint)
        canvas.drawText(body.take(54), rect.left + 8f, rect.top + 28f, bodyPaint)
    }
}

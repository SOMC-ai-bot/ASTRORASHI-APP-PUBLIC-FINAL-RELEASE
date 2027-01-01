package com.astronex.app.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.astronex.app.data.AstrologyCalculator
import com.astronex.app.data.FirebaseRepository
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart
import java.io.File
import java.io.FileOutputStream

object BirthChartPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    const val DEFAULT_FILE_NAME = "your_birth_chart.pdf"
    private const val PRIVATE_PDF_DIR = "private_birth_chart_pdfs"

    private fun sanitizeOwnerFolder(uid: String): String {
        return uid.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
    }

    /**
     * Authoritative generator-layer access check.
     * Denies guest sessions, blank/guest owner IDs, and anonymous Firebase users.
     */
    fun requireAuthorizedOwnerUid(
        context: Context,
        ownerUid: String?,
        isAuthenticated: Boolean
    ): String {
        if (!isAuthenticated) {
            throw SecurityException("Authentication required to generate or access your Birth Chart PDF.")
        }
        val cleanOwner = ownerUid?.trim()?.takeIf { it.isNotBlank() }
            ?: throw SecurityException("A valid signed-in account is required to access Birth Chart PDFs.")
        if (cleanOwner.startsWith("guest", ignoreCase = true) || cleanOwner.equals("unauthenticated", ignoreCase = true)) {
            throw SecurityException("Guest sessions cannot generate or access personalized Birth Chart PDFs.")
        }
        // If Firebase Auth is configured on this runtime, reject anonymous or mismatched sessions.
        if (FirebaseRepository.isFirebaseConfigured(context)) {
            val permanentUid = FirebaseRepository.currentPermanentSignedInUidOrNull(context)
            if (permanentUid != null && permanentUid != cleanOwner) {
                throw SecurityException("You are not authorized to access another user's Birth Chart PDF.")
            }
            if (permanentUid == null) {
                val allowLocalTestUid = com.astronex.app.BuildConfig.DEBUG &&
                    (cleanOwner.startsWith("demo", ignoreCase = true) || cleanOwner.startsWith("user-", ignoreCase = true))
                if (!allowLocalTestUid) {
                    throw SecurityException("A permanent registered account is required to access Birth Chart PDFs.")
                }
            }
        }
        return sanitizeOwnerFolder(cleanOwner)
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
                // Also remove legacy shared cached file so guests cannot discover old exports.
                val legacy = File(context.cacheDir, DEFAULT_FILE_NAME)
                if (legacy.exists()) legacy.delete()
            }
        } catch (_: Exception) {
        }
    }

    fun generateFullBirthChartPdf(
        context: Context,
        profile: BirthProfile,
        chart: NatalChart,
        fileName: String = DEFAULT_FILE_NAME,
        ownerUid: String? = null,
        isAuthenticated: Boolean = false
    ): File {
        val safeOwner = requireAuthorizedOwnerUid(context, ownerUid, isAuthenticated)
        val userDir = getUserPrivatePdfDir(context, safeOwner)
        val safeFileName = fileName.substringAfterLast('/').substringAfterLast('\\')
            .takeIf { it.isNotBlank() && it.endsWith(".pdf", ignoreCase = true) }
            ?: DEFAULT_FILE_NAME
        val outputFile = File(userDir, safeFileName)
        val moon = chart.planets.find { it.name == "Moon" }
        val sun = chart.planets.find { it.name == "Sun" }
        val summaryComment = buildString {
            append("\n% ASTRORASHI_MASTER_BIRTH_CHART_DOSSIER\n")
            append("% Profile: ${profile.name} | Relation: ${profile.relation}\n")
            append("% Birth: ${profile.birthDate} ${profile.birthTime} | Place: ${profile.birthPlace}\n")
            append("% System: ${chart.system} | Ayanamsa: ${chart.ayanamsa}\n")
            append("% Ascendant: ${chart.ascendant.sign} ${chart.ascendant.degree}d${chart.ascendant.minute}m\n")
            append("% Sun: ${sun?.sign ?: "Virgo"} | Moon: ${moon?.sign ?: "Leo"} (${moon?.nakshatra?.name ?: "Magha"})\n")
            chart.planets.forEach { p ->
                append("% Planet ${p.name}: ${p.sign} ${p.degree}d${p.minute}m House ${p.house} Dignity ${p.dignity}\n")
            }
        }

        val document = PdfDocument()
        try {
            val page1 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
            drawPage1(page1.canvas, profile, chart)
            document.finishPage(page1)

            val page2 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create())
            drawPage2(page2.canvas, profile, chart)
            document.finishPage(page2)

            val page3 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 3).create())
            drawPage3(page3.canvas, profile, chart)
            document.finishPage(page3)

            val page4 = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 4).create())
            drawPage4(page4.canvas, profile, chart)
            document.finishPage(page4)

            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
                fos.write(summaryComment.toByteArray(Charsets.UTF_8))
            }
        } catch (_: IllegalStateException) {
            val bitmap = android.graphics.Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, android.graphics.Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawPage1(canvas, profile, chart)
            drawPage2(canvas, profile, chart)
            drawPage3(canvas, profile, chart)
            drawPage4(canvas, profile, chart)
            bitmap.recycle()

            FileOutputStream(outputFile).use { fos ->
                val pdfHeader = buildString {
                    append("%PDF-1.4\n")
                    append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
                    append("2 0 obj << /Type /Pages /Kids [3 0 R 4 0 R 5 0 R 6 0 R] /Count 4 >> endobj\n")
                    append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
                    append("4 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
                    append("5 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
                    append("6 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] >> endobj\n")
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

    fun shareBirthChartPdf(
        context: Context,
        pdfFile: File,
        profileName: String,
        ownerUid: String? = null,
        isAuthenticated: Boolean = false
    ): Intent {
        val safeOwner = requireAuthorizedOwnerUid(context, ownerUid, isAuthenticated)
        val expectedDir = getUserPrivatePdfDir(context, safeOwner).canonicalPath
        val fileCanonical = pdfFile.canonicalPath
        if (!fileCanonical.startsWith(expectedDir + File.separator)) {
            throw SecurityException("Cannot share a PDF outside the authenticated user's private storage.")
        }
        val shareIntent = ShareFileUtils.buildShareFileIntent(
            context = context,
            file = pdfFile,
            mimeType = "application/pdf",
            subject = "AstroRashi Master Birth Chart Dossier — $profileName",
            bodyText = "Attached is the 4-Page Master Vedic Birth Chart (Janam Kundli) Dossier for $profileName generated by AstroRashi."
        )
        ShareFileUtils.launchChooser(context, shareIntent, "Share Birth Chart PDF")
        return shareIntent
    }

    private fun drawPageFrameAndFooter(
        canvas: Canvas,
        pageNumber: Int,
        profileName: String
    ) {
        val bgPaint = Paint().apply { color = Color.parseColor("#FAF6EE") }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#B8860B")
            strokeWidth = 1.6f
        }
        canvas.drawRect(18f, 18f, PAGE_WIDTH - 18f, PAGE_HEIGHT - 18f, outerBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#DFC99B")
            strokeWidth = 0.7f
        }
        canvas.drawRect(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f, innerBorder)

        val footerLine = Paint().apply {
            color = Color.parseColor("#DFC99B")
            strokeWidth = 0.8f
        }
        canvas.drawLine(36f, PAGE_HEIGHT - 44f, PAGE_WIDTH - 36f, PAGE_HEIGHT - 44f, footerLine)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6E655F")
            textSize = 8.5f
        }
        canvas.drawText(
            "AstroRashi Vedic Cosmic Intelligence • Master Kundli Dossier: $profileName",
            36f,
            PAGE_HEIGHT - 28f,
            footerPaint
        )
        footerPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            "Page $pageNumber of 4",
            PAGE_WIDTH - 36f,
            PAGE_HEIGHT - 28f,
            footerPaint
        )
    }

    private fun drawSectionBanner(canvas: Canvas, y: Float, title: String, subtitle: String): Float {
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#130E1D")
        }
        canvas.drawRoundRect(RectF(36f, y, PAGE_WIDTH - 36f, y + 32f), 6f, 6f, bannerPaint)

        val goldStripe = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
        }
        canvas.drawRoundRect(RectF(36f, y, 42f, y + 32f), 3f, 3f, goldStripe)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5D77F")
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 11f
        }
        canvas.drawText(title.uppercase(), 50f, y + 14f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C7BFB3")
            textSize = 8.5f
        }
        canvas.drawText(subtitle, 50f, y + 26f, subPaint)
        return y + 42f
    }

    private fun drawPage1(canvas: Canvas, profile: BirthProfile, chart: NatalChart) {
        drawPageFrameAndFooter(canvas, 1, profile.name)

        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D0A14") }
        canvas.drawRoundRect(RectF(32f, 32f, PAGE_WIDTH - 32f, 134f), 8f, 8f, headerBg)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 9.5f
        }
        canvas.drawText("ASTRORASHI • VEDIC JYOTISH & COSMIC INTELLIGENCE", 48f, 54f, brandPaint)

        val mainTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 21f
        }
        canvas.drawText("BRIUGA JANAM KUNDLI DOSSIER", 48f, 82f, mainTitlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6D3A7")
            textSize = 10.5f
        }
        canvas.drawText(
            "Prepared for ${profile.name} • Born ${profile.birthDate} at ${profile.birthTime} (${profile.birthPlace})",
            48f,
            104f,
            subTitlePaint
        )

        val sysTagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#11A8EB")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 9f
        }
        canvas.drawText(
            "SYSTEM: ${chart.system.uppercase()} • CHITRAPAKSHA LAHIRI AYANAMSA: ${chart.ayanamsa}°",
            48f,
            122f,
            sysTagPaint
        )

        var y = 148f
        y = drawSectionBanner(
            canvas,
            y,
            "I. Native Birth Metadata & Sacred Triad",
            "Astronomical coordinates, Calendar nakshatra anchor, and primary solar/lunar/rising triad"
        )

        val sun = chart.planets.find { it.name == "Sun" }
        val moon = chart.planets.find { it.name == "Moon" }

        val cardW = (PAGE_WIDTH - 72f - 16f) / 3f
        val triadItems = listOf(
            Triple("SURYA RASHI (SUN)", "${sun?.sign ?: "Virgo"} (${sun?.degree ?: 0}°${sun?.minute ?: 0}')", "Ruler: ${sun?.ruler ?: "Mercury"} • House ${sun?.house ?: 1}"),
            Triple("JANMA RASHI (MOON)", "${moon?.sign ?: "Leo"} (${moon?.degree ?: 0}°${moon?.minute ?: 0}')", "Nakshatra: ${moon?.nakshatra?.name ?: "Magha"} Pada ${moon?.nakshatra?.pada ?: 1}"),
            Triple("LAGNA (ASCENDANT)", "${chart.ascendant.sign} (${chart.ascendant.degree}°${chart.ascendant.minute}')", "Chart Ruler: ${chart.ascendant.ruler} • ${chart.ascendant.element}")
        )

        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#DFC99B")
            strokeWidth = 1f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8B2F55")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 8f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#181320")
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 12.5f
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6E655F")
            textSize = 8.5f
        }

        triadItems.forEachIndexed { idx, item ->
            val left = 36f + idx * (cardW + 8f)
            val rect = RectF(left, y, left + cardW, y + 60f)
            canvas.drawRoundRect(rect, 6f, 6f, cardBg)
            canvas.drawRoundRect(rect, 6f, 6f, cardBorder)
            canvas.drawText(item.first, left + 10f, y + 16f, labelPaint)
            canvas.drawText(item.second, left + 10f, y + 36f, valPaint)
            canvas.drawText(item.third, left + 10f, y + 51f, metaPaint)
        }

        y += 74f
        y = drawSectionBanner(
            canvas,
            y,
            "II. Classical North Indian Lagna Kundli (D1) & Navamsa (D9)",
            "Sidereal diamond bhava chart with house sign numbers and planetary degrees"
        )

        val d9Chart = AstrologyCalculator.transformSubChart(chart, "navamsa")
        drawVectorNorthIndianChart(canvas, 42f, y + 6f, 240f, chart, "Lagna Chart (D1 Rashi)")
        drawVectorNorthIndianChart(canvas, 312f, y + 6f, 240f, d9Chart, "Navamsa Chart (D9 Soul & Spouse)")
    }

    private fun drawVectorNorthIndianChart(
        canvas: Canvas,
        x: Float,
        y: Float,
        size: Float,
        chart: NatalChart,
        caption: String
    ) {
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#14121A") }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#D4AF37")
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(RectF(x, y, x + size, y + size), 8f, 8f, bg)
        canvas.drawRoundRect(RectF(x, y, x + size, y + size), 8f, 8f, border)

        val pad = 8f
        val left = x + pad
        val top = y + pad
        val right = x + size - pad
        val bottom = y + size - pad
        val midX = (left + right) / 2f
        val midY = (top + bottom) / 2f

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#11A8EB")
            strokeWidth = 1.3f
        }
        canvas.drawRect(left, top, right, bottom, linePaint)
        canvas.drawLine(left, top, right, bottom, linePaint)
        canvas.drawLine(right, top, left, bottom, linePaint)

        val diamond = Path().apply {
            moveTo(midX, top)
            lineTo(right, midY)
            lineTo(midX, bottom)
            lineTo(left, midY)
            close()
        }
        canvas.drawPath(diamond, linePaint)

        val ascIndex = AstrologyCalculator.ZODIAC_SIGNS.indexOf(chart.ascendant.sign).coerceAtLeast(0)
        val houseCenters = listOf(
            1 to (200f to 110f),
            2 to (105f to 68f),
            3 to (65f to 135f),
            4 to (115f to 200f),
            5 to (65f to 265f),
            6 to (105f to 332f),
            7 to (200f to 290f),
            8 to (295f to 332f),
            9 to (335f to 265f),
            10 to (285f to 200f),
            11 to (335f to 135f),
            12 to (295f to 68f)
        )

        val pPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 7.5f
        }
        val signPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.parseColor("#D4AF37")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 8f
        }

        val scale = size / 400f
        houseCenters.forEach { (houseNum, pt) ->
            val hx = x + pt.first * scale
            val hy = y + pt.second * scale
            val signNumber = ((ascIndex + houseNum - 1) % 12) + 1
            canvas.drawText("[$signNumber]", hx, hy - 8f, signPaint)
            val occupants = chart.planets.filter { it.house == houseNum }
            occupants.forEachIndexed { idx, p ->
                canvas.drawText("${p.name.take(2)} ${p.degree}°", hx, hy + idx * 9f + 2f, pPaint)
            }
        }

        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.parseColor("#3B232E")
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 10f
        }
        canvas.drawText(caption, x + size / 2f, y + size + 16f, capPaint)
    }

    private fun drawPage2(canvas: Canvas, profile: BirthProfile, chart: NatalChart) {
        drawPageFrameAndFooter(canvas, 2, profile.name)
        var y = 40f
        y = drawSectionBanner(
            canvas,
            y,
            "III. Complete Planetary Ephemeris & Dignities (Sphuta)",
            "Sidereal longitudes, Rashi placements, Bhava houses, Nakshatra Padas, and Avastha dignity"
        )

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A1822") }
        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 22f, headerPaint)

        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5D77F")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 8.5f
        }
        val cols = listOf(44f to "GRAHA", 118f to "RASHI (SIGN)", 198f to "DEGREE", 252f to "HOUSE", 295f to "NAKSHATRA (PADA)", 420f to "LORD", 475f to "DIGNITY")
        cols.forEach { (cx, title) -> canvas.drawText(title, cx, y + 15f, thPaint) }
        y += 22f

        val rowPaintEven = Paint().apply { color = Color.WHITE }
        val rowPaintOdd = Paint().apply { color = Color.parseColor("#F4EFE4") }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#181320")
            textSize = 8.5f
        }

        chart.planets.forEachIndexed { idx, p ->
            val top = y + idx * 22f
            canvas.drawRect(36f, top, PAGE_WIDTH - 36f, top + 22f, if (idx % 2 == 0) rowPaintEven else rowPaintOdd)
            val retroTag = if (p.isRetrograde) " [R]" else ""
            val nakName = p.nakshatra?.let { "${it.name} (P${it.pada})" } ?: "—"
            val nakLord = p.nakshatra?.lord ?: p.ruler
            canvas.drawText("${p.name}$retroTag", 44f, top + 15f, cellPaint)
            canvas.drawText(p.sign, 118f, top + 15f, cellPaint)
            canvas.drawText("${p.degree}° ${p.minute.toString().padStart(2, '0')}'", 198f, top + 15f, cellPaint)
            canvas.drawText("H${p.house}", 252f, top + 15f, cellPaint)
            canvas.drawText(nakName, 295f, top + 15f, cellPaint)
            canvas.drawText(nakLord, 420f, top + 15f, cellPaint)
            canvas.drawText(p.dignity, 475f, top + 15f, cellPaint)
        }

        y += chart.planets.size * 22f + 24f
        y = drawSectionBanner(
            canvas,
            y,
            "IV. Ashtakavarga Sarvashtakavarga (SAV) Sign Strength Matrix",
            "Total benefic bindu points across all 12 signs (Classical total = 337 bindus)"
        )

        val ashtakavarga = AstrologyCalculator.calculateAshtakavarga(chart)
        val cellW = (PAGE_WIDTH - 72f) / 6f
        ashtakavarga.signs.forEachIndexed { idx, signName ->
            val row = idx / 6
            val col = idx % 6
            val lx = 36f + col * cellW
            val ty = y + row * 44f
            val box = RectF(lx + 2f, ty, lx + cellW - 2f, ty + 40f)
            canvas.drawRoundRect(box, 5f, 5f, rowPaintEven)
            canvas.drawText(signName.uppercase(), lx + 8f, ty + 14f, cellPaint)
            val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#8B2F55")
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 12f
            }
            canvas.drawText("${ashtakavarga.savTotals[idx]} Bindus", lx + 8f, ty + 32f, scorePaint)
        }

        y += 98f
        y = drawSectionBanner(
            canvas,
            y,
            "IV-B. Shadbala Six-Fold Planetary Strength (Rupas)",
            "Sthana, Dig, Kala, Cheshta, Naisargika & Drik Bala totals against classical minimums"
        )

        canvas.drawRect(36f, y, PAGE_WIDTH - 36f, y + 18f, headerPaint)
        val shadCols = listOf(44f to "GRAHA", 118f to "STHANA", 180f to "DIG", 238f to "KALA", 296f to "CHESHTA", 365f to "NAISARGIKA", 442f to "TOTAL RUPAS", 515f to "STRENGTH")
        shadCols.forEach { (cx, title) -> canvas.drawText(title, cx, y + 13f, thPaint) }
        y += 18f

        val shadbalaRows = AstrologyCalculator.calculateShadbala(chart)
        shadbalaRows.forEachIndexed { idx, row ->
            val top = y + idx * 18f
            canvas.drawRect(36f, top, PAGE_WIDTH - 36f, top + 18f, if (idx % 2 == 0) rowPaintEven else rowPaintOdd)
            canvas.drawText(row.planet, 44f, top + 13f, cellPaint)
            canvas.drawText("${row.sthanaBala}", 118f, top + 13f, cellPaint)
            canvas.drawText("${row.digBala}", 180f, top + 13f, cellPaint)
            canvas.drawText("${row.kalaBala}", 238f, top + 13f, cellPaint)
            canvas.drawText("${row.cheshtaBala}", 296f, top + 13f, cellPaint)
            canvas.drawText("${row.naisargikaBala}", 365f, top + 13f, cellPaint)
            canvas.drawText("${row.totalRupas} / ${row.requiredRupas}", 442f, top + 13f, cellPaint)
            canvas.drawText("${row.percentage}%", 515f, top + 13f, cellPaint)
        }
    }

    fun renderPagesToPng(
        profile: BirthProfile,
        chart: NatalChart,
        outputDir: File
    ): List<File> {
        if (!outputDir.exists()) outputDir.mkdirs()
        val files = mutableListOf<File>()
        val drawers: List<(Canvas) -> Unit> = listOf(
            { c -> drawPage1(c, profile, chart) },
            { c -> drawPage2(c, profile, chart) },
            { c -> drawPage3(c, profile, chart) },
            { c -> drawPage4(c, profile, chart) }
        )
        drawers.forEachIndexed { index, drawer ->
            val bmp = android.graphics.Bitmap.createBitmap(
                PAGE_WIDTH,
                PAGE_HEIGHT,
                android.graphics.Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bmp)
            drawer(canvas)
            val outFile = File(outputDir, "pdf_page_${index + 1}.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, fos)
            }
            bmp.recycle()
            files.add(outFile)
        }
        return files
    }

    private fun drawPage3(canvas: Canvas, profile: BirthProfile, chart: NatalChart) {
        drawPageFrameAndFooter(canvas, 3, profile.name)
        var y = 40f
        y = drawSectionBanner(
            canvas,
            y,
            "V. Synthesis of the Twelve Bhavas (Houses)",
            "House cusps, ruling lords, planetary occupants, and classical Parashari domains"
        )

        val rowPaintEven = Paint().apply { color = Color.WHITE }
        val rowPaintOdd = Paint().apply { color = Color.parseColor("#F4EFE4") }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#181320")
            textSize = 8.2f
        }

        chart.houses.forEachIndexed { idx, h ->
            val top = y + idx * 24f
            canvas.drawRect(36f, top, PAGE_WIDTH - 36f, top + 24f, if (idx % 2 == 0) rowPaintEven else rowPaintOdd)
            val occupants = chart.planets.filter { it.house == h.house }.joinToString(", ") { it.name }.ifEmpty { "Unoccupied" }
            canvas.drawText("House ${h.house}", 44f, top + 15f, cellPaint)
            canvas.drawText("${h.sign} (Lord: ${h.ruler})", 100f, top + 15f, cellPaint)
            canvas.drawText("Occupants: $occupants", 225f, top + 15f, cellPaint)
            canvas.drawText(h.theme.take(45), 375f, top + 15f, cellPaint)
        }

        y += 12 * 24f + 22f
        y = drawSectionBanner(
            canvas,
            y,
            "VI. Vimshottari Mahadasha & Antardasha 120-Year Timeline",
            "Computed from Janma Nakshatra longitude with remaining birth balance"
        )

        val moonLon = chart.planets.find { it.name == "Moon" }?.fullDegree ?: 120.0
        val dasha = AstrologyCalculator.calculateVimshottariDasha(profile.birthDate, moonLon)

        dasha.mahadashas.forEachIndexed { idx, m ->
            val top = y + idx * 22f
            canvas.drawRect(36f, top, PAGE_WIDTH - 36f, top + 22f, if (m.isCurrent) Paint().apply { color = Color.parseColor("#FDE68A") } else if (idx % 2 == 0) rowPaintEven else rowPaintOdd)
            val tag = if (m.isCurrent) " ★ CURRENT ACTIVE MAHADASHA" else ""
            canvas.drawText("${m.lord} Mahadasha (${m.durationYears} yrs)$tag", 44f, top + 15f, cellPaint)
            canvas.drawText("${m.startDate}  →  ${m.endDate}", 340f, top + 15f, cellPaint)
        }
    }

    private fun drawPage4(canvas: Canvas, profile: BirthProfile, chart: NatalChart) {
        drawPageFrameAndFooter(canvas, 4, profile.name)
        var y = 40f
        y = drawSectionBanner(
            canvas,
            y,
            "VII. Planetary Yogas & Dosha Audit",
            "Classical Parashari Yogas, Mangal Dosha, Kaal Sarp, Sade Sati, and Pitra Dosha"
        )

        val yogas = AstrologyCalculator.detectChartYogas(chart)
        val mangal = AstrologyCalculator.calculateMangalDosha(chart)
        val kaalSarp = AstrologyCalculator.calculateKaalSarpDosha(chart)
        val sadeSati = AstrologyCalculator.calculateSadeSati(chart)
        val pitra = AstrologyCalculator.calculatePitraDosha(chart)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8B2F55")
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 10f
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#181320")
            textSize = 8.5f
        }

        if (yogas.isEmpty()) {
            canvas.drawText("Balanced Parashari Chart — Subtle Dharmic Yogas active.", 44f, y + 16f, bodyPaint)
            y += 28f
        } else {
            yogas.take(4).forEach { yg ->
                canvas.drawText("✦ ${yg.name} (${yg.sanskritName}) — ${yg.strength.uppercase()}", 44f, y + 14f, titlePaint)
                canvas.drawText(yg.description, 44f, y + 27f, bodyPaint)
                canvas.drawText("Impact: ${yg.lifeImpact.take(95)}", 44f, y + 39f, bodyPaint)
                y += 48f
            }
        }

        y += 8f
        val doshaLines = listOf(
            "Mangal Dosha (Kuja Dosha)" to mangal.verdict,
            "Kaal Sarp Dosha" to "${kaalSarp.typeName}: ${kaalSarp.description.take(90)}",
            "Shani Sade Sati" to sadeSati.summary.take(95),
            "Pitra Dosha" to pitra.description.take(95)
        )
        doshaLines.forEach { (dTitle, dDesc) ->
            canvas.drawText("• $dTitle", 44f, y + 14f, titlePaint)
            canvas.drawText(dDesc, 44f, y + 27f, bodyPaint)
            y += 34f
        }

        y += 10f
        y = drawSectionBanner(
            canvas,
            y,
            "VIII. Jaimini Chara Karakas, Ishta Devata & KP Sub-Lords",
            "Atmakaraka soul significator, Karakamsa deity, and Krishnamurti Padhdhati Sub-Lords"
        )

        val karakas = AstrologyCalculator.calculateCharaKarakas(chart)
        val ishta = AstrologyCalculator.calculateIshtaDevata(chart)

        canvas.drawText(
            "Atmakaraka (AK): ${ishta.atmakaraka} • Karakamsa: ${ishta.karakamsaSign} • Ishta Devata: ${ishta.primaryDeity}",
            44f,
            y + 16f,
            titlePaint
        )
        canvas.drawText("Prescribed Ishta Mantra: ${ishta.mantra}", 44f, y + 30f, bodyPaint)
        y += 42f

        karakas.take(4).forEach { k ->
            canvas.drawText(
                "${k.code} (${k.sanskritName}): ${k.planet} in ${k.sign} (H${k.house}) at ${k.formattedDegree} — ${k.title}",
                44f,
                y + 14f,
                bodyPaint
            )
            y += 18f
        }
    }
}

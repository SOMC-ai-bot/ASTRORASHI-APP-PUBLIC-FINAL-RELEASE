package com.astronex.app.utils

import android.content.Context
import android.content.Intent
import com.astronex.app.model.*
import java.io.File
import java.io.FileOutputStream

object LifeReportDocGenerator {

    private const val PRIVATE_DOC_DIR = "private_life_report_docs"

    private fun sanitizeOwnerFolder(uid: String): String {
        return uid.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
    }

    fun getUserPrivateDocDir(context: Context, safeOwnerUid: String): File {
        val dir = File(File(context.cacheDir, PRIVATE_DOC_DIR), safeOwnerUid)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun clearPrivateDocCache(context: Context?, specificOwnerUid: String? = null) {
        if (context == null) return
        try {
            val root = File(context.cacheDir, PRIVATE_DOC_DIR)
            if (specificOwnerUid != null) {
                val userDir = File(root, sanitizeOwnerFolder(specificOwnerUid))
                if (userDir.exists()) userDir.deleteRecursively()
            } else {
                if (root.exists()) root.deleteRecursively()
                // Remove legacy shared cached files so guests cannot discover old exports.
                context.cacheDir.listFiles()?.forEach { file ->
                    if (file.isFile && file.name.startsWith("AstroNex_Report_") && file.name.endsWith(".doc", ignoreCase = true)) {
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
        return "AstroNex_Report_${safeName}_$safeTitle.doc"
    }

    fun generateLifeReportDoc(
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
            .takeIf { it.isNotBlank() && it.endsWith(".doc", ignoreCase = true) }
            ?: defaultFileName(profile.name, report.title)
        val outputFile = File(getUserPrivateDocDir(context, safeOwner), safeFileName)

        val htmlContent = buildHtmlDocument(profile, report)
        FileOutputStream(outputFile).use { fos ->
            fos.write(htmlContent.toByteArray(Charsets.UTF_8))
        }
        return outputFile
    }

    internal fun buildHtmlDocument(profile: BirthProfile, report: GeneratedLifeReport): String {
        val esc = ReportDocSvgBuilder::escapeXml
        val sb = StringBuilder()
        sb.append(
            """
            <!DOCTYPE html>
            <html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:w='urn:schemas-microsoft-com:office:word' lang='en'>
            <head>
              <meta charset='UTF-8'/>
              <title>${esc(report.title)} — ${esc(profile.name)}</title>
              <style>
                @page { size: A4; margin: 18mm 16mm; }
                body { font-family: 'Segoe UI', Arial, sans-serif; color: #1e293b; background: #ffffff; margin: 0; padding: 24px; line-height: 1.62; font-size: 11pt; }
                .brand-bar { border-bottom: 2.5px solid #ea580c; padding-bottom: 10px; margin-bottom: 18px; display: flex; justify-content: space-between; align-items: baseline; }
                .brand-name { font-size: 20pt; font-weight: 800; color: #9a3412; letter-spacing: 0.4px; }
                .brand-accent { color: #ea580c; }
                .brand-sub { font-size: 8.5pt; font-weight: 700; color: #78350f; letter-spacing: 1px; text-transform: uppercase; }
                .hero { background: #fff7ed; border: 1.5px solid #ea580c; border-radius: 8px; padding: 18px; margin-bottom: 18px; break-inside: avoid; }
                .badge { display: inline-block; background: #ffedd5; color: #9a3412; font-size: 8.5pt; font-weight: 700; padding: 3px 10px; border-radius: 999px; text-transform: uppercase; margin-bottom: 6px; }
                h1 { font-family: Georgia, serif; color: #0f172a; font-size: 20pt; margin: 4px 0 6px 0; }
                .subtitle { color: #475569; font-size: 11pt; margin: 0 0 10px 0; }
                .meta { font-size: 9.5pt; color: #334155; margin: 2px 0; }
                .stats-row { margin-top: 10px; font-size: 9pt; font-weight: 700; color: #c2410c; }
                h2 { font-family: Georgia, serif; color: #9a3412; font-size: 14.5pt; border-bottom: 1.5px solid #fdba74; padding-bottom: 4px; margin: 22px 0 8px 0; page-break-after: avoid; }
                h3 { color: #0f172a; font-size: 11.5pt; margin: 14px 0 6px 0; page-break-after: avoid; }
                .chap-tag { font-size: 8.5pt; font-weight: 800; color: #ea580c; text-transform: uppercase; letter-spacing: 0.8px; margin-top: 20px; page-break-after: avoid; }
                .chap-sub { font-style: italic; color: #64748b; font-size: 10pt; margin: 0 0 10px 0; page-break-after: avoid; }
                .exec-box { background: #fff7ed; border-left: 4px solid #ea580c; padding: 10px 14px; border-radius: 4px; margin: 10px 0 12px 0; break-inside: avoid; }
                .exec-label { font-size: 8.5pt; font-weight: 800; color: #c2410c; text-transform: uppercase; margin-bottom: 4px; }
                .box-grid { background: #f8fafc; border: 1px solid #cbd5e1; border-radius: 6px; padding: 12px 16px; margin: 10px 0; break-inside: avoid; }
                .box-green { border-left: 4px solid #16a34a; background: #f0fdf4; }
                .box-amber { border-left: 4px solid #d97706; background: #fffbeb; }
                ul { margin: 6px 0 10px 0; padding-left: 20px; }
                li { margin-bottom: 5px; }
                table { width: 100%; border-collapse: collapse; margin: 12px 0 16px 0; font-size: 9.5pt; page-break-inside: auto; }
                thead { display: table-header-group; }
                tr { page-break-inside: avoid; break-inside: avoid; }
                th { background: #9a3412; color: #ffffff; text-align: left; padding: 7px 8px; font-weight: 700; border: 1px solid #9a3412; }
                td { padding: 6px 8px; border: 1px solid #e2e8f0; vertical-align: top; }
                tbody tr:nth-child(even) { background: #fffbeb; }
                .table-title { font-weight: 700; color: #9a3412; font-size: 10.5pt; margin: 12px 0 4px 0; page-break-after: avoid; }
                .diagram-card { border: 1px solid #fdba74; background: #fffdf9; border-radius: 8px; padding: 12px; margin: 14px 0; text-align: center; break-inside: avoid; }
                .diagram-title { font-weight: 700; color: #9a3412; font-size: 11pt; text-align: left; }
                .diagram-caption { color: #64748b; font-size: 9pt; text-align: left; margin-bottom: 10px; }
                .remedy-card { border: 1px solid #cbd5e1; background: #f8fafc; border-radius: 6px; padding: 10px 14px; margin: 8px 0; break-inside: avoid; }
                .remedy-head { font-weight: 700; color: #9a3412; font-size: 10.5pt; margin-bottom: 4px; }
                .remedy-timing { font-size: 9pt; font-weight: 700; color: #b45309; margin-top: 4px; }
                .chap-synth { font-weight: 600; color: #334155; background: #f8fafc; padding: 8px 12px; border-radius: 4px; margin-top: 8px; break-inside: avoid; }
                .disclaimer { font-size: 8.8pt; color: #475569; border-top: 1px solid #cbd5e1; padding-top: 10px; margin-top: 20px; }
              </style>
            </head>
            <body>
              <div class='brand-bar'>
                <div>
                  <span class='brand-name'>Astro<span class='brand-accent'>Rashi</span></span>
                  <div class='brand-sub'>Vedic Astrology &amp; Ephemeris Dossier</div>
                </div>
                <div class='meta'>Generated: ${esc(report.generatedDate)}</div>
              </div>

              <div class='hero'>
                <div class='badge'>${esc(report.badgeText)}</div>
                <h1>${esc(report.title)}</h1>
                ${if (report.subtitle.isNotBlank()) "<p class='subtitle'>${esc(report.subtitle)}</p>" else ""}
                <div class='meta'><strong>Native:</strong> ${esc(report.profileName)}</div>
                ${if (report.birthDetailsSummary.isNotBlank()) "<div class='meta'><strong>Birth Details:</strong> ${esc(report.birthDetailsSummary)}</div>" else ""}
                ${if (report.coordinatesSummary.isNotBlank()) "<div class='meta'><strong>Coordinates:</strong> ${esc(report.coordinatesSummary)}</div>" else ""}
                <div class='stats-row'>${report.chapters.size} Chapters &bull; ${report.totalTableCount()} Tables &bull; ${report.totalDiagramCount()} Vector Charts &bull; ~${report.totalWordCount()} Words</div>
              </div>
            """.trimIndent()
        )

        if (report.introductionParagraphs.isNotEmpty() || report.methodologyTable != null) {
            sb.append("<h2>Introduction &amp; Calculation Methodology</h2>")
            report.introductionParagraphs.forEach { p ->
                sb.append("<p>${esc(p)}</p>")
            }
            report.methodologyTable?.let { appendTableHtml(sb, it) }
        }

        if (report.keyStrengths.isNotEmpty()) {
            sb.append("<div class='box-grid box-green'><h3>Key Identified Chart Strengths</h3><ul>")
            report.keyStrengths.forEach { sb.append("<li>${esc(it)}</li>") }
            sb.append("</ul></div>")
        }

        if (report.keyGrowthAreas.isNotEmpty()) {
            sb.append("<div class='box-grid box-amber'><h3>Key Growth &amp; Focus Areas</h3><ul>")
            report.keyGrowthAreas.forEach { sb.append("<li>${esc(it)}</li>") }
            sb.append("</ul></div>")
        }

        report.primaryDiagrams.forEach { spec ->
            sb.append(ReportDocSvgBuilder.buildDiagramSvg(spec))
        }

        report.chapters.forEach { ch ->
            sb.append("<div class='chap-tag'>Chapter ${ch.chapterNumber}</div>")
            sb.append("<h2>Chapter ${ch.chapterNumber}: ${esc(ch.title)}</h2>")
            sb.append("<p class='chap-sub'>${esc(ch.subtitle)}</p>")

            if (ch.executiveSummary.isNotBlank()) {
                sb.append(
                    "<div class='exec-box'><div class='exec-label'>Executive Summary</div><div>${esc(ch.executiveSummary)}</div></div>"
                )
            }

            ch.contentParagraphs.forEach { para ->
                sb.append("<p>${esc(para)}</p>")
            }

            ch.tables.forEach { tbl ->
                appendTableHtml(sb, tbl)
            }

            ch.chapterDiagram?.let { spec ->
                sb.append(ReportDocSvgBuilder.buildDiagramSvg(spec))
            }

            if (ch.traditionalInsights.isNotEmpty()) {
                sb.append("<div class='box-grid'><h3>Classical Jyotish Principles</h3><ul>")
                ch.traditionalInsights.forEach { sb.append("<li>${esc(it)}</li>") }
                sb.append("</ul></div>")
            }

            if (ch.practicalGuidance.isNotEmpty()) {
                sb.append("<div class='box-grid box-green'><h3>Practical Action Guidance</h3><ul>")
                ch.practicalGuidance.forEach { sb.append("<li>${esc(it)}</li>") }
                sb.append("</ul></div>")
            }

            if (ch.chapterConclusion.isNotBlank()) {
                sb.append("<div class='chap-synth'><strong>Synthesis:</strong> ${esc(ch.chapterConclusion)}</div>")
            }
        }

        if (report.masterRemedies.isNotEmpty()) {
            sb.append("<h2>Traditional Remedies &amp; Mindful Stewardship</h2>")
            report.masterRemedies.forEach { rem ->
                sb.append(
                    """
                    <div class='remedy-card'>
                      <div class='remedy-head'>${esc(rem.category.uppercase())} &bull; ${esc(rem.title)}</div>
                      <div>${esc(rem.guidance)}</div>
                      <div class='remedy-timing'>Timing: ${esc(rem.timing)}</div>
                    </div>
                    """.trimIndent()
                )
            }
        }

        if (report.overallConclusion.isNotEmpty()) {
            sb.append("<h2>Overall Conclusion</h2>")
            report.overallConclusion.forEach { p ->
                sb.append("<p>${esc(p)}</p>")
            }
        }

        if (report.disclaimer.isNotBlank()) {
            sb.append("<div class='disclaimer'><strong>Notice:</strong> ${esc(report.disclaimer)}</div>")
        }

        sb.append("</body></html>")
        return sb.toString()
    }

    private fun appendTableHtml(sb: StringBuilder, table: ReportTable) {
        val esc = ReportDocSvgBuilder::escapeXml
        sb.append("<div class='table-title'>${esc(table.title)}</div>")
        sb.append("<table><thead><tr>")
        table.headers.forEach { h ->
            sb.append("<th>${esc(h)}</th>")
        }
        sb.append("</tr></thead><tbody>")
        table.rows.forEach { row ->
            sb.append("<tr>")
            row.forEach { cell ->
                sb.append("<td>${esc(cell)}</td>")
            }
            sb.append("</tr>")
        }
        sb.append("</tbody></table>")
    }

    fun shareLifeReportDoc(context: Context, docFile: File, reportTitle: String): Intent {
        val shareIntent = ShareFileUtils.buildShareFileIntent(
            context = context,
            file = docFile,
            mimeType = "application/msword",
            subject = "AstroRashi Report (.doc) — $reportTitle",
            bodyText = "Attached is your Word-compatible Vedic Astrology Report Dossier ($reportTitle)."
        )
        ShareFileUtils.launchChooser(context, shareIntent, "Share Life Report Word Document")
        return shareIntent
    }
}

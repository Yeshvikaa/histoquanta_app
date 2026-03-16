package com.simats.histoquanta.utils

import com.simats.histoquanta.data.*
import java.text.SimpleDateFormat
import java.util.*

object ReportHtmlGenerator {

    private val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    /**
     * Generates a fully styled HTML report.
     *
     * @param report The report data
     * @param clinicName Clinic name (default: HistoQuanta Pathology)
     * @param clinicAddr Clinic address
     * @param clinicContact Contact info
     * @param pathologist Pathologist name
     * @param clinicalHistory Clinical history (optional; not in Report model yet)
     */
    fun generate(
        report: Report,
        clinicName: String = "HistoQuanta Pathology",
        clinicAddr: String = "123 Lab Street, City",
        clinicContact: String = "Phone: 000-000-0000 | contact@histoquanta.com",
        pathologist: String = "Dr. Pathologist",
        clinicalHistory: String = "-"  // Pass from UI/DB as needed
    ): String {

        val reportDate = dateFmt.format(Date())
        val reportId = "HQ-${report.patientId}-${System.currentTimeMillis() / 1000}"

        val sections = StringBuilder()

        // BREAST section
        report.breast?.let { b ->
            val content = buildBreastTable(b)
            if (content.isNotBlank()) {
                sections.append("""
                    <div class="section">
                      <h2>BREAST — Biomarkers</h2>
                      <table class="biomarker-table">$content</table>
                    </div>
                """.trimIndent())
            }
        }

        // GIT
        report.git?.let { g ->
            val content = buildGITTable(g)
            if (content.isNotBlank()) {
                sections.append("""
                    <div class="section">
                      <h2>GIT — Tumor Markers</h2>
                      <table class="biomarker-table">$content</table>
                    </div>
                """.trimIndent())
            }
        }

        // Thyroid
        report.Thyroid?.ki67?.let { k ->
            sections.append("""
                <div class="section">
                  <h2>Thyroid</h2>
                  <table class="biomarker-table">
                    <tr><th>Ki67</th><td>${escape(k.range)}<br><strong>${escape(k.result)}</strong></td></tr>
                  </table>
                </div>
            """.trimIndent())
        }

        // SOFT TISSUE
        report.softTissue?.ki67?.let { k ->
            sections.append("""
                <div class="section">
                  <h2>SOFT TISSUE</h2>
                  <table class="biomarker-table">
                    <tr><th>Ki67</th><td>${escape(k.range)}<br><strong>${escape(k.result)}</strong></td></tr>
                  </table>
                </div>
            """.trimIndent())
        }

        // HEAD & NECK
        report.HeadNeck?.let { hn ->
            val rows = StringBuilder()
            hn.p16?.let { p ->
                rows.append("<tr><th>p16</th><td>${escape(p.range)}<br><strong>${escape(p.result)}</strong></td></tr>")
            }
            hn.her2?.let { h ->
                val icon = iconForResult(h.result)
                rows.append("""
                    <tr>
                      <th>HER2</th>
                      <td>
                        ${escape(h.staining ?: "-")}<br>
                        <strong>${escape(h.result)}</strong> $icon
                      </td>
                    </tr>
                """.trimIndent())
            }
            if (rows.isNotEmpty()) {
                sections.append("""
                    <div class="section">
                      <h2>HEAD &amp; NECK</h2>
                      <table class="biomarker-table">$rows</table>
                    </div>
                """.trimIndent())
            }
        }

        // Lungs
        report.Lungs?.let { l ->
            val icon = iconForResult(l.result)
            sections.append("""
                <div class="section">
                  <h2>Lungs</h2>
                  <table class="biomarker-table">
                    <tr>
                      <th>Staining</th>
                      <td>
                        ${escape(l.staining)}<br>
                        <strong>${escape(l.result)}</strong> $icon
                      </td>
                    </tr>
                  </table>
                </div>
            """.trimIndent())
        }

        if (sections.isEmpty()) {
            sections.append("""
              <div class="section">
                <h2>Report</h2>
                <p class="empty">No biomarkers available.</p>
              </div>
            """.trimIndent())
        }

        // Build final HTML
        return htmlTemplate()
            .replace("%CLINIC_NAME%", escape(clinicName))
            .replace("%CLINIC_ADDR%", escape(clinicAddr))
            .replace("%CLINIC_CONTACT%", escape(clinicContact))
            .replace("%REPORT_ID%", escape(reportId))
            .replace("%REPORT_DATE%", escape(reportDate))
            .replace("%PATIENT_NAME%", escape(report.patientName ?: "-"))
            .replace("%PATIENT_ID%", escape(report.patientId))
            .replace("%AGE_GENDER%", escape("${report.patientAge ?: "-"} / ${report.patientGender ?: "-"}"))
            .replace("%DOCTOR%", escape(report.consultedDoctor ?: "-"))
            .replace("%CLINICAL_HISTORY%", escape(clinicalHistory))  // ✅ Now included
            .replace("%PATHOLOGIST%", escape(pathologist))
            .replace("%REPORT_SECTIONS%", sections.toString())
    }

    // ───── BREAST TABLE ─────────────────────────────────────────────
    private fun buildBreastTable(b: Breast): String {
        val rows = StringBuilder()

        b.er?.let { er ->
            er.allredScore?.let { a ->
                val displayResult = a.result?.let { escape(it) }
                    ?: run {
                        val total = a.totalScore ?: 0
                        if (total <= 2) "Negative" else "Positive"
                    }
                val icon = iconForResult(displayResult)
                val color = colorForResult(displayResult)

                rows.append("""
                    <tr>
                      <th>ER — Allred</th>
                      <td>
                        Proportion: ${a.proportionScore ?: "?"}, Intensity: ${a.intensityScore ?: "?"}<br>
                        Total: <strong>${a.totalScore ?: "?"}</strong><br>
                        <strong style="color:$color">$displayResult $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }

            er.hScore?.let { h ->
                val displayResult = escape(h.result ?: "-")
                rows.append("""
                    <tr>
                      <th>ER — H-Score</th>
                      <td>
                        Weak: ${h.weakScore ?: 0}%, Moderate: ${h.moderateScore ?: 0}%, Strong: ${h.strongScore ?: 0}%<br>
                        Total: <strong>${h.totalScore ?: "?"}</strong><br>
                        <strong>${displayResult}</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
        }

        b.pr?.let { pr ->
            pr.allredScore?.let { a ->
                val displayResult = a.result?.let { escape(it) }
                    ?: run {
                        val total = a.totalScore ?: 0
                        if (total <= 2) "Negative" else "Positive"
                    }
                val icon = iconForResult(displayResult)
                val color = colorForResult(displayResult)

                rows.append("""
                    <tr>
                      <th>PR — Allred</th>
                      <td>
                        Proportion: ${a.proportionScore ?: "?"}, Intensity: ${a.intensityScore ?: "?"}<br>
                        Total: <strong>${a.totalScore ?: "?"}</strong><br>
                        <strong style="color:$color">$displayResult $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }

            pr.hScore?.let { h ->
                val displayResult = escape(h.result ?: "-")
                rows.append("""
                    <tr>
                      <th>PR — H-Score</th>
                      <td>
                        Weak: ${h.weakScore ?: 0}%, Moderate: ${h.moderateScore ?: 0}%, Strong: ${h.strongScore ?: 0}%<br>
                        Total: <strong>${h.totalScore ?: "?"}</strong><br>
                        <strong>${displayResult}</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
        }

        b.her2?.let { h ->
            val displayResult = escape(h.result ?: "-")
            val icon = iconForResult(h.result)
            val color = colorForResult(h.result)
            rows.append("""
                <tr>
                  <th>HER2</th>
                  <td>
                    Staining: <strong>${escape(h.staining ?: "-")}</strong><br>
                    <strong style="color:$color">$displayResult $icon</strong>
                  </td>
                </tr>
            """.trimIndent())
        }

        b.ki67?.let { k ->
            val displayResult = escape(k.result ?: "-")
            val icon = iconForResult(k.result)
            val color = colorForResult(k.result)
            rows.append("""
                <tr>
                  <th>Ki67</th>
                  <td>
                    Range: <strong>${escape(k.range ?: "-")}</strong><br>
                    <strong style="color:$color">$displayResult $icon</strong>
                  </td>
                </tr>
            """.trimIndent())
        }

        return rows.toString()
    }

    // ───── GIT TABLE ────────────────────────────────────────────────
    private fun buildGITTable(g: GIT): String {
        val rows = StringBuilder()

        g.adenocarcinoma?.let { a ->
            a.her2Surgical?.let { h ->
                val icon = iconForResult(h.result)
                val color = colorForResult(h.result)
                rows.append("""
                    <tr>
                      <th>Adeno — HER2 (Surgical)</th>
                      <td>
                        ${escape(h.staining)}<br>
                        <strong style="color:$color">${escape(h.result)} $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
            a.her2Biopsy?.let { h ->
                val icon = iconForResult(h.result)
                val color = colorForResult(h.result)
                rows.append("""
                    <tr>
                      <th>Adeno — HER2 (Biopsy)</th>
                      <td>
                        ${escape(h.staining)}<br>
                        <strong style="color:$color">${escape(h.result)} $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
        }

        g.net?.let { n ->
            val icon = iconForResult(n.result)
            val color = colorForResult(n.result)
            rows.append("""
                <tr>
                  <th>NET</th>
                  <td>
                    ${escape(n.range)}<br>
                    <strong style="color:$color">${escape(n.result)} $icon</strong>
                  </td>
                </tr>
            """.trimIndent())
        }

        g.gist?.let { gi ->
            gi.ki67?.let { k ->
                val icon = iconForResult(k.result)
                val color = colorForResult(k.result)
                rows.append("""
                    <tr>
                      <th>GIST Ki67</th>
                      <td>
                        ${escape(k.range)}<br>
                        <strong style="color:$color">${escape(k.result)} $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
            gi.kit?.let { kit ->
                val icon = iconForResult(kit.result)
                val color = colorForResult(kit.result)
                rows.append("""
                    <tr>
                      <th>GIST KIT</th>
                      <td>
                        ${escape(kit.stainingPattern)}<br>
                        <strong style="color:$color">${escape(kit.result)} $icon</strong>
                      </td>
                    </tr>
                """.trimIndent())
            }
        }

        return rows.toString()
    }

    // ───── HELPERS ──────────────────────────────────────────────────

    private fun iconForResult(result: String?): String {
        return when {
            result == null -> ""
            result.contains("positive", ignoreCase = true) -> "✅"
            result.contains("negative", ignoreCase = true) -> "❌"
            result.contains("equivocal", ignoreCase = true) -> "❓"
            else -> "⚠️"
        }
    }

    private fun colorForResult(result: String?): String {
        return when {
            result == null -> "inherit"
            result.contains("positive", ignoreCase = true) -> "var(--accent-positive)"
            result.contains("negative", ignoreCase = true) -> "var(--accent-negative)"
            else -> "inherit"
        }
    }

    private fun escape(s: String?): String {
        if (s == null) return "-"
        return s
            .replace("&", "&amp;")
            .replace("<", "<")
            .replace(">", ">")
            .replace("\"", "&quot;")
            .replace("\n", "<br>")
    }

    // ───── HTML TEMPLATE ────────────────────────────────────────────
    private fun htmlTemplate(): String = """
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width,initial-scale=1" />
<title>Pathology Report - %PATIENT_ID%</title>
<style>
  :root {
    --brand: #0b5dd7;
    --muted: #6b7280;
    --card: #ffffff;
    --paper: #f9fbff;
    --accent-positive: #10b981;
    --accent-negative: #ef4444;
    --border: #e6eefc;
    --mono: "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  }
  * { box-sizing: border-box; }
  html, body {
    font-family: var(--mono);
    background: var(--paper);
    margin: 0;
    padding: 16px;
    color: #1e293b;
    line-height: 1.5;
  }
  .container {
    max-width: 960px;
    margin: 0 auto;
    background: white;
    box-shadow: 0 4px 24px rgba(11, 93, 215, 0.08);
    border-radius: 10px;
    overflow: hidden;
  }
  header {
    padding: 24px 32px;
    border-bottom: 1px solid var(--border);
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
    align-items: center;
  }
  .logo {
    width: 72px;
    height: 72px;
    border-radius: 10px;
    background: var(--brand);
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-weight: 700;
    font-size: 24px;
  }
  .clinic h1 {
    margin: 0 0 4px 0;
    font-size: 20px;
    color: var(--brand);
  }
  .clinic p {
    margin: 2px 0;
    color: var(--muted);
    font-size: 14px;
  }
  .header-meta {
    text-align: right;
    margin-left: auto;
    min-width: 180px;
  }
  .header-meta div {
    font-size: 13px;
  }
  .header-meta .id {
    font-weight: 700;
    color: #0f172a;
    margin-top: 2px;
  }

  .meta {
    padding: 20px 32px;
    border-bottom: 1px solid var(--border);
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: 16px;
  }
  .meta-item {
    display: flex;
    flex-direction: column;
  }
  .meta-label {
    font-size: 12px;
    color: var(--muted);
    font-weight: 600;
    margin-bottom: 4px;
  }
  .meta-value {
    font-weight: 600;
    color: #0f172a;
  }

  .section {
    padding: 24px 32px;
    border-bottom: 1px solid var(--border);
  }
  .section:last-child {
    border-bottom: none;
  }
  .section h2 {
    margin: 0 0 16px 0;
    color: var(--brand);
    font-size: 16px;
    font-weight: 700;
  }

  .biomarker-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 14px;
  }
  .biomarker-table th,
  .biomarker-table td {
    padding: 12px 16px;
    text-align: left;
    vertical-align: top;
    border-bottom: 1px solid #edf2f9;
  }
  .biomarker-table th {
    width: 180px;
    color: var(--muted);
    font-weight: 600;
    white-space: nowrap;
  }
  .biomarker-table td {
    font-weight: 500;
  }
  .biomarker-table td strong {
    display: block;
    margin-top: 4px;
  }
  .empty {
    color: var(--muted);
    font-style: italic;
  }

  footer {
    padding: 20px 32px;
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    align-items: flex-start;
    gap: 16px;
  }
  .doctor {
    font-size: 14px;
  }
  .footer-right {
    text-align: right;
    color: var(--muted);
    font-size: 13px;
  }

  @media print {
    body { padding: 0; background: white; }
    .container { box-shadow: none; border-radius: 0; }
    header, .meta, .section, footer { page-break-inside: avoid; }
    .biomarker-table { font-size: 12px; }
    .biomarker-table th { width: 150px; }
  }

  @media (max-width: 600px) {
    .meta {
      grid-template-columns: 1fr;
    }
    header {
      flex-direction: column;
      text-align: center;
    }
    .header-meta {
      margin-left: 0;
    }
  }
</style>
</head>
<body>
  <div class="container">
    <header>
      <div class="logo">HQ</div>
      <div class="clinic">
        <h1>%CLINIC_NAME%</h1>
        <p>%CLINIC_ADDR%</p>
        <p>%CLINIC_CONTACT%</p>
      </div>
      <div class="header-meta">
        <div>Report ID</div>
        <div class="id">%REPORT_ID%</div>
        <div style="margin-top:8px">Date</div>
        <div>%REPORT_DATE%</div>
      </div>
    </header>

    <div class="meta">
      <div class="meta-item">
        <div class="meta-label">Patient Name</div>
        <div class="meta-value">%PATIENT_NAME%</div>
      </div>
      <div class="meta-item">
        <div class="meta-label">Patient ID</div>
        <div class="meta-value">%PATIENT_ID%</div>
      </div>
      <div class="meta-item">
        <div class="meta-label">Age / Gender</div>
        <div class="meta-value">%AGE_GENDER%</div>
      </div>
      <div class="meta-item">
        <div class="meta-label">Referring Doctor</div>
        <div class="meta-value">%DOCTOR%</div>
      </div>
      <div class="meta-item">
        <div class="meta-label">Clinical History</div>
        <div class="meta-value">%CLINICAL_HISTORY%</div>
      </div>
    </div>

    %REPORT_SECTIONS%

    <footer>
      <div class="doctor">
        <div>Pathologist: <strong>%PATHOLOGIST%</strong></div>
        <div style="margin-top:8px; color: var(--muted)">Signature: ____________________</div>
      </div>
      <div class="footer-right">
        <div>Generated by HistoQuanta</div>
        <div style="margin-top:6px">Electronic copy only</div>
      </div>
    </footer>
  </div>
</body>
</html>
    """.trimIndent()
}
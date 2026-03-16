// File: ui/GuidelineContentProvider.kt
package com.simats.histoquanta.ui

import android.content.Context

object GuidelineContentProvider {

    fun getGuidelineFor(marker: String, context: Context): String {
        return when (marker.uppercase()) {
            "ER" -> erGuideline(context)
            "PR" -> prGuideline(context)
            "HER2" -> her2Guideline(context)
            "KI67" -> ki67Guideline(context)
            "P16" -> p16Guideline(context)
            "HER2_SURGICAL" -> her2SurgicalGuideline(context)
            "HER2_BIopsy" -> her2BiopsyGuideline(context)
            "HER2_RESULT" -> her2ResultGuideline(context)
            "TUMOR_TYPES" -> tumorTypesGuideline(context)
            else -> "No guideline available for $marker"
        }
    }

    private fun erGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">ER (Estrogen Receptor) Guidelines</p>
            <p><i><small>Based on CAP/ASCO 2020 Guidelines</small></i></p>

            <p style="font-weight:bold; margin-top:16dp;">Scoring System</p>
            <p>% of positive cells × intensity score = total score</p>

            <p style="font-weight:bold; margin-top:16dp;">Intensity Score</p>
            <ul>
              <li>Weak (1+) → score = 1</li>
              <li>Moderate (2+) → score = 2</li>
              <li>Strong (3+) → score = 3</li>
            </ul>

            <p style="font-weight:bold; margin-top:16dp;">Interpretation</p>
            <ul>
              <li>0–2: NEGATIVE</li>
              <li>3–8: POSITIVE</li>
            </ul>

            <p style="font-weight:bold; margin-top:16dp;">Notes</p>
            <p>• Use nuclear staining only<br/>
            • ≥1% positive nuclei = positive<br/>
            • Report percentage and intensity separately</p>
        """.trimIndent()
    }

    private fun prGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">PR (Progesterone Receptor) Guidelines</p>
            <p><i><small>Based on CAP/ASCO 2020 Guidelines</small></i></p>

            <p style="font-weight:bold; margin-top:16dp;">Scoring System</p>
            <p>% of positive cells × intensity score = total score</p>

            <p style="font-weight:bold; margin-top:16dp;">Intensity Score</p>
            <ul>
              <li>Weak (1+) → score = 1</li>
              <li>Moderate (2+) → score = 2</li>
              <li>Strong (3+) → score = 3</li>
            </ul>

            <p style="font-weight:bold; margin-top:16dp;">Interpretation</p>
            <ul>
              <li>0–2: NEGATIVE</li>
              <li>3–8: HORMONAL POSITIVE</li>
            </ul>

            <p style="font-weight:bold; margin-top:16dp;">Notes</p>
            <p>• Nuclear staining only<br/>
            • Report as % positive cells<br/>
            • PR status is prognostic even if ER negative</p>
        """.trimIndent()
    }

    private fun her2Guideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">HER2 IHC Scoring Guidelines</p>
            <p><i><small>Based on ASCO/CAP 2018 Updated Guidelines</small></i></p>

            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse; width: 100%; margin: 16dp 0;">
                <tr style="background-color: #f2f2f2;">
                    <th>HER2 IHC Score</th>
                    <th>HER2 IHC Pattern in Surgical Specimen</th>
                </tr>
                <tr>
                    <td><b>0</b></td>
                    <td>No reactivity or membranous reactivity in <10% of cancer cells</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>1+</b></td>
                    <td>Faint or barely perceptible membranous reactivity in ≥10% of cancer cells; cells are reactive only in part of their membrane</td>
                </tr>
                <tr>
                    <td><b>2+</b></td>
                    <td>Weak to moderate complete, basolateral or lateral membranous reactivity in ≥10% of tumor cells</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>3+</b></td>
                    <td>Strong complete, basolateral or lateral membranous reactivity in ≥10% of cancer cells</td>
                </tr>
            </table>
        """.trimIndent()
    }

    private fun ki67Guideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">Ki67 Guidelines</p>
            <p><i><small>Based on St. Gallen 2023 Consensus</small></i></p>

            <p style="font-weight:bold; margin-top:16dp;">Scoring System</p>
            <p>Select 10 high-power fields (HPF), count 1000 cells</p>

            <p style="font-weight:bold; margin-top:16dp;">Interpretation</p>
            <ul>
              <li><10%: LOW</li>
              <li>10–30%: INTERMEDIATE</li>
              <li>>30%: HIGH</li>
            </ul>

            <p style="font-weight:bold; margin-top:16dp;">Notes</p>
            <p>• Count only invasive carcinoma cells<br/>
            • Avoid areas of necrosis or inflammation<br/>
            • Report as percentage of positive nuclei</p>
        """.trimIndent()
    }

    private fun p16Guideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">p16 as a Surrogate for Transcriptionally Active High-Risk HPV</p>
            <p><i><small>Guidelines for Interpretation</small></i></p>

            <p style="font-weight:bold; margin-top:16dp; color:#d32f2f;">Negative</p>
            <p>Less than 50% diffuse and moderate-to-strong nuclear and cytoplasmic staining</p>

            <p style="font-weight:bold; margin-top:16dp; color:#ff9800;">Equivocal</p>
            <p>Less than 70% but greater than or equal to 50% diffuse and moderate-to-strong nuclear and cytoplasmic staining</p>

            <p style="font-weight:bold; margin-top:16dp; color:#388e3c;">Positive</p>
            <p>Greater than or equal to 70% diffuse and moderate-to-strong nuclear and cytoplasmic staining</p>

            <p style="font-weight:bold; margin-top:16dp;">Other Results</p>
            <p>Including cytology specimens (specify):</p>
        """.trimIndent()
    }

    private fun her2SurgicalGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">HER2 IHC Scoring Guidelines - Surgical Specimen</p>
            <p><i><small>Detailed Scoring Criteria</small></i></p>

            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse; width: 100%; margin: 16dp 0;">
                <tr style="background-color: #f2f2f2;">
                    <th>HER2 IHC Score</th>
                    <th>HER2 IHC Pattern in Surgical Specimen</th>
                </tr>
                <tr>
                    <td><b>0</b></td>
                    <td>No reactivity or membranous reactivity in <10% of cancer cells</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>1+</b></td>
                    <td>Faint or barely perceptible membranous reactivity in ≥10% of cancer cells; cells are reactive only in part of their membrane</td>
                </tr>
                <tr>
                    <td><b>2+</b></td>
                    <td>Weak to moderate complete, basolateral or lateral membranous reactivity in ≥10% of tumor cells</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>3+</b></td>
                    <td>Strong complete, basolateral or lateral membranous reactivity in ≥10% of cancer cells</td>
                </tr>
            </table>
        """.trimIndent()
    }

    private fun her2BiopsyGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">HER2 IHC Pattern in Biopsy Specimen</p>
            <p><i><small>Assessment Guidelines for Biopsy Samples</small></i></p>

            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse; width: 100%; margin: 16dp 0;">
                <tr style="background-color: #f2f2f2;">
                    <th>HER2 IHC Pattern in Biopsy Specimen</th>
                    <th>HER2 Expression Assessment</th>
                </tr>
                <tr>
                    <td>No reactivity or no membranous reactivity in any cancer cell</td>
                    <td><b>Negative by IHC</b></td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td>Cancer cell cluster* with a faint or barely perceptible membranous reactivity irrespective of percentage of cancer cells positive</td>
                    <td><b>Negative by IHC</b></td>
                </tr>
                <tr>
                    <td>Cancer cell cluster* with a weak to moderate complete, basolateral, or lateral membranous reactivity irrespective of percentage of cancer cells positive</td>
                    <td><b>Equivocal by IHC</b></td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td>Cancer cell cluster* with a strong complete basolateral, or lateral membranous reactivity irrespective of percentage of cancer cells positive</td>
                    <td><b>Positive</b></td>
                </tr>
            </table>

            <p style="margin-top:12dp; font-size:12sp;"><i>*Cancer cell cluster defined as ≥5 contiguous cancer cells</i></p>
        """.trimIndent()
    }

    private fun her2ResultGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">HER2 IHC Result Categories</p>
            <p><i><small>Interpretation Guidelines</small></i></p>

            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse; width: 100%; margin: 16dp 0;">
                <tr style="background-color: #f2f2f2;">
                    <th>Result Category</th>
                    <th>Criteria</th>
                </tr>
                <tr>
                    <td><b>Negative (Score 0 or 0+)#</b></td>
                    <td>No staining observed (no distinct membrane staining) or Membrane staining that is incomplete and is faint/barely perceptible and within ≤10% of tumor cells</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Negative (Score 1+)#</b></td>
                    <td>Incomplete membrane staining that is faint/barely perceptible and within >10% of tumor cells</td>
                </tr>
                <tr>
                    <td><b>Equivocal (Score 2+)#†</b></td>
                    <td>Weak to moderate complete membrane staining in >10% of tumor cells or Complete membrane staining that is intense but within ≤10% of tumor cells*</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Positive (Score 3+)</b></td>
                    <td>Complete membrane staining that is intense and >10% of tumor cells*</td>
                </tr>
            </table>

            <p style="margin-top:12dp; font-size:12sp;"><i>#Requires FISH testing if equivocal<br/>
            †Consider reflex testing</i></p>
        """.trimIndent()
    }

    private fun tumorTypesGuideline(context: Context): String {
        return """
            <p style="font-size:20sp; font-weight:bold; color:#1976D2;">Types of Web/Information Center Recommendation Tumors</p>
            <p><i><small>Classification Guidelines</small></i></p>

            <table border="1" cellpadding="8" cellspacing="0" style="border-collapse: collapse; width: 100%; margin: 16dp 0;">
                <tr style="background-color: #f2f2f2;">
                    <th></th>
                    <th>Type 1</th>
                    <th>Type 2</th>
                    <th>Type 3</th>
                    <th>PPL association</th>
                </tr>
                <tr>
                    <td><b>Frequency</b></td>
                    <td>FMF / status</td>
                    <td>Number</td>
                    <td>TFX or score</td>
                    <td>Single or indirect</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Modality</b></td>
                    <td>Multifinal</td>
                    <td>-1.5 cm or less</td>
                    <td>UMMP, age-time and length test set on user sample</td>
                    <td>Multiple or indirect testing in use for use</td>
                </tr>
                <tr>
                    <td><b>Size</b></td>
                    <td>0.5-1.5 cm</td>
                    <td>-1.5 cm or less</td>
                    <td>Weighted, age-time and length test set on user sample</td>
                    <td>Multiple or indirect testing in use for use</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Location</b></td>
                    <td>Corpus</td>
                    <td>Corpus</td>
                    <td>Anywhere is missing</td>
                    <td>Corpus</td>
                </tr>
                <tr>
                    <td><b>Hyperparameters</b></td>
                    <td>Patient</td>
                    <td>Patient</td>
                    <td>Patient</td>
                    <td>Patient</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Card condition</b></td>
                    <td>CYC at patient</td>
                    <td>Mildly moderate</td>
                    <td>Shoulder</td>
                    <td>Long-term PPL use</td>
                </tr>
                <tr>
                    <td><b>Association</b></td>
                    <td>Cancer targets</td>
                    <td>Lung function</td>
                    <td></td>
                    <td></td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Background grade</b></td>
                    <td>Efficacy criteria due to the diagnosis of symptoms, partial or combined risk of breast cells, associated measures</td>
                    <td>Weighted, age-time and length test set on user sample</td>
                    <td>Usually normal</td>
                    <td>Previous oral hyperplasia, CCU, self hyperplasia, partial exacerbations and hyperplasia</td>
                </tr>
                <tr>
                    <td><b>Clinical Behavior</b></td>
                    <td>Classification: +100% by eye</td>
                    <td>15-50% modulated</td>
                    <td>TFX or score > 0 on with individual groups (no standard measure) in a single measurement sample</td>
                    <td>Positive classification: +10% by eye survival</td>
                </tr>
                <tr style="background-color: #f9f9f9;">
                    <td><b>Demographic Profile</b></td>
                    <td>75-90% are females in their 95% and 95% subjects</td>
                    <td>Could it match with females, mean age (SD)</td>
                    <td>More common in males, mean age (SD)</td>
                    <td>Usually in males and females, in their 95% and 95% subjects</td>
                </tr>
            </table>
        """.trimIndent()
    }
}
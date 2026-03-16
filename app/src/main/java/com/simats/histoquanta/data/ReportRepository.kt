package com.simats.histoquanta.data

import android.content.Context
import android.content.SharedPreferences
import com.simats.histoquanta.network.ApiService
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

/**
 * ReportRepository
 *
 * Responsibilities:
 * - Persist report JSON locally (SharedPreferences)
 * - Load/clear report
 * - Provide typed update methods for each section
 *
 * Design: Typed updates instead of generic "sections" map
 *         to leverage Kotlin's type safety and prevent runtime errors.
 */
class ReportRepository private constructor(context: Context) {

    private val reportPrefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("report_prefs", Context.MODE_PRIVATE)

    private val appContext = context.applicationContext
    private val gson = Gson()

    // Fetch IDs & names from SharedPreferences
    private fun getDoctorId(): String? =
        appContext.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .getString("doctor_id", null)

    private fun getPatientId(): String? =
        appContext.getSharedPreferences("PatientPrefs", Context.MODE_PRIVATE)
            .getString("patient_id", null)

    private fun getPatientname(): String? =
        appContext.getSharedPreferences("PatientPrefs", Context.MODE_PRIVATE)
            .getString("patient_name", null)

    private fun getPatientAge(): String? =
        appContext.getSharedPreferences("PatientPrefs", Context.MODE_PRIVATE)
            .getString("Age", null)

    private fun getPatientGender(): String? =
        appContext.getSharedPreferences("PatientPrefs", Context.MODE_PRIVATE)
            .getString("Gender", null)

    private fun getDoctorName(): String? =
        appContext.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .getString("doctorName", null)

    // Save report locally as JSON
    private fun saveReport(report: Report) {
        val json = gson.toJson(report)
        reportPrefs.edit().putString("report", json).apply()
    }

    // Load saved report (or null if none / invalid)
    fun loadReport(): Report? {
        return reportPrefs.getString("report", null)?.let { json ->
            try {
                gson.fromJson(json, Report::class.java)
            } catch (e: JsonSyntaxException) {
                null
            }
        }
    }

    // Clear saved report
    fun clearReport() {
        reportPrefs.edit().remove("report").apply()
    }

    // ─── Generic Updater (avoids code duplication) ───────────────────────────
    private fun updateReportAndUpload(
        updater: Report.() -> Report,
        callback: (Boolean, String?) -> Unit
    ) {
        val patientId = getPatientId() ?: return callback(false, "Patient ID is required")
        val patientName = getPatientname() // Optional — improves report header
        val patientAge = getPatientAge() // Optional — improves report header
        val patientGender = getPatientGender() // Optional — improves report header
        val doctorId = getDoctorId()
        val doctorName = getDoctorName() // Optional — improves report header

        // Load existing or create minimal report
        val current = loadReport() ?: Report(patientId = patientId  )

        // Apply update + ensure patientId is set
        val updated = current.updater().copy(
            patientId = patientId,
            patientAge = patientAge,
            patientGender = patientGender,
            patientName = patientName,
            doctorId = doctorId,
            // Optionally update consultedDoctor if doctorName available
            consultedDoctor = doctorName ?: current.consultedDoctor
        )

        // Save locally first (offline-first)
        saveReport(updated)

        // Upload via ApiService
        try {
            ApiService(appContext).sendReport(updated, callback)
        } catch (e: Exception) {
            callback(false, "API error: ${e.message}")
        }
    }

    // ─── Typed Update Methods ────────────────────────────────────────────────

    fun updateBreastAndUpload(breast: Breast, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(breast = breast) }, callback)

    fun updateGitAndUpload(git: GIT, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(git = git) }, callback)

    fun updateThyroidAndUpload(Thyroid: Thyroid, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(Thyroid = Thyroid) }, callback)

    fun updateSoftTissueAndUpload(softTissue: SoftTissue, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(softTissue = softTissue) }, callback)

    fun updateHeadNeckAndUpload(HeadNeck: HeadNeck, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(HeadNeck = HeadNeck) }, callback)

    fun updateLungsAndUpload(Lungs: Lungs, callback: (Boolean, String?) -> Unit) =
        updateReportAndUpload({ copy(Lungs = Lungs) }, callback)

    // Optional: Full report setter (e.g., after server sync)
    fun saveAndUploadReport(report: Report, callback: (Boolean, String?) -> Unit) {
        saveReport(report)
        try {
            ApiService(appContext).sendReport(report, callback)
        } catch (e: Exception) {
            callback(false, "API error: ${e.message}")
        }
    }

    // ─── Singleton ───────────────────────────────────────────────────────────
    companion object {
        @Volatile
        private var INSTANCE: ReportRepository? = null

        fun getInstance(context: Context): ReportRepository {
            return INSTANCE ?: synchronized(this) {
                ReportRepository(context).also { INSTANCE = it }
            }
        }
    }
}
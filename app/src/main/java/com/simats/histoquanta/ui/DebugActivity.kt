package com.simats.histoquanta.ui

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.data.*
import com.simats.histoquanta.network.ApiService
import com.google.gson.Gson

class DebugActivity : AppCompatActivity() {

    private lateinit var tvDebugOutput: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_debug)

        tvDebugOutput = findViewById(R.id.tv_debug_output)

        findViewById<Button>(R.id.btn_test_save).setOnClickListener { testSave() }
        findViewById<Button>(R.id.btn_test_load).setOnClickListener { testLoad() }
        findViewById<Button>(R.id.btn_test_upload).setOnClickListener { testUpload() }
        findViewById<Button>(R.id.btn_check_config).setOnClickListener { checkConfig() }
    }

    private fun log(message: String) {
        Log.d("DebugActivity", message)
        tvDebugOutput.append("$message\n\n")
    }

    private fun checkConfig() {
        tvDebugOutput.text = ""
        log("=== CHECKING CONFIGURATION ===")

        // Check Patient ID
        val patientPrefs = getSharedPreferences("PatientPrefs", MODE_PRIVATE)
        val patientId = patientPrefs.getString("patient_id", null)
        log("Patient ID: ${patientId ?: "❌ NOT SET"}")
        log("Patient Name: ${patientPrefs.getString("patient_name", "❌ NOT SET")}")
        log("Age: ${patientPrefs.getString("Age", "❌ NOT SET")}")
        log("Gender: ${patientPrefs.getString("Gender", "❌ NOT SET")}")

        // Check Doctor ID
        val userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val doctorId = userPrefs.getString("doctor_id", null)
        log("Doctor ID: ${doctorId ?: "❌ NOT SET"}")
        log("Doctor Name: ${userPrefs.getString("doctorName", "❌ NOT SET")}")

        // Check API Config
        log("API URL: ${userPrefs.getString("api_base_url", "❌ NOT SET")}")
        log("Auth Token: ${if (userPrefs.getString("auth_token", null) != null) "✓ Present" else "❌ Missing"}")

        if (patientId == null || doctorId == null) {
            log("\n⚠️ CRITICAL: Patient or Doctor ID missing!")
        }
    }

    private fun testSave() {
        tvDebugOutput.text = ""
        log("=== TESTING LOCAL SAVE ===")

        try {
            val repo = ReportRepository.getInstance(this)

            // Create test ER data
            val testER = ER(
                allredScore = AllredScore(
                    proportionScore = 3,
                    intensityScore = 2,
                    totalScore = 5,
                    result = "Positive"
                )
            )

            val testBreast = Breast(er = testER)
            val testReport = Report(
                patientId = "TEST_123",
                breast = testBreast
            )

            log("Saving test report...")
            log("Data: ${Gson().toJson(testReport)}")

            repo.saveAndUploadReport(testReport) { success, message ->
                runOnUiThread {
                    if (success) {
                        log("✓ Save successful!")
                    } else {
                        log("❌ Save failed: $message")
                    }
                }
            }

        } catch (e: Exception) {
            log("❌ Exception: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun testLoad() {
        tvDebugOutput.text = ""
        log("=== TESTING LOAD ===")

        try {
            val repo = ReportRepository.getInstance(this)
            val report = repo.loadReport()

            if (report == null) {
                log("❌ No report found in SharedPreferences")
            } else {
                log("✓ Report loaded successfully!")
                log("Patient ID: ${report.patientId}")
                log("Breast data: ${Gson().toJson(report.breast)}")
                log("\nFull report:")
                log(Gson().toJson(report))
            }
        } catch (e: Exception) {
            log("❌ Exception: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun testUpload() {
        tvDebugOutput.text = ""
        log("=== TESTING UPLOAD ===")

        try {
            val repo = ReportRepository.getInstance(this)
            val report = repo.loadReport()

            if (report == null) {
                log("❌ No report to upload")
                return
            }

            log("Attempting to upload report...")
            log("Report ID: ${report.patientId}")

            ApiService(this).sendReport(report) { success, message ->
                runOnUiThread {
                    if (success) {
                        log("✓ Upload successful!")
                    } else {
                        log("❌ Upload failed: $message")
                    }
                }
            }

        } catch (e: Exception) {
            log("❌ Exception: ${e.message}")
            log("Stack trace:")
            e.printStackTrace()
        }
    }
}
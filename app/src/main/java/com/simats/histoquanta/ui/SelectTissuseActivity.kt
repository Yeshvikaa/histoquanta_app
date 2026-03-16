package com.simats.histoquanta.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.api.api
import com.simats.histoquanta.ui.GIT.GitMainActivity
import com.simats.histoquanta.ui.HeadNeck.HeadMainActivity
import com.simats.histoquanta.ui.Lungs.LungsherActivity
import com.simats.histoquanta.ui.Thyroid.ThyroidActivity
import com.simats.histoquanta.ui.breast.BreastMainActivity
import com.simats.histoquanta.ui.softtissue.SoftTissueActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class SelectTissuseActivity : BaseActivity() {

    private lateinit var prefs: android.content.SharedPreferences

   
    private val BASE_URL = api.BASE_URL +"check_patient_report.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_tissuse)

        prefs = getSharedPreferences("PatientPrefs", MODE_PRIVATE)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Patient info
        findViewById<TextView>(R.id.patient_id_text).text =
            prefs.getString("patient_id", "Unknown")
        findViewById<TextView>(R.id.patient_name_text).text =
            prefs.getString("patient_name", "Unknown")

        setupClickListeners()
        checkPatientReportFromServer()
    }

    // --------------------------------------------------
    // API CALL (IN THIS FILE)
    // --------------------------------------------------
    private fun checkPatientReportFromServer() {
        val patientId = prefs.getString("patient_id", null) ?: return

        thread {
            try {
                val url = URL("$BASE_URL?patient_id=$patientId")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 5000
                conn.readTimeout = 5000

                val response = conn.inputStream.bufferedReader().readText()
                val json = JSONObject(response)

                val hasReport = json.optBoolean("has_report", false)
                val tissue = json.optString("report_tissue", null)

                Handler(Looper.getMainLooper()).post {
                    prefs.edit()
                        .putBoolean("HAS_REPORT", hasReport)
                        .putString("REPORT_TISSUE", tissue)
                        .apply()

                    if (hasReport) {
                        lockOtherTissues(tissue)
                    }
                }
            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    Toast.makeText(
                        this,
                        "Unable to verify report status. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // --------------------------------------------------
    // CLICK HANDLERS
    // --------------------------------------------------
    private fun setupClickListeners() {

        setupCard(R.id.breast_card, BreastMainActivity::class.java, "BREAST")
        setupCard(R.id.head_neck_card, HeadMainActivity::class.java, "HEAD_NECK")
        setupCard(R.id.Thyroid_card, ThyroidActivity::class.java, "THYROID")
        setupCard(R.id.Lungs_card, LungsherActivity::class.java, "LUNGS")
        setupCard(R.id.soft_tissue_card, SoftTissueActivity::class.java, "SOFT_TISSUE")
        setupCard(R.id.git_card, GitMainActivity::class.java, "GIT")
    }

    private fun setupCard(
        cardId: Int,
        activity: Class<*>,
        tissueName: String
    ) {
        findViewById<LinearLayout>(cardId).setOnClickListener {

            val hasReport = prefs.getBoolean("HAS_REPORT", false)
            val allowedTissue = prefs.getString("REPORT_TISSUE", null)

            if (hasReport && allowedTissue != tissueName) {
                Toast.makeText(
                    this,
                    "Report already exists for $allowedTissue.\nYou cannot add another tissue report.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            startActivity(Intent(this, activity))
        }
    }

    // --------------------------------------------------
    // UI LOCKING
    // --------------------------------------------------
    private fun lockOtherTissues(allowedTissue: String?) {

        fun lock(cardId: Int, tissue: String) {
            if (tissue != allowedTissue) {
                findViewById<LinearLayout>(cardId).apply {
                    alpha = 0.4f
                    isEnabled = true // clickable for Toast
                }
            }
        }

        lock(R.id.breast_card, "BREAST")
        lock(R.id.head_neck_card, "HEAD_NECK")
        lock(R.id.Thyroid_card, "THYROID")
        lock(R.id.Lungs_card, "LUNGS")
        lock(R.id.soft_tissue_card, "SOFT_TISSUE")
        lock(R.id.git_card, "GIT")
    }
}

package com.simats.histoquanta.ui.breast

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.data.*
import com.simats.histoquanta.data.ReportRepository
import com.simats.histoquanta.ui.GuidelineActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class BreastErActivity : BaseActivity() {

    private lateinit var spinnerIntensity: Spinner
    private lateinit var spinnerProportion: Spinner
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvResultValue: TextView
    private lateinit var btnSaveAndHscore: MaterialButton

    private var intensityScore = 0
    private var proportionScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_breast_er)

        spinnerIntensity = findViewById(R.id.spinner_intensity)
        spinnerProportion = findViewById(R.id.spinner_proportion)
        cardResult = findViewById(R.id.card_result)
        tvResultValue = findViewById(R.id.tv_result_value)
        btnSaveAndHscore = findViewById(R.id.btn_br_er_save)

        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "ER")
            }
            startActivity(intent)
        }

        setupSpinners()
        loadExistingValues()
        setupSaveButton()
    }

    private fun setupSpinners() {
        val intensityOptions = listOf("Select Intensity", "Weak (1)", "Moderate (2)", "Strong (3)")
        val proportionOptions = listOf(
            "Select Proportion",
            "0-1% (Score 1)",
            "1-10% (Score 2)",
            "11-35% (Score 3)",
            "36-60% (Score 4)",
            "61-100% (Score 5)"
        )

        spinnerIntensity.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            intensityOptions
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerProportion.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            proportionOptions
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerIntensity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                intensityScore = if (pos == 0) 0 else pos  // position 1 → score 1, etc.
                updateResult()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        spinnerProportion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                proportionScore = if (pos == 0) 0 else pos
                updateResult()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingValues() {
        val repo = ReportRepository.getInstance(this)
        val current = repo.loadReport()
        val existingAllred = current?.breast?.er?.allredScore

        existingAllred?.let { allred ->
            // Spinner position = score value (e.g., intensityScore=2 → position 2)
            // But guard against invalid values
            val intensityPos = allred.intensityScore?.coerceIn(0, 3) ?: 0
            val proportionPos = allred.proportionScore?.coerceIn(0, 5) ?: 0

            spinnerIntensity.setSelection(intensityPos)
            spinnerProportion.setSelection(proportionPos)

            // Trigger result update to show saved state
            updateResult()
        }
    }

    private fun updateResult() {
        if (intensityScore == 0 || proportionScore == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val total = intensityScore + proportionScore
        val resultText = if (total <= 2) "Negative" else "Positive"
        val displayText = "$resultText (Total: $total)"
        val colorRes = if (total <= 2) R.color.red_600 else R.color.green_600

        cardResult.visibility = View.VISIBLE
        tvResultValue.text = displayText
        tvResultValue.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun setupSaveButton() {
        btnSaveAndHscore.setOnClickListener {
            if (intensityScore == 0 || proportionScore == 0) {
                Toast.makeText(this, "Please select both intensity and proportion", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val total = intensityScore + proportionScore
            val result = if (total <= 2) "Negative" else "Positive"

            val repo = ReportRepository.getInstance(this)
            val currentReport = repo.loadReport() ?: Report(patientId = getPatientId() ?: "unknown")
            val currentBreast = currentReport.breast ?: Breast()

            val updatedER = ER(
                allredScore = AllredScore(
                    proportionScore = proportionScore,
                    intensityScore = intensityScore,
                    totalScore = total,
                    result = result  // ✅ NOW SAVED — matches ReportHtmlGenerator
                ),
                // Keep existing HScore (if any); H-score screen will update it separately
                hScore = currentBreast.er?.hScore
            )

            val updatedBreast = currentBreast.copy(er = updatedER)

            // ✅ Call the correct typed method (you’ll need this in ReportRepository)
            repo.updateBreastAndUpload(updatedBreast) { success, message ->
                runOnUiThread {
                    val toastMsg = if (success) {
                        "ER saved & uploaded"
                    } else {
                        "Saved locally. Upload failed: $message"
                    }
                    Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()

                    if (success) {
                        // Proceed to H-score screen
                        try {
                            val intent = Intent(this, BreastERHvalueActivity::class.java)
                            startActivity(intent)
                            finish() // optional: prevent back to this screen
                        } catch (e: Exception) {
                            Toast.makeText(this, "H-score activity not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    // Helper to get patient ID (mirroring ReportRepository logic)
    private fun getPatientId(): String? {
        val prefs = getSharedPreferences("PatientPrefs", MODE_PRIVATE)
        return prefs.getString("patient_id", null)
    }
}
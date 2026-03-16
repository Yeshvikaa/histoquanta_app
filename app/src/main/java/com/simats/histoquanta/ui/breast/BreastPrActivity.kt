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
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton

class BreastPrActivity : BaseActivity() {

    private lateinit var spinnerIntensity: Spinner
    private lateinit var spinnerProportion: Spinner
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvResultValue: TextView
    private lateinit var btnSaveAndHscore: MaterialButton

    private var intensityScore = 0
    private var proportionScore = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_breast_pr)

        spinnerIntensity = findViewById(R.id.spinner_intensity)
        spinnerProportion = findViewById(R.id.spinner_proportion)
        cardResult = findViewById(R.id.card_result)
        tvResultValue = findViewById(R.id.tv_result_value)
        btnSaveAndHscore = findViewById(R.id.btn_br_pr_save)

        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "PR")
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
                intensityScore = if (pos == 0) 0 else pos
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
        val currentBreast = current?.breast

        // Pre-select if existing PR Allred score exists
        currentBreast?.pr?.allredScore?.let { allred ->
            val savedIntensity = allred.intensityScore ?: 0
            val savedProportion = allred.proportionScore ?: 0

            // Guard against invalid spinner positions
            if (savedIntensity in 0..3) spinnerIntensity.setSelection(savedIntensity)
            if (savedProportion in 0..5) spinnerProportion.setSelection(savedProportion)
        }
    }

    private fun updateResult() {
        if (intensityScore == 0 || proportionScore == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val total = intensityScore + proportionScore
        val (text, colorRes) = if (total <= 2) {
            "Negative (Total: $total)" to R.color.red_600
        } else {
            "Positive (Total: $total)" to R.color.green_600
        }

        cardResult.visibility = View.VISIBLE
        tvResultValue.text = text
        tvResultValue.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun setupSaveButton() {
        btnSaveAndHscore.setOnClickListener {
            if (intensityScore == 0 || proportionScore == 0) {
                Toast.makeText(this, "Please select both intensity and proportion", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport()
            val currentBreast = current?.breast ?: Breast()

            val total = intensityScore + proportionScore

            val updatedPR = PR(
                allredScore = AllredScore(
                    proportionScore = proportionScore,
                    intensityScore = intensityScore,
                    totalScore = total
                )
                // HScore left null intentionally; next screen can fill it
            )

            val updatedBreast = currentBreast.copy(pr = updatedPR)

            repo.updateBreastAndUpload(updatedBreast) { success, message ->
                runOnUiThread {
                    if (success) {
                        Toast.makeText(this, "PR saved & uploaded", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Saved locally. Upload failed: $message", Toast.LENGTH_SHORT).show()
                    }

                    // Navigate to H-score screen (BreastPRHvalueActivity)
                    try {
                        val intent = Intent(this, BreastPrHvalueActivity::class.java)
                        startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(this, "Cannot open H-score screen: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

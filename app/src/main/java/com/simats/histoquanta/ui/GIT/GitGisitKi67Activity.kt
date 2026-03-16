package com.simats.histoquanta.ui.GIT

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
import com.google.android.material.button.MaterialButton

class GitGisitKi67Activity : BaseActivity() {

    private lateinit var spinnerKi67: Spinner
    private lateinit var cardResult: androidx.cardview.widget.CardView
    private lateinit var tvResult: TextView
    private lateinit var btnSave: MaterialButton

    // Same ranges as breast (adjust if GIT uses different)
    private val ranges = listOf(
        "Select range",
        "0–5%", "6–10%", "11–15%", "16–20%",
        "21–30%", "31–40%", "41–50%", "51–60%",
        "61–70%", "71–80%", "81–90%", "91–100%"
    )

    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_gisit_ki67) // 👈 match your XML filename

        // Bind views
        spinnerKi67 = findViewById(R.id.spinner_ki67)
        cardResult = findViewById(R.id.card_result)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)

        setupSpinner()
        loadExistingKi67()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ranges)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKi67.adapter = adapter

        spinnerKi67.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIndex = position
                updateResultDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingKi67() {
        val repo = ReportRepository.getInstance(this)
        val ki67 = repo.loadReport()?.git?.gist?.ki67

        if (ki67 != null && ki67.range != null) {
            val index = ranges.indexOfFirst { it == ki67.range }
            if (index > 0) {
                spinnerKi67.setSelection(index)
            }
        }
    }

    private fun updateResultDisplay() {
        if (selectedIndex == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val range = ranges[selectedIndex]
        val (resultText, colorResId) = getInference(range)

        cardResult.visibility = View.VISIBLE
        tvResult.text = resultText
        tvResult.setTextColor(ContextCompat.getColor(this, colorResId))
    }

    private fun getInference(range: String): Pair<String, Int> {
        return try {
            val lower = range.substringBefore("–").trim().replace("%", "").toInt()
            when {
                lower < 10 -> "Low proliferative index" to R.color.green_600
                lower <= 30 -> "Intermediate proliferative index" to R.color.orange_600
                else -> "High proliferative index" to R.color.red_600
            }
        } catch (e: Exception) {
            "Unknown" to R.color.gray_600
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            if (selectedIndex == 0) {
                Toast.makeText(this, "Please select a Ki67 range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val range = ranges[selectedIndex]
            val (resultText, _) = getInference(range)

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Build updated GIT → GIST → ki67
            val currentGit = current.git ?: GIT()
            val currentGist = currentGit.gist ?: GIST()

            val updatedGist = currentGist.copy(
                ki67 = Ki67(range = range, result = resultText)
            )

            val updatedGit = currentGit.copy(gist = updatedGist)

            // ✅ Use typed update method (must exist in ReportRepository)
            repo.updateGitAndUpload(updatedGit) { success, message ->
                runOnUiThread {
                    val toastMsg = if (success) {
                        "GIST Ki67 saved & uploaded"
                    } else {
                        "Saved locally. Upload failed: $message"
                    }
                    Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()

                    // Navigate back (e.g., to GIT main screen)
                    finish()
                }
            }
        }
    }
}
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

class GitGisitKitActivity : BaseActivity() {

    private lateinit var spinnerKit: Spinner
    private lateinit var cardResult: androidx.cardview.widget.CardView
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // Clinical staining patterns (adjust wording if needed)
    private val patterns = listOf(
        "Select pattern",
        "Diffuse strong cytoplasmic positivity",
        "Focal weak/moderate staining",
        "No per-tumoral staining",
        "Membranous pattern (rare)"
    )

    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_gisit_kit) // 👈 match your XML filename

        // Bind views
        spinnerKit = findViewById(R.id.spinner_kit)
        cardResult = findViewById(R.id.card_result)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)

        setupSpinner()
        loadExistingKit()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, patterns)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKit.adapter = adapter

        spinnerKit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIndex = position
                updateResultDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingKit() {
        val repo = ReportRepository.getInstance(this)
        val kit = repo.loadReport()?.git?.gist?.kit

        if (kit != null && kit.stainingPattern != null) {
            val index = patterns.indexOfFirst { it == kit.stainingPattern }
            if (index > 0) {
                spinnerKit.setSelection(index)
            }
        }
    }

    private fun updateResultDisplay() {
        if (selectedIndex == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val pattern = patterns[selectedIndex]
        val (resultText, colorRes) = getResultForPattern(pattern)

        cardResult.visibility = View.VISIBLE
        tvResult.text = resultText
        tvResult.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun getResultForPattern(pattern: String): Pair<String, Int> {
        return when (pattern) {
            "Diffuse strong cytoplasmic positivity" ->
                "KIT positive — supports GIST diagnosis & eligibility for imatinib therapy." to R.color.green_600

            "Focal weak/moderate staining" ->
                "Weak/focal KIT — consider molecular testing (PDGFRA, SDH) for confirmation." to R.color.orange_600

            "No per-tumoral staining" ->
                "KIT negative — high suspicion for SDH-deficient or wild-type GIST. Recommend genetic workup." to R.color.red_600

            "Membranous pattern (rare)" ->
                "Atypical membranous staining — may indicate non-GIST tumor (e.g., melanoma). Correlate clinically." to R.color.purple_600

            else ->
                "Interpretation pending." to R.color.gray_600
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            if (selectedIndex == 0) {
                Toast.makeText(this, "Please select a KIT staining pattern", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val stainingPattern = patterns[selectedIndex]
            val (resultText, _) = getResultForPattern(stainingPattern)

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Build updated GIT → GIST → kit
            val currentGit = current.git ?: GIT()
            val currentGist = currentGit.gist ?: GIST()

            val updatedKit = Kit(
                stainingPattern = stainingPattern,
                result = resultText
            )

            val updatedGist = currentGist.copy(kit = updatedKit)
            val updatedGit = currentGit.copy(gist = updatedGist)

            // ✅ Requires `updateGitAndUpload()` in ReportRepository
            repo.updateGitAndUpload(updatedGit) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "KIT staining saved & uploaded"
                    } else {
                        "Saved locally. Upload failed: $message"
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                    if (success) finish()
                }
            }
        }
    }
}
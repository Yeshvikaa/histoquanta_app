package com.simats.histoquanta.ui.GIT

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

class GitHer2SActivity : BaseActivity() {

    private lateinit var spinnerHer2: Spinner
    private lateinit var cardResult: androidx.cardview.widget.CardView
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // HER2 staining intensities (surgical protocol — same as biopsy)
    private val intensities = listOf(
        "Select intensity",
        "0 — No staining",
        "1+ — Incomplete/faint membrane staining",
        "2+ — Weak/moderate complete membrane staining in ≥10% cells",
        "3+ — Strong complete membrane staining in ≥10% cells"
    )

    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_her2_s) // 👈 match your XML filename

        // Bind views
        spinnerHer2 = findViewById(R.id.spinner_her2)
        cardResult = findViewById(R.id.card_result)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)
        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "HER2_SURGICAL")
            }
            startActivity(intent)
        }

        setupSpinner()
        loadExistingHer2()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, intensities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerHer2.adapter = adapter

        spinnerHer2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIndex = position
                updateResultDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingHer2() {
        val repo = ReportRepository.getInstance(this)
        val her2 = repo.loadReport()?.git?.adenocarcinoma?.her2Surgical  // ✅ Surgical, not Biopsy

        if (her2 != null && her2.staining != null) {
            // Try to match by score (e.g., "3+") for robustness
            val index = intensities.indexOfFirst {
                val score = her2.staining!!.substringBefore(" —").trim()
                it.contains(score)
            }
            if (index > 0) {
                spinnerHer2.setSelection(index)
            }
        }
    }

    private fun updateResultDisplay() {
        if (selectedIndex == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val staining = intensities[selectedIndex]
        val (resultText, colorRes) = getResultForStaining(staining)

        cardResult.visibility = View.VISIBLE
        tvResult.text = resultText
        tvResult.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun getResultForStaining(staining: String): Pair<String, Int> {
        return when {
            staining.contains("3+") ->
                "HER2 positive — Eligible for anti-HER2 therapy (e.g., trastuzumab)." to R.color.green_600

            staining.contains("2+") ->
                "HER2 equivocal — ISH (FISH/SISH) testing required for amplification status." to R.color.orange_600

            staining.contains("1+") || staining.contains("0") ->
                "HER2 negative — Not eligible for anti-HER2 therapy." to R.color.red_600

            else ->
                "Interpretation pending." to R.color.gray_600
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            if (selectedIndex == 0) {
                Toast.makeText(this, "Please select HER2 staining intensity", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val staining = intensities[selectedIndex]
            val (resultText, _) = getResultForStaining(staining)

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Build updated GIT → Adenocarcinoma → her2Surgical (not Biopsy)
            val currentGit = current.git ?: GIT()
            val currentAdeno = currentGit.adenocarcinoma ?: Adenocarcinoma()

            val updatedHer2 = HER2(
                staining = staining,
                result = resultText
            )

            val updatedAdeno = currentAdeno.copy(her2Surgical = updatedHer2)  // ✅ Surgical
            val updatedGit = currentGit.copy(adenocarcinoma = updatedAdeno)

            // ✅ Requires updateGitAndUpload() in ReportRepository
            repo.updateGitAndUpload(updatedGit) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "HER2 (Surgical) saved & uploaded"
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
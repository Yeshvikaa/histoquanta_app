package com.simats.histoquanta.ui.Lungs

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.data.Lungs
import com.simats.histoquanta.data.ReportRepository

class LungsherActivity : BaseActivity() {

    private lateinit var spinnerHer2: Spinner
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // HER2 in lung follows gastric (not breast) guidelines — no 3+/2+/1+ in routine practice
    // Instead: binary (positive/negative) or use CAP gastric criteria
    private val options = arrayOf(
        "Select result",
        "Positive (3+ by gastric criteria)",
        "Equivocal (2+ by gastric criteria)",
        "Negative (0/1+ by gastric criteria)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_lungsher) // 👈 keep your layout

        // Bind views
        spinnerHer2 = findViewById(R.id.spinner_her2)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)

        setupSpinner()
        loadExistingLungs()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerHer2.adapter = adapter

        spinnerHer2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                updateResultText(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                tvResult.text = "Select HER2 result..."
            }
        }
    }

    private fun loadExistingLungs() {
        val repo = ReportRepository.getInstance(this)
        val Lungs = repo.loadReport()?.Lungs

        if (Lungs != null && Lungs.staining != null) {
            val index = options.indexOfFirst { Lungs.staining!!.contains(it.split(" (").first()) }
            if (index > 0) {
                spinnerHer2.setSelection(index)
                updateResultText(index)
            }
        }
    }

    private fun updateResultText(position: Int) {
        if (position == 0) {
            tvResult.text = "Select HER2 result..."
            return
        }

        val selected = options[position]
        tvResult.text = when (selected) {
            "Positive (3+ by gastric criteria)" ->
                "Strong basolateral/lateral membrane staining in ≥10% of tumor cells.\n" +
                        "Interpretation: HER2 positive — consider trastuzumab deruxtecan (T-DXd) for metastatic disease."

            "Equivocal (2+ by gastric criteria)" ->
                "Weak/moderate basolateral staining in ≥10% of cells.\n" +
                        "Interpretation: Equivocal — NGS or ISH recommended for confirmation."

            "Negative (0/1+ by gastric criteria)" ->
                "No staining or faint/basal staining in <10% of cells.\n" +
                        "Interpretation: HER2 negative — proceed with standard EGFR/ALK/ROS1 testing."

            else -> "Select an option"
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val position = spinnerHer2.selectedItemPosition
            if (position <= 0) {
                Toast.makeText(this, "Please select HER2 result", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val staining = options[position]
            val result = when (staining) {
                "Positive (3+ by gastric criteria)" ->
                    "HER2 positive — Eligible for HER2-targeted therapy (e.g., T-DXd)"
                "Equivocal (2+ by gastric criteria)" ->
                    "HER2 equivocal — Molecular confirmation recommended"
                "Negative (0/1+ by gastric criteria)" ->
                    "HER2 negative — Focus on other drivers (EGFR/ALK/ROS1/PD-L1)"
                else -> "Unknown"
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Save to Lungs (flat structure)
            val updatedLungs = Lungs(staining = staining, result = result)

            // ✅ Requires updateLungsAndUpload() in ReportRepository
            repo.updateLungsAndUpload(updatedLungs) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "Lung HER2 saved & uploaded"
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
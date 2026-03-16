package com.simats.histoquanta.ui.HeadNeck

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.data.*
import com.simats.histoquanta.data.ReportRepository

class HeadHer2Activity : BaseActivity() {

    private lateinit var spinnerHer2: Spinner
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // Options matching your XML design
    private val options = arrayOf(
        "3+ positive",
        "2+ equivocal",
        "1+ negative",
        "0 negative"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_head_her2)

        // Bind views
        spinnerHer2 = findViewById(R.id.spinner_her2)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)

        setupSpinner()
        loadExistingHer2()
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
                tvResult.text = "Select Her2 intensity..."
            }
        }
    }

    private fun loadExistingHer2() {
        val repo = ReportRepository.getInstance(this)
        val her2 = repo.loadReport()?.HeadNeck?.her2

        if (her2 != null && her2.staining != null) {
            val index = options.indexOfFirst { it == her2.staining }
            if (index >= 0) {
                spinnerHer2.setSelection(index)
                updateResultText(index)
            }
        }
    }

    private fun updateResultText(position: Int) {
        val selected = options[position]
        tvResult.text = when (selected) {
            "3+ positive" ->
                "Strong complete membrane staining in >10% of tumor cells.\n" +
                        "HER2 amplified — consider targeted therapy (e.g., trastuzumab + chemo)."

            "2+ equivocal" ->
                "Moderate incomplete membrane staining.\n" +
                        "Requires FISH/CISH confirmation for HER2 amplification status."

            "1+ negative" ->
                "Weak incomplete membrane staining.\n" +
                        "HER2 negative — no targeted therapy indicated."

            "0 negative" ->
                "No staining observed.\n" +
                        "HER2 negative — standard chemotherapy preferred."

            else -> "Select an option"
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val position = spinnerHer2.selectedItemPosition
            if (position < 0) {
                Toast.makeText(this, "Please select HER2 status", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val staining = options[position]
            val result = when (staining) {
                "3+ positive" -> "HER2 positive — Eligible for anti-HER2 therapy"
                "2+ equivocal" -> "HER2 equivocal — ISH testing required"
                "1+ negative", "0 negative" -> "HER2 negative — Not eligible for anti-HER2 therapy"
                else -> "Unknown"
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Build updated HeadNeck → her2
            val currentHeadNeck = current.HeadNeck ?: HeadNeck()
            val updatedHer2 = HER2(staining = staining, result = result)
            val updatedHeadNeck = currentHeadNeck.copy(her2 = updatedHer2)

            // ✅ Requires updateHeadNeckAndUpload() in ReportRepository
            repo.updateHeadNeckAndUpload(updatedHeadNeck) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "Head & Neck HER2 saved & uploaded"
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
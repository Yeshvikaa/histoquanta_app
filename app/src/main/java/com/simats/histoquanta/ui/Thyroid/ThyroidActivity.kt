package com.simats.histoquanta.ui.Thyroid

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

class ThyroidActivity : BaseActivity() {

    private lateinit var spinnerKi67: Spinner
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // Ki67 ranges for Thyroid (per WHO/CAP guidelines)
    private val options = arrayOf(
        "Select range",
        "<3%",
        "≥3% to <5%",
        "≥5%"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_thyroid)

        // Bind views
        spinnerKi67 = findViewById(R.id.spinner_ki67)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)

        setupSpinner()
        loadExistingKi67()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKi67.adapter = adapter

        spinnerKi67.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                updateResultText(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingKi67() {
        val repo = ReportRepository.getInstance(this)
        val ki67 = repo.loadReport()?.Thyroid?.ki67

        if (ki67 != null && ki67.range != null) {
            // Match flexible (e.g., "≥3% to <5%" vs ">=3-<5%")
            val normalized = ki67.range!!
                .replace(">=", "≥")
                .replace("-", " to ")
            val index = options.indexOfFirst { it.contains(normalized.take(2)) || normalized.contains(it.take(2)) }
            if (index > 0) {
                spinnerKi67.setSelection(index)
                updateResultText(index)
            }
        }
    }

    private fun updateResultText(position: Int) {
        if (position == 0) return

        val selected = options[position]
        tvResult.text = when (selected) {
            "<3%" ->
                "Low proliferative activity.\nBenign or indolent behavior likely (e.g., classic PTC, NIFTP)."

            "≥3% to <5%" ->
                "Mild-moderate proliferation.\nCorrelate with histomorphology (e.g., follicular variant PTC)."

            "≥5%" ->
                "High proliferative index.\n\nSuggestive of:\n" +
                        "• Hobnail/micropapillary variant PTC\n" +
                        "• Follicular Thyroid carcinoma\n\n" +
                        "⚠️ If >10%, strongly consider:\n" +
                        "• Poorly differentiated Thyroid carcinoma\n" +
                        "• Anaplastic Thyroid carcinoma"

            else -> "Awaiting selection..."
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val position = spinnerKi67.selectedItemPosition
            if (position <= 0) {
                Toast.makeText(this, "Please select Ki67 range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val range = options[position]
            val result = when (range) {
                "<3%" -> "Low proliferative index — indolent behavior"
                "≥3% to <5%" -> "Intermediate proliferative index"
                "≥5%" -> "High proliferative index — aggressive variant suspected"
                else -> "Unknown"
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Build updated Thyroid → ki67
            val currentThyroid = current.Thyroid ?: Thyroid()
            val updatedKi67 = Ki67(range = range, result = result)
            val updatedThyroid = currentThyroid.copy(ki67 = updatedKi67)

            // ✅ Requires updateThyroidAndUpload() in ReportRepository
            repo.updateThyroidAndUpload(updatedThyroid) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "Thyroid Ki67 saved & uploaded"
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
package com.simats.histoquanta.ui.softtissue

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

class SoftTissueActivity : BaseActivity() {

    private lateinit var spinnerKi67: Spinner
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // Ki67 ranges for soft tissue sarcoma grading (FNCLCC system)
    private val options = arrayOf(
        "Select range",
        "0 to 9%",
        "10–29%",
        ">30%"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_soft_tissue)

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

            override fun onNothingSelected(parent: AdapterView<*>) {
                tvResult.text = "Select a Ki67 range..."
            }
        }
    }

    private fun loadExistingKi67() {
        val repo = ReportRepository.getInstance(this)
        val ki67 = repo.loadReport()?.softTissue?.ki67

        if (ki67 != null && ki67.range != null) {
            val index = options.indexOfFirst { ki67.range == it || it.contains(ki67.range!!) }
            if (index > 0) {
                spinnerKi67.setSelection(index)
                updateResultText(index)
            }
        }
    }

    private fun updateResultText(position: Int) {
        if (position == 0) {
            tvResult.text = "Select a Ki67 range..."
            return
        }

        val selected = options[position]
        tvResult.text = when (selected) {
            "0 to 9%" ->
                "Grade 1\nLow proliferative activity.\nFavorable prognosis — wide excision often curative."

            "10–29%" ->
                "Grade 2\nModerate proliferation.\nIntermediate risk — consider adjuvant RT in high-risk cases."

            ">30%" ->
                "Grade 3\nHigh proliferative index.\nAggressive behavior — urgent multidisciplinary review; neoadjuvant therapy often indicated."

            else -> "Select an option"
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
                "0 to 9%" -> "Low grade (Grade 1)"
                "10–29%" -> "Intermediate grade (Grade 2)"
                ">30%" -> "High grade (Grade 3)"
                else -> "Unknown"
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Build updated SoftTissue → ki67
            val currentSoftTissue = current.softTissue ?: SoftTissue()
            val updatedKi67 = Ki67(range = range, result = result)
            val updatedSoftTissue = currentSoftTissue.copy(ki67 = updatedKi67)

            // ✅ Requires updateSoftTissueAndUpload() in ReportRepository
            repo.updateSoftTissueAndUpload(updatedSoftTissue) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "Soft Tissue Ki67 saved & uploaded"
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
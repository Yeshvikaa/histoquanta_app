package com.simats.histoquanta.ui.HeadNeck

import android.content.Intent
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
import com.simats.histoquanta.ui.GuidelineActivity

class HeadP16Activity : BaseActivity() {

    private lateinit var spinnerP16: Spinner
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // p16 is binary: only positive/negative (no gradations)
    private val options = arrayOf(
        "Select result",
        "Positive (nuclear & cytoplasmic)",
        "Negative (no staining / weak focal)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_head_p16) // 👈 Use dedicated layout

        // Bind views (IDs should match your p16 layout)
        spinnerP16 = findViewById(R.id.spinner_ki67)      // ← NOT spinner_her2
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)
        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "P16")
            }
            startActivity(intent)
        }

        setupSpinner()
        loadExistingP16()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerP16.adapter = adapter

        spinnerP16.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                updateResultText(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                tvResult.text = "Select p16 result..."
            }
        }
    }

    private fun loadExistingP16() {
        val repo = ReportRepository.getInstance(this)
        val p16 = repo.loadReport()?.HeadNeck?.p16

        if (p16 != null && p16.range != null) {
            // Match by substring (e.g., "Positive" in "Positive (nuclear...)")
            val index = options.indexOfFirst { p16.range!!.contains(it.split(" (").first()) }
            if (index > 0) {
                spinnerP16.setSelection(index)
                updateResultText(index)
            }
        }
    }

    private fun updateResultText(position: Int) {
        if (position == 0) {
            tvResult.text = "Select p16 result..."
            return
        }

        val selected = options[position]
        tvResult.text = when (selected) {
            "Positive (nuclear & cytoplasmic)" ->
                "Diffuse strong nuclear and cytoplasmic staining in ≥70% of tumor cells.\n" +
                        "Interpretation: HPV-associated oropharyngeal carcinoma — favorable prognosis."

            "Negative (no staining / weak focal)" ->
                "Absent or weak/focal staining (<70% of cells).\n" +
                        "Interpretation: Non-HPV-associated carcinoma — standard risk stratification."

            else -> "Select an option"
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            val position = spinnerP16.selectedItemPosition
            if (position <= 0) {
                Toast.makeText(this, "Please select p16 result", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val range = options[position]
            val result = when (range) {
                "Positive (nuclear & cytoplasmic)" -> "p16 positive — HPV-associated"
                "Negative (no staining / weak focal)" -> "p16 negative — Non-HPV-associated"
                else -> "Unknown"
            }

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Save to HeadNeck → p16 (Ki67 model reused for p16)
            val currentHeadNeck = current.HeadNeck ?: HeadNeck()
            val updatedP16 = Ki67(range = range, result = result)  // 👈 Ki67 reused for p16
            val updatedHeadNeck = currentHeadNeck.copy(p16 = updatedP16)

            // ✅ Requires updateHeadNeckAndUpload() in ReportRepository
            repo.updateHeadNeckAndUpload(updatedHeadNeck) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "Head & Neck p16 saved & uploaded"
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
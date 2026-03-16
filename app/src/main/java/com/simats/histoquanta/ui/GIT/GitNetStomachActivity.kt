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

class GitNetStomachActivity : BaseActivity() {

    private lateinit var spinnerGrade: Spinner
    private lateinit var cardResult: androidx.cardview.widget.CardView
    private lateinit var tvResult: TextView
    private lateinit var btnSave: androidx.appcompat.widget.AppCompatButton

    // WHO 2019 Ki67 ranges for gastric NET (stomach-specific)
    private val ranges = listOf(
        "Select Ki67 range",
        "0–2%",      // G1
        "3–20%",     // G2
        "21–55%",    // G3 well-diff
        ">55%"       // G3 poorly-diff (NEC)
    )

    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_net_stomach) // 👈 match your XML filename

        // Bind views
        spinnerGrade = findViewById(R.id.spinner_grade)
        cardResult = findViewById(R.id.card_result)
        tvResult = findViewById(R.id.tv_result)
        btnSave = findViewById(R.id.btn_save)
        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "TUMOR_TYPES")
            }
            startActivity(intent)
        }

        setupSpinner()
        loadExistingNet()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ranges)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGrade.adapter = adapter

        spinnerGrade.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIndex = position
                updateResultDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingNet() {
        val repo = ReportRepository.getInstance(this)
        val net = repo.loadReport()?.git?.net

        if (net != null && net.range != null) {
            // Try exact match first, then fallback to contains
            val index = ranges.indexOf(net.range)
                .takeIf { it > 0 }
                ?: ranges.indexOfFirst { net.range!!.contains(it.replace("–", "-")) } // handle en-dash vs hyphen

            if (index > 0) {
                spinnerGrade.setSelection(index)
            }
        }
    }

    private fun updateResultDisplay() {
        if (selectedIndex == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val range = ranges[selectedIndex]
        val (resultText, colorRes) = getGradeForResult(range)

        cardResult.visibility = View.VISIBLE
        tvResult.text = resultText
        tvResult.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun getGradeForResult(range: String): Pair<String, Int> {
        return when {
            range == "0–2%" ->
                "Well-differentiated neuroendocrine tumor — Grade 1 (G1)" to R.color.green_600

            range == "3–20%" ->
                "Well-differentiated neuroendocrine tumor — Grade 2 (G2)" to R.color.orange_600

            range == "21–55%" ->
                "Well-differentiated neuroendocrine tumor — Grade 3 (G3)" to R.color.red_600

            range == ">55%" ->
                "Poorly-differentiated neuroendocrine carcinoma (NEC) — High grade" to R.color.purple_600

            else ->
                "Interpretation pending." to R.color.gray_600
        }
    }

    private fun setupSaveButton() {
        btnSave.setOnClickListener {
            if (selectedIndex == 0) {
                Toast.makeText(this, "Please select Ki67 range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val range = ranges[selectedIndex]
            val (resultText, _) = getGradeForResult(range)

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Build updated GIT → net
            val currentGit = current.git ?: GIT()
            val updatedNet = NET(range = range, result = resultText)
            val updatedGit = currentGit.copy(net = updatedNet)

            // ✅ Requires updateGitAndUpload() in ReportRepository
            repo.updateGitAndUpload(updatedGit) { success, message ->
                runOnUiThread {
                    val msg = if (success) {
                        "NET (Stomach) saved & uploaded"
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
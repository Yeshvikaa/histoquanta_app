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
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class BreastKi67Activity : BaseActivity() {

    private lateinit var spinner: Spinner
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvResultValue: TextView
    private lateinit var btnSaveAndRedirect: MaterialButton

    // Add placeholder at index 0
    private val ranges = listOf(
        "Select range",
        "0–5%", "6–10%", "11–15%", "16–20%",
        "21–30%", "31–40%", "41–50%", "51–60%",
        "61–70%", "71–80%", "81–90%", "91–100%"
    )

    private var selectedIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_breast_ki67)

        spinner = findViewById(R.id.spinner_ki67_range)
        cardResult = findViewById(R.id.card_result)
        tvResultValue = findViewById(R.id.tv_result_value)
        btnSaveAndRedirect = findViewById(R.id.btn_save_and_redirect)

        setupSpinner()
        loadExistingKi67()
        setupSaveButton()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ranges)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedIndex = position
                updateResultDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun loadExistingKi67() {
        val repo = ReportRepository.getInstance(this)
        val ki67 = repo.loadReport()?.breast?.ki67

        if (ki67 != null && ki67.range != null) {
            // Try to find matching range in list
            val index = ranges.indexOfFirst { it == ki67.range }
            if (index > 0) { // >0 means valid selection (not placeholder)
                spinner.setSelection(index)
                // Result display will auto-update via listener
            }
        }
    }

    private fun updateResultDisplay() {
        if (selectedIndex == 0) {
            cardResult.visibility = View.GONE
            return
        }

        val range = ranges[selectedIndex]
        val (resultText, colorRes) = getInference(range)
        cardResult.visibility = View.VISIBLE
        tvResultValue.text = resultText
        tvResultValue.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun getInference(range: String): Pair<String, Int> {
        return try {
            val lower = range.substringBefore("–").trim().replace("%", "").toInt()
            when {
                lower < 10 -> "Low" to R.color.green_600
                lower <= 30 -> "Intermediate" to R.color.orange_600
                else -> "High" to R.color.red_600
            }
        } catch (e: Exception) {
            "Unknown" to R.color.gray_600
        }
    }

    private fun setupSaveButton() {
        btnSaveAndRedirect.setOnClickListener {
            if (selectedIndex == 0) {
                Toast.makeText(this, "Please select a Ki67 range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val range = ranges[selectedIndex]
            val (result, _) = getInference(range)

            val repo = ReportRepository.getInstance(this)
            val current = repo.loadReport() ?: run {
                Toast.makeText(this, "No report found. Start from patient selection.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentBreast = current.breast ?: Breast()
            val updatedKi67 = Ki67(
                range = range,
                result = result
            )
            val updatedBreast = currentBreast.copy(ki67 = updatedKi67)

            repo.updateBreastAndUpload(updatedBreast) { success, message ->
                runOnUiThread {
                    val toastMsg = if (success) {
                        "Ki67 saved & uploaded"
                    } else {
                        "Saved locally. Upload failed: $message"
                    }
                    Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()

                    // Navigate back to Breast main screen
                    val intent = Intent(this, BreastMainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}
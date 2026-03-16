package com.simats.histoquanta.ui.breast

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.data.Breast
import com.simats.histoquanta.data.ER
import com.simats.histoquanta.data.HScore
import com.simats.histoquanta.data.ReportRepository
import com.google.android.material.textfield.TextInputEditText

class BreastERHvalueActivity : BaseActivity() {

    private lateinit var etWeakPercent: TextInputEditText
    private lateinit var etModeratePercent: TextInputEditText
    private lateinit var etStrongPercent: TextInputEditText
    private lateinit var tvWeakScore: TextView
    private lateinit var tvModerateScore: TextView
    private lateinit var tvStrongScore: TextView
    private lateinit var tvTotalScore: TextView
    private lateinit var btnSaveAndRedirect: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_breast_er_hvalue)

        // Bind UI elements
        etWeakPercent = findViewById(R.id.et_weak_percent)
        etModeratePercent = findViewById(R.id.et_moderate_percent)
        etStrongPercent = findViewById(R.id.et_strong_percent)
        tvWeakScore = findViewById(R.id.tv_weak_score)
        tvModerateScore = findViewById(R.id.tv_moderate_score)
        tvStrongScore = findViewById(R.id.tv_strong_score)
        tvTotalScore = findViewById(R.id.tv_total_score)
        btnSaveAndRedirect = findViewById(R.id.btn_back_to_allred)

        // TextWatcher to update scores dynamically
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calculateScores()
            }
        }

        etWeakPercent.addTextChangedListener(textWatcher)
        etModeratePercent.addTextChangedListener(textWatcher)
        etStrongPercent.addTextChangedListener(textWatcher)

        // Button: save H-score and redirect
        btnSaveAndRedirect.setOnClickListener {
            val weakPercent = parseDouble(etWeakPercent.text.toString(), 0.0)
            val moderatePercent = parseDouble(etModeratePercent.text.toString(), 0.0)
            val strongPercent = parseDouble(etStrongPercent.text.toString(), 0.0)

            val weakScore = 1.0 * weakPercent
            val moderateScore = 2.0 * moderatePercent
            val strongScore = 3.0 * strongPercent
            val totalScore = (weakScore + moderateScore + strongScore).toInt()

            // Save H-score as HScore object
            val repo = ReportRepository.getInstance(this)
            val report = repo.loadReport()
            val breast = report?.breast ?: Breast()
            val updatedER = breast.er?.copy(hScore = HScore(totalScore)) ?: ER(hScore = HScore(totalScore))
            val updatedBreast = breast.copy(er = updatedER)

            repo.updateBreastAndUpload(updatedBreast) { success, message ->
                runOnUiThread {
                    if (!success) {
                        android.widget.Toast.makeText(
                            this,
                            "Saved locally. Upload failed: $message",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                    // Redirect after saving
                    val intent = Intent(this, BreastMainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun calculateScores() {
        val weakPercent = parseDouble(etWeakPercent.text.toString(), 0.0)
        val moderatePercent = parseDouble(etModeratePercent.text.toString(), 0.0)
        val strongPercent = parseDouble(etStrongPercent.text.toString(), 0.0)

        val weakScore = 1.0 * weakPercent
        val moderateScore = 2.0 * moderatePercent
        val strongScore = 3.0 * strongPercent

        tvWeakScore.text = weakScore.toInt().toString()
        tvModerateScore.text = moderateScore.toInt().toString()
        tvStrongScore.text = strongScore.toInt().toString()

        val totalScore = weakScore + moderateScore + strongScore
        val roundedTotal = totalScore.toInt()
        tvTotalScore.text = roundedTotal.toString()

        val colorRes = when {
            roundedTotal < 10 -> R.color.red_600
            roundedTotal <= 100 -> R.color.yellow_600
            else -> R.color.green_600
        }
        tvTotalScore.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun parseDouble(input: String, defaultValue: Double): Double {
        return try {
            input.toDouble()
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }
}


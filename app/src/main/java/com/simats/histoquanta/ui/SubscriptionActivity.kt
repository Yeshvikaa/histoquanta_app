package com.simats.histoquanta.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.R

class SubscriptionActivity : AppCompatActivity() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var btnSubscribe: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subscription)

        radioGroup = findViewById(R.id.radioGroupPlans)
        btnSubscribe = findViewById(R.id.btnSubscribe)

        btnSubscribe.setOnClickListener {

            val selectedId = radioGroup.checkedRadioButtonId

            if (selectedId == -1) {
                Toast.makeText(
                    this,
                    "Please select a plan",
                    Toast.LENGTH_SHORT
                ).show()
            } else {

                val selectedRadio = findViewById<RadioButton>(selectedId)
                val selectedPlan = selectedRadio.text.toString()

                Toast.makeText(
                    this,
                    "Selected: $selectedPlan",
                    Toast.LENGTH_SHORT
                ).show()

                // Go to Login Page
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)

                finish() // close this activity
            }
        }
    }
}

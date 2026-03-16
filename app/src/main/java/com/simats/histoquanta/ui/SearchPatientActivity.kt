package com.simats.histoquanta.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import com.simats.histoquanta.api.api
import android.widget.EditText
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.R
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import com.simats.histoquanta.BaseActivity

class SearchPatientActivity : BaseActivity() {

    private lateinit var etSearchId: EditText
    private lateinit var btnSearch: Button
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_search_patient)

        // Apply insets if main layout exists
        val mainView = findViewById<View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        etSearchId = findViewById(R.id.et_search_id)
        btnSearch = findViewById(R.id.btn_search)

        btnSearch.setOnClickListener {
            val patientId = etSearchId.text.toString().trim()

            if (patientId.isEmpty()) {
                Toast.makeText(this, "Please enter an ID number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            searchPatient(patientId)
        }
    }

    private fun searchPatient(patientId: String) {
        val requestBody = FormBody.Builder()
            .add("id_number", patientId)
            .build()

        val request = Request.Builder()
            .url(api.BASE_URL+"search_patient.php?id="+patientId) // Adjust your PHP file path
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@SearchPatientActivity, "❌ Network error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!response.isSuccessful) {
                        runOnUiThread {
                            Toast.makeText(this@SearchPatientActivity, "⚠️ Server error: ${response.code}", Toast.LENGTH_LONG).show()
                        }
                        return
                    }

                    val body = response.body?.string()
                    try {
                        val json = JSONObject(body ?: "")
                        val status = json.optBoolean("status", false)
                        val message = json.optString("message", "Unknown response")
                        val dataObject = json.optJSONObject("data")


                        runOnUiThread {
                            if (status) {
                                val name = dataObject?.optString("name", "")
                                val id = dataObject?.optString("id_number", patientId)

                                // 🔹 Save to SharedPreferences
                                val prefs = getSharedPreferences("PatientPrefs", MODE_PRIVATE)
                                with(prefs.edit()) {
                                    putString("patient_id", id)
                                    putString("patient_name", name)
                                    putString("Age", dataObject?.optString("Age", ""))
                                    putString("Gender", dataObject?.optString("gender", ""))
                                    apply()
                                }

                                Toast.makeText(this@SearchPatientActivity, "✅ Patient found!", Toast.LENGTH_SHORT).show()

                                // 🔹 Redirect to Dashboard
                                val intent = Intent(this@SearchPatientActivity, SelectTissuseActivity::class.java)
                                startActivity(intent)
                                finish()

                            } else {
                                Toast.makeText(this@SearchPatientActivity, "⚠️ $message", Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            Toast.makeText(this@SearchPatientActivity, "⚠️ Invalid response format", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        })
    }
}

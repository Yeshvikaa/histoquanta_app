package com.simats.histoquanta.ui

import android.os.Bundle
import com.simats.histoquanta.R
import java.io.IOException
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import okhttp3.*
import android.content.Intent
import android.util.Log
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.api.api
import org.json.JSONObject

class AddPatientActivity : BaseActivity() {

    private lateinit var etName: EditText
    private lateinit var searchTxt: TextView
    private lateinit var etAge: EditText
    private lateinit var actvGender: AutoCompleteTextView
    private lateinit var btnSubmit: Button

    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_patient)

        searchTxt = findViewById(R.id.tv_search_patient)
        etName = findViewById(R.id.et_patient_name)
        etAge = findViewById(R.id.et_age)
        actvGender = findViewById(R.id.actv_gender)
        btnSubmit = findViewById(R.id.btn_submit)

        searchTxt.setOnClickListener {
            Toast.makeText(this, "Search Patient clicked", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, SearchPatientActivity::class.java)
            startActivity(intent)
        }

        // Set up gender dropdown
        val genders = arrayOf("Male", "Female", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genders)
        actvGender.setAdapter(adapter)

        // Optional: set default selection (e.g., first item)
        actvGender.setText("Male", false)

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val age = etAge.text.toString().trim()
            val gender = actvGender.text.toString().trim()

            if (name.isEmpty()  || age.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
            val doctor_id = prefs.getString("doctor_id", 1.toString())
            // POST exactly as in your curl
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("name", name)
                .addFormDataPart("age", age)
                .addFormDataPart("gender", gender)
                .addFormDataPart("doctor_id",doctor_id.toString() )
                .build()

            val request = Request.Builder()
                .url(api.BASE_URL+"add_patient.php") // emulator
                .post(requestBody)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        Toast.makeText(this@AddPatientActivity, "❌ Network: ${e.message}", Toast.LENGTH_LONG).show()
                        Log.e("AddPatientActivity", "Network error: ${e.message}")
                    }
                }



                override fun onResponse(call: Call, response: Response) {
                    response.use {  // ensures the response body is closed properly
                        if (!response.isSuccessful) {
                            runOnUiThread {
                                Toast.makeText(
                                    this@AddPatientActivity,
                                    "⚠️ Server error: ${response.code}",
                                    Toast.LENGTH_LONG
                                ).show()
                                Log.e("AddPatientActivity", "Server error: ${response.code}")
                            }
                            return
                        }

                        val responseBody = response.body?.string()
                        // Assuming your backend returns something like: {"status": true, "message": "Patient added", "patient_id": "P12345"}
                        val isSuccess = responseBody?.contains("\"status\":true") == true

                        runOnUiThread {
                            if (isSuccess) {
                                Toast.makeText(this@AddPatientActivity, "✅ Patient added!", Toast.LENGTH_SHORT).show()
                                val json = JSONObject(responseBody ?: "{}")
                                val patientId = json.optString("patient_id", "")
                                // 🔹 Save patient details to SharedPreferences
                                val sharedPref = getSharedPreferences("PatientPrefs", MODE_PRIVATE)
                                val editor = sharedPref.edit()
                                editor.putString("patient_id", patientId)
                                editor.putString("patient_name", etName.text.toString().trim())
                                editor.putString("Age", etAge.text.toString().trim())
                                editor.putString("Gender", actvGender.text.toString().trim() )
                                editor.apply() // or commit() for synchronous save

                                // 🔹 Redirect to Dashboard
                                val intent = Intent(this@AddPatientActivity, SelectTissuseActivity::class.java)
                                startActivity(intent)
                                finish() // optional: prevent going back to AddPatient

                            } else {
                                Toast.makeText(
                                    this@AddPatientActivity,
                                    "⚠️ Failed to add patient: $responseBody",
                                    Toast.LENGTH_LONG
                                ).show()
                                Log.e("AddPatientActivity", "Failed to add patient: $responseBody")
                            }
                        }
                    }
                }


            })
        }
    }
}




/*class AddPatientActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_add_patient)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}*/
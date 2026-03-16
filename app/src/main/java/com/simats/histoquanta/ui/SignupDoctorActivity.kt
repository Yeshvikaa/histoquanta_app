package com.simats.histoquanta.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.api.api
import com.simats.histoquanta.R
import android.content.Intent
import android.widget.*
import androidx.core.content.edit
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class SignupDoctorActivity : AppCompatActivity() {

    private lateinit var etDoctorName: EditText
    private lateinit var etLicenseNo: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignUp: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup_doctor)

        etDoctorName = findViewById(R.id.doctor_name_input)
        etLicenseNo = findViewById(R.id.id_number_input)
        etPassword = findViewById(R.id.password)
        btnSignUp = findViewById(R.id.login_button) // the button in your XML

        btnSignUp.setOnClickListener {
            val doctorName = etDoctorName.text.toString().trim()
            val licenseNo = etLicenseNo.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (doctorName.isEmpty() || licenseNo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                performSignup(doctorName, licenseNo, password)
            }
        }
    }

    private fun performSignup(name: String, licenseNo: String, password: String) {
        val client = OkHttpClient()

        // ✅ Send data as FormBody (like your login)
        val formBody = FormBody.Builder()
            .add("name", name)
            .add("license_no", licenseNo)
            .add("password", password)
            .build()

        // change this endpoint according to your backend file
        val request = Request.Builder()
            .url(api.BASE_URL + "doctor_signup.php")
            .post(formBody)
            .build()

        btnSignUp.isEnabled = false
        btnSignUp.text = "Signing up..."

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                runOnUiThread {
                    btnSignUp.isEnabled = true
                    btnSignUp.text = "Sign Up"
                    Toast.makeText(this@SignupDoctorActivity, "Network error!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                android.util.Log.e("SIGNUP_API_RESPONSE", "Response: $responseBody")

                runOnUiThread {
                    btnSignUp.isEnabled = true
                    btnSignUp.text = "Sign Up"
                }

                if (!response.isSuccessful || responseBody == null) {
                    runOnUiThread {
                        Toast.makeText(
                            this@SignupDoctorActivity,
                            "Server error (HTTP ${response.code})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return
                }

                try {
                    val jsonResponse = JSONObject(responseBody)
                    val success = jsonResponse.optBoolean("status", false)
                    val message = jsonResponse.optString("message", "Unknown error")

                    if (success) {
                        val data = jsonResponse.optJSONObject("data")
                        val doctorName = data?.optString("name", name)
                        val doctor_id = data?.optString("id", "")
                        // ✅ Save user session
                        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
                        prefs.edit {
                            putBoolean("isLoggedIn", true)
                            putString("licenseNo", licenseNo)
                            putString("doctorName", doctorName)
                            putString("doctor_id", doctor_id)
                        }

                        runOnUiThread {
                            Toast.makeText(this@SignupDoctorActivity, "Signup successful!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@SignupDoctorActivity, DashboardActivity::class.java))
                            finish()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@SignupDoctorActivity, message, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this@SignupDoctorActivity, "Invalid response from server", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
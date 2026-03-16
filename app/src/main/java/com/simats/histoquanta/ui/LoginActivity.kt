package com.simats.histoquanta.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.api.api
import okhttp3.*
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import androidx.core.content.edit

class LoginActivity : AppCompatActivity() {

    private lateinit var etLicenseNo: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvSignUp: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etLicenseNo = findViewById(R.id.etLicenseNo)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvSignUp = findViewById(R.id.tvSignUp)

        // 🟢 Check if already logged in
        val sharedPref = getSharedPreferences("UserSession", MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)


        btnLogin.setOnClickListener {
            val licenseNo = etLicenseNo.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (licenseNo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                performLogin(licenseNo, password)
            }
        }

        tvSignUp.setOnClickListener {
             startActivity(Intent(this, SignupDoctorActivity::class.java))
        }
    }

    private fun performLogin(licenseNo: String, password: String) {
        val client = OkHttpClient()

        // ✅ Use FormBody instead of JSON
        val formBody = FormBody.Builder()
            .add("license_no", licenseNo)
            .add("password", password)
            .build()

        val request = Request.Builder()
            .url(api.BASE_URL + "doctor_login.php")
            .post(formBody)
            .build()

        btnLogin.isEnabled = false
        btnLogin.text = "Logging in..."

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                e.printStackTrace()
                runOnUiThread {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Log In"
                    Toast.makeText(this@LoginActivity, "Network error!", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                runOnUiThread {
                    btnLogin.isEnabled = true
                    btnLogin.text = "Log In"
                }

                val responseBody = response.body?.string()
                android.util.Log.e("API_RESPONSE", "Response: $responseBody")

                if (!response.isSuccessful || responseBody == null) {
                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "Server error (HTTP ${response.code})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return
                }

                try {
                    val jsonResponse = JSONObject(responseBody)
                    val success = jsonResponse.optBoolean("status", false)

                    if (success) {
                        val data = jsonResponse.optJSONObject("data")
                        val doctorName = data?.optString("name", "")
                        val doctor_id = data?.optString("id", "")
                        Log.d("LOGIN_DEBUG", "doctor_id = $doctor_id,doctor name=${doctorName}")
                        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
                        prefs.edit {
                            putBoolean("isLoggedIn", true)
                                .putString("licenseNo", licenseNo)
                                .putString("doctorName", doctorName)
                                .putString("doctor_id", doctor_id)
                        }

                        runOnUiThread {
                            startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))

                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@LoginActivity, "Invalid credentials", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    runOnUiThread {
                        Toast.makeText(this@LoginActivity, "Invalid JSON from server", Toast.LENGTH_SHORT).show()
                    }
                }

            }
        })
    }


}

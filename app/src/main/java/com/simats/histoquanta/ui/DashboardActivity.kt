package com.simats.histoquanta.ui

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.simats.histoquanta.R
import com.simats.histoquanta.api.api
import com.google.android.material.appbar.MaterialToolbar
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import android.content.Intent
import com.simats.histoquanta.BaseActivity


class DashboardActivity : BaseActivity() {

    private lateinit var topAppBar: MaterialToolbar
    private lateinit var buttonCreatePatient: Button
    private lateinit var buttonSearchPatient: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // Bind views
        topAppBar = findViewById(R.id.topAppBar)
        buttonCreatePatient = findViewById(R.id.buttonCreatePatient)
        buttonSearchPatient = findViewById(R.id.buttonSearchPatient)

        // Initial title
        buttonCreatePatient.setOnClickListener {
            Toast.makeText(this, "Create Patient clicked", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AddPatientActivity::class.java)
            startActivity(intent)

        }
        buttonSearchPatient.setOnClickListener {
            Toast.makeText(this, "Search Patient clicked", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, SearchPatientActivity::class.java)
            startActivity(intent)

        }
        topAppBar.title = "Loading profile..."

        // Load doctor name from SharedPreferences
        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val cachedDoctorName = prefs.getString("doctorName", null)
        val doctor_id = prefs.getString("doctor_id", null)
        val licenseNo = prefs.getString("licenseNo", null)
        Log.d("DASHBOARD_DEBUG", "cachedDoctorName = $licenseNo")

        Log.d("DASHBOARD_DEBUG", "cachedDoctorName = $cachedDoctorName")
        if (!cachedDoctorName.isNullOrEmpty()) {
            topAppBar.title = "Hi, $cachedDoctorName 👋"
        } else {
            fetchDoctorProfile()
        }

        buttonCreatePatient.setOnClickListener {
            Toast.makeText(this, "Create Patient clicked", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AddPatientActivity::class.java)
            startActivity(intent)
        }

        buttonSearchPatient.setOnClickListener {
            Toast.makeText(this, "Search Patient clicked", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, SearchPatientActivity::class.java)
            startActivity(intent)
        }
    }

    private fun fetchDoctorProfile() {
        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val licenseNo = prefs.getString("licenseNo", null)

        if (licenseNo.isNullOrEmpty()) {
            Log.e("DASHBOARD_ERROR", "No license number found in SharedPreferences!")
            Toast.makeText(this, "No license number found. Please log in again.", Toast.LENGTH_SHORT).show()
            topAppBar.title = "Hi, Doctor 👋"
            return
        }

        Log.d("DASHBOARD_DEBUG", "Fetching profile for license_no=$licenseNo")

        val client = OkHttpClient()
        val formBody = FormBody.Builder()
            .add("license_no", licenseNo) // Make sure this matches your server expectation
            .build()

        val request = Request.Builder()
            .url(api.BASE_URL + "doctor_profile.php")
            .post(formBody)
            .build()

        topAppBar.title = "Loading profile..."

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("DASHBOARD_ERROR", "Network error: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@DashboardActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                    topAppBar.title = "Hi, Doctor 👋"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseBody = response.body?.string()
                Log.d("DASHBOARD_DEBUG", "Server response: $responseBody")

                if (!response.isSuccessful || responseBody.isNullOrEmpty()) {
                    Log.e("DASHBOARD_ERROR", "Server returned error: ${response.code}")
                    runOnUiThread {
                        Toast.makeText(this@DashboardActivity, "Server error (${response.code})", Toast.LENGTH_SHORT).show()
                        topAppBar.title = "Hi, Doctor 👋"
                    }
                    return
                }

                try {
                    val json = JSONObject(responseBody)
                    val success = json.optBoolean("status", false)
                    val doctorName = json.optString("name", "Doctor")
                    val doctor_id = json.optString("doctor_id", "")



                    if (!success) {
                        Log.e("DASHBOARD_ERROR", "Profile fetch failed: JSON status=false")
                        runOnUiThread {
                            Toast.makeText(this@DashboardActivity, "Profile fetch failed", Toast.LENGTH_SHORT).show()
                            topAppBar.title = "Hi, Doctor 👋"
                        }
                        return
                    }

                    // Success: update UI and save in SharedPreferences
                    runOnUiThread {
                        topAppBar.title = "Hi, $doctorName 👋"
                        Toast.makeText(this@DashboardActivity, "Doctor id ${doctor_id}", Toast.LENGTH_SHORT).show()
                        prefs.edit().putString("doctorName", doctorName).apply()
                        prefs.edit().putString("doctor_id", doctor_id).apply()
                    }

                } catch (e: Exception) {
                    Log.e("DASHBOARD_ERROR", "Exception parsing profile: ${e.message}")
                    runOnUiThread {
                        Toast.makeText(this@DashboardActivity, "Invalid server response", Toast.LENGTH_SHORT).show()
                        topAppBar.title = "Hi, Doctor 👋"
                    }
                }
            }
        })
    }
}

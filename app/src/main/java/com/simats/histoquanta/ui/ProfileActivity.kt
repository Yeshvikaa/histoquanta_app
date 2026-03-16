package com.simats.histoquanta.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.simats.histoquanta.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.simats.histoquanta.BaseActivity
class ProfileActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }


        // --- Load doctor info from SharedPreferences ---
        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val doctorName = prefs.getString("doctorName", null)
        val doctorLicense = prefs.getString("licenseNo", null)
        // Menu items
        val tvDoctorName = findViewById<TextView>(R.id.tv_name)
        val tvDoctorLicense = findViewById<TextView>(R.id.tv_id)
        tvDoctorName.text = doctorName
        tvDoctorLicense.text = "License No: $doctorLicense"
        // ---
        val tvPrivacy = findViewById<TextView>(R.id.tv_privacy)
        val tvTerms = findViewById<TextView>(R.id.tv_terms)
        val tvAbout = findViewById<TextView>(R.id.tv_about)
        val debug=findViewById<TextView>(R.id.tv_debug)
        debug.setOnClickListener {
            startActivity(Intent(this, DebugActivity::class.java))
        }

        tvPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacyActivity::class.java))
        }
        tvTerms.setOnClickListener {
            startActivity(Intent(this, TermsConditionsActivity::class.java))
        }
        tvAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }

        // Logout button
        val btnLogout = findViewById<Button>(R.id.btn_logout)
        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Yes") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        // Clear login state
        getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).edit().apply {
            putBoolean("isLoggedIn", false)
            apply()
        }

        // Go to login (clear back stack)
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
    }
}
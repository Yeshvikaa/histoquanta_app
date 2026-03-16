package com.simats.histoquanta.network

import android.content.Context
import android.util.Log
import com.simats.histoquanta.api.api
import com.simats.histoquanta.data.Report
import com.simats.histoquanta.utils.ReportHtmlGenerator
import com.google.gson.Gson
import okhttp3.*
import java.io.IOException

class ApiService(
    private val context: Context,
    private val client: OkHttpClient = OkHttpClient()
) {

    private val TAG = "ApiService"
    private val gson = Gson()

    /**
     * Send report to backend as form-data:
     * - patient_id
     * - doctor_id
     * - report (HTML string)
     */
    fun sendReport(
        report: Report,
        callback: (Boolean, String?) -> Unit
    ) {
        Log.d(TAG, "=== SEND REPORT STARTED ===")

        val patientId = report.patientId
        val doctorId = report.doctorId
            ?: context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
                .getString("doctor_id", null)

        Log.d(TAG, "Patient ID: $patientId")
        Log.d(TAG, "Doctor ID: $doctorId")

        if (patientId.isBlank()) {
            Log.e(TAG, "Patient ID is blank!")
            callback(false, "Patient ID is required")
            return
        }

        if (doctorId.isNullOrEmpty()) {
            Log.e(TAG, "Doctor ID is null or empty!")
            callback(false, "Doctor ID is required")
            return
        }

        // ✅ Check if BASE_URL is set
        val baseUrl = try {
            api.BASE_URL
        } catch (e: Exception) {
            Log.e(TAG, "Error accessing BASE_URL", e)
            callback(false, "API configuration error: ${e.message}")
            return
        }

        if (baseUrl.isNullOrBlank()) {
            Log.e(TAG, "BASE_URL is null or blank!")
            callback(false, "API URL not configured")
            return
        }

        Log.d(TAG, "BASE_URL: $baseUrl")

        // Generate HTML report
        val htmlReport = try {
            ReportHtmlGenerator.generate(report)
        } catch (e: Exception) {
            Log.e(TAG, "Error generating HTML report", e)
            callback(false, "Report generation error: ${e.message}")
            return
        }

        Log.d(TAG, "HTML Report generated (length: ${htmlReport.length} chars)")
        Log.d(TAG, "Report JSON: ${gson.toJson(report)}")

        // Build multipart/form-data request
        val formBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("patient_id", patientId)
            .addFormDataPart("doctor_id", doctorId)
            .addFormDataPart("report", htmlReport)
            .build()

        val fullUrl = baseUrl + "add_disease.php"
        Log.d(TAG, "Full URL: $fullUrl")

        // Create request
        val request = Request.Builder()
            .url(fullUrl)
            .post(formBody)
            .build()

        Log.d(TAG, "Sending request...")

        // Send request asynchronously
        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "Request failed", e)
                callback(false, "Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val responseBody = it.body?.string()
                    Log.d(TAG, "Response code: ${it.code}")
                    Log.d(TAG, "Response body: $responseBody")

                    val success = it.isSuccessful

                    if (success) {
                        Log.d(TAG, "✓ Upload successful!")
                        callback(true, "Report uploaded successfully")
                    } else {
                        val errorMsg = "Server error ${it.code}: $responseBody"
                        Log.e(TAG, errorMsg)
                        callback(false, errorMsg)
                    }
                }
            }
        })
    }
}
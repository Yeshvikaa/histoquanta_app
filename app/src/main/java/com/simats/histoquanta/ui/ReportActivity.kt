package com.simats.histoquanta.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.print.PrintManager
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.FileProvider
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.api.api
import com.google.android.material.appbar.MaterialToolbar
import okhttp3.*
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class ReportActivity : BaseActivity() {

    private lateinit var webView: WebView
    private lateinit var pdfFile: File

    private val CHANNEL_ID = "pdf_download_channel"
    private val NOTIFICATION_ID = 1001
    private var tempPermissionCallback: (() -> Unit)? = null

    private val apiUrl = api.BASE_URL + "get_patient_report.php?patient_id="

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(R.string.report_title)
        toolbar.setNavigationOnClickListener { finish() }

        pdfFile = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "report.pdf")
        createNotificationChannel()

        webView = findViewById(R.id.webViewReport)
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()

        loadReportFromBackend()

        findViewById<Button>(R.id.btnDownloadPdf).setOnClickListener {
            requestNotificationPermissionIfNeeded { createPdf() }
        }

        findViewById<Button>(R.id.btnPrint).setOnClickListener {
            printReport()
        }

        findViewById<Button>(R.id.btnShare).setOnClickListener {
            requestNotificationPermissionIfNeeded { shareReport() }
        }
    }

    // --------------------------------------------------------------------
    // LOAD REPORT FROM BACKEND (JSON RESPONSE)
    // --------------------------------------------------------------------
    private fun loadReportFromBackend() {
        val client = OkHttpClient()

        val prefs = getSharedPreferences("PatientPrefs", MODE_PRIVATE)
        val patientId = prefs.getString("patient_id", "Unknown ID")

        val request = Request.Builder()
            .url(apiUrl + patientId)
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ReportActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val jsonString = response.body?.string() ?: ""

                try {
                    val json = JSONObject(jsonString)

                    val status = json.optBoolean("status", false)

                    // ------------------------------------------------
                    // FIXED JSON PARSING (USE "report" not "reports")
                    // ------------------------------------------------
                    val htmlReport = if (status) {
                        json.optString("report", "<h3>No Report Found</h3>")
                    } else {
                        "<h3>No Report Found</h3>"
                    }

                    runOnUiThread {
                        webView.loadDataWithBaseURL(null, htmlReport, "text/html", "UTF-8", null)
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this@ReportActivity, "Invalid JSON: ${e.message}", Toast.LENGTH_LONG).show()
                        Log.d("JSON_ERROR", "Invalid JSON: ${e.message}")
                        webView.loadData("<h3>Error loading content</h3>", "text/html", "UTF-8")
                    }
                }
            }
        })
    }

    // ---------------------------------------------------------
    // NOTIFICATION PERMISSION (ANDROID 13+)
    // ---------------------------------------------------------
    private fun requestNotificationPermissionIfNeeded(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT < 33) {
            onGranted()
            return
        }

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            onGranted()
        } else {
            tempPermissionCallback = onGranted
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 99)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 99 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            tempPermissionCallback?.invoke()
        }

        tempPermissionCallback = null
    }

    // ---------------------------------------------------------
    // PDF CREATION
    // ---------------------------------------------------------
    @SuppressLint("MissingPermission")
    private fun createPdf(onComplete: (() -> Unit)? = null) {

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Generating PDF")
            .setContentText("Please wait...")
            .setSmallIcon(R.drawable.ic_download)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build())

        try {

            webView.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            webView.layout(0, 0, webView.measuredWidth, webView.measuredHeight)

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(
                webView.measuredWidth,
                webView.measuredHeight,
                1
            ).create()

            val page = document.startPage(pageInfo)
            webView.draw(page.canvas)
            document.finishPage(page)

            FileOutputStream(pdfFile).use {
                document.writeTo(it)
            }

            document.close()
            showCompletedNotification()

            Toast.makeText(this, "PDF Saved", Toast.LENGTH_LONG).show()

            onComplete?.invoke()

        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // ---------------------------------------------------------
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showCompletedNotification() {

        val uri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            pdfFile
        )

        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("PDF Ready")
            .setContentText("Tap to open")
            .setSmallIcon(R.drawable.ic_done)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build())
    }

    // ---------------------------------------------------------
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PDF Download Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // ---------------------------------------------------------
    private fun printReport() {
        val printManager = getSystemService(PRINT_SERVICE) as PrintManager
        printManager.print("Report_Print", webView.createPrintDocumentAdapter("Report"), null)
    }

    // ---------------------------------------------------------
    private fun shareReport() {
        if (!pdfFile.exists()) {
            createPdf { shareReport() }
            return
        }

        val uri = FileProvider.getUriForFile(this, "$packageName.provider", pdfFile)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(Intent.createChooser(intent, "Share Report"))
    }
}

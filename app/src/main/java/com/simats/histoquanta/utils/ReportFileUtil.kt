package com.simats.histoquanta.utils

import android.content.Context
import java.io.File

object ReportFileUtil {
    /**
     * Save HTML content to cache and return the file.
     * Filename example: report_patient_123.html
     */
    fun saveHtmlToCache(context: Context, html: String, filename: String): File {
        val file = File(context.cacheDir, filename)
        file.writeText(html, Charsets.UTF_8)
        return file
    }
}

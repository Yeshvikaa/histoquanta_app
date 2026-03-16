package com.simats.histoquanta.ui

import android.os.Bundle
import com.simats.histoquanta.R
import android.text.Html
import android.widget.ImageView
import android.widget.TextView
import com.simats.histoquanta.BaseActivity


class GuidelineActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guideline)

        val marker = intent.getStringExtra("MARKER") ?: "UNKNOWN"

        // Set title
        findViewById<TextView>(R.id.tv_title).text = "Guide Lines for $marker"

        // Load content
        val content = GuidelineContentProvider.getGuidelineFor(marker, this)
        val tvContent = findViewById<TextView>(R.id.tv_content)

        val html = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(content)
        }

        tvContent.text = html
        tvContent.movementMethod = android.text.method.LinkMovementMethod.getInstance()
        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            finish()
        }

    }
}


// Example: In BreastERActivity.kt
/*
findViewById<View>(R.id.btn_er_guideline).setOnClickListener {
    val intent = Intent(this, GuidelineActivity::class.java).apply {
        putExtra("MARKER", "ER")
    }
    startActivity(intent)
} */


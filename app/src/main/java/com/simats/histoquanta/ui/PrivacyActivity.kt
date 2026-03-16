package com.simats.histoquanta.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.R
import android.text.Html
import android.widget.TextView
import com.google.android.material.appbar.MaterialToolbar


class PrivacyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy) // ← your layout name

        // If it's ImageView instead, use: val btnBack = findViewById<ImageView>(R.id.iv_back)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(R.string.privacy_policy)
        toolbar.setNavigationOnClickListener { finish() }
        // Set content
        val tvContent = findViewById<TextView>(R.id.tv_privacy_content)

        val html = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Html.fromHtml(getString(R.string.privacy_policy_content), Html.FROM_HTML_MODE_COMPACT)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(getString(R.string.privacy_policy_content))
        }

        tvContent.text = html
        tvContent.movementMethod = android.text.method.LinkMovementMethod.getInstance()
    }
}


package com.simats.histoquanta.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.simats.histoquanta.R
import android.text.Html
import android.widget.TextView
import com.google.android.material.appbar.MaterialToolbar
class TermsConditionsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms_conditions)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(R.string.terms_conditions)
        toolbar.setNavigationOnClickListener { finish() }


        val tvContent = findViewById<TextView>(R.id.tv_terms_content)

        val html = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Html.fromHtml(getString(R.string.terms_conditions_content), Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(getString(R.string.terms_conditions_content))
        }

        tvContent.text = html
        tvContent.movementMethod =
            android.text.method.LinkMovementMethod.getInstance() // ← makes email clickable

    }
}


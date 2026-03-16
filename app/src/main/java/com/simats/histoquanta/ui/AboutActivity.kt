package com.simats.histoquanta.ui

import android.os.Bundle
import com.simats.histoquanta.R
import com.simats.histoquanta.BaseActivity
import com.google.android.material.appbar.MaterialToolbar

class AboutActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.title = getString(R.string.about_title)
        toolbar.setNavigationOnClickListener { finish() }
    }
}
package com.simats.histoquanta.ui.GIT

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.google.android.material.card.MaterialCardView

class GitGisitActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_gisit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // ki67 Card
        findViewById<MaterialCardView>(R.id.card_git_ki67).setOnClickListener {
            startActivity(Intent(this, GitGisitKi67Activity::class.java))
        }

        // kit Card
        findViewById<MaterialCardView>(R.id.card_git_kit).setOnClickListener {
            startActivity(Intent(this, GitGisitKitActivity::class.java))
        }

    }
}
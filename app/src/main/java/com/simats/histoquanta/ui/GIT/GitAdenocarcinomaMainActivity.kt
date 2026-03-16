package com.simats.histoquanta.ui.GIT

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.google.android.material.card.MaterialCardView

class GitAdenocarcinomaMainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_adenocarcinoma_main)

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ---------- CARD CLICK INTENTS ----------

        // HER2 - Surgical Specimen
        findViewById<MaterialCardView>(R.id.card_er).setOnClickListener {
            startActivity(Intent(this, GitHer2SActivity::class.java))
        }

        // HER2 - Biopsy Specimen
        findViewById<MaterialCardView>(R.id.card_pr).setOnClickListener {
            startActivity(Intent(this, GitHer2BActivity::class.java))
        }
    }
}

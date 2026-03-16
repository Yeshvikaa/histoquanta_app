package com.simats.histoquanta.ui.GIT

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.button.MaterialButton

class GitMainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_git_main)

        // Handle system bars (status bar + navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ------------------------------------
        // CARD CLICK INTENTS
        // ------------------------------------

        // Adenocarcinoma
        findViewById<MaterialCardView>(R.id.card_er).setOnClickListener {
            startActivity(Intent(this, GitAdenocarcinomaMainActivity::class.java))
        }

        // NET (Neuroendocrine Tumour)
        findViewById<MaterialCardView>(R.id.card_pr).setOnClickListener {
            startActivity(Intent(this, GitNetActivity::class.java))
        }

        // GIST
        findViewById<MaterialCardView>(R.id.card_her2).setOnClickListener {
            startActivity(Intent(this, GitGisitActivity::class.java))
        }

        // ------------------------------------
        // OPTIONAL: SAVE BUTTON ACTION
        // ------------------------------------
        findViewById<MaterialButton>(R.id.btn_save).setOnClickListener {
            // Add your save logic here
        }
    }
}

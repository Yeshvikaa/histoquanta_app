package com.simats.histoquanta.ui.HeadNeck

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.google.android.material.card.MaterialCardView

class HeadMainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_head_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // -----------------------------
        // CLICK INTENTS FOR HEAD & NECK
        // -----------------------------

        // P16 CARD
        findViewById<MaterialCardView>(R.id.card_head_p16).setOnClickListener {
            startActivity(Intent(this, HeadP16Activity::class.java))
        }

        // HER2 CARD
        findViewById<MaterialCardView>(R.id.card_head_her2).setOnClickListener {
            startActivity(Intent(this, HeadHer2Activity::class.java))
        }

    }
}

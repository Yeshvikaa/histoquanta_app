package com.simats.histoquanta.ui.breast

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.google.android.material.card.MaterialCardView

class BreastMainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_breast_main)

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- CARD CLICK INTENTS ---

        // ER Card
        findViewById<MaterialCardView>(R.id.card_er).setOnClickListener {
            startActivity(Intent(this, BreastErActivity::class.java))
        }

        // PR Card
        findViewById<MaterialCardView>(R.id.card_breast_pr).setOnClickListener {
            startActivity(Intent(this, BreastPrActivity::class.java))
        }

        // HER2 Card
        findViewById<MaterialCardView>(R.id.card_breast_her2).setOnClickListener {
            startActivity(Intent(this, BreastHer2Activity::class.java))
        }

        // Ki67 Card
        findViewById<MaterialCardView>(R.id.card_brast_ki67).setOnClickListener {
            startActivity(Intent(this, BreastKi67Activity::class.java))
        }
    }
}

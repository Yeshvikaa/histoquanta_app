package com.simats.histoquanta.ui.breast

import android.content.Intent
import android.os.Bundle
import androidx.core.view.ViewCompat
import android.view.View
import androidx.core.view.WindowInsetsCompat
import com.simats.histoquanta.BaseActivity
import com.simats.histoquanta.R
import com.simats.histoquanta.ui.GuidelineActivity

class BreastHer2Activity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_breast_her2)
        findViewById<View>(R.id.btn_guidelines).setOnClickListener {
            val intent = Intent(this, GuidelineActivity::class.java).apply {
                putExtra("MARKER", "HER2_RESULT")
            }
            startActivity(intent)
        }

        val root = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            insets
        }
    }
}

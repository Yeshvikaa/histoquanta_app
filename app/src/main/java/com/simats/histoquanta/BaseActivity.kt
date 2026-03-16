package com.simats.histoquanta
import com.simats.histoquanta.ui.AddPatientActivity
import com.simats.histoquanta.ui.SearchPatientActivity
import com.simats.histoquanta.ui.ReportActivity
import com.simats.histoquanta.ui.ProfileActivity
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

open class BaseActivity : AppCompatActivity() {

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        setupIncludedBackButton()
        setupBottomNavigation()
    }

    override fun setContentView(view: View?) {
        super.setContentView(view)
        setupIncludedBackButton()
        setupBottomNavigation()
    }

    private fun setupIncludedBackButton() {
        val backButton = findViewById<ImageView?>(R.id.back_button)
        backButton?.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupBottomNavigation() {
        val addPatient = findViewById<LinearLayout?>(R.id.addpatient)
        val searchNav = findViewById<LinearLayout?>(R.id.search_nav)
        val reportNav = findViewById<LinearLayout?>(R.id.report_nav)
        val profileNav = findViewById<LinearLayout?>(R.id.profile_nav)

        addPatient?.setOnClickListener {
            openActivity(AddPatientActivity::class.java)
        }

        searchNav?.setOnClickListener {
            openActivity(SearchPatientActivity::class.java)
        }

        reportNav?.setOnClickListener {
            openActivity(ReportActivity::class.java)
        }

        profileNav?.setOnClickListener {
            openActivity(ProfileActivity::class.java)
        }
    }

    private fun openActivity(target: Class<*>) {
        if (this::class.java != target) { // prevent reopening same activity
            val intent = Intent(this, target)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }
    }
}

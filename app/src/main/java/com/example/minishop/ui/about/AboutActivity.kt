package com.example.minishop.ui.about

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.minishop.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)

        val aboutRoot = findViewById<View>(R.id.aboutRoot)
        val toolbarAbout = findViewById<MaterialToolbar>(R.id.toolbarAbout)
        val aboutContent = findViewById<View>(R.id.aboutContent)
        val btnOpenApiDocs = findViewById<MaterialButton>(R.id.btnOpenApiDocs)

        val toolbarInitialTop = toolbarAbout.paddingTop
        val contentInitialBottom = aboutContent.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(aboutRoot) { root, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.setPadding(systemBars.left, 0, systemBars.right, 0)
            toolbarAbout.setPadding(
                toolbarAbout.paddingLeft,
                toolbarInitialTop + systemBars.top,
                toolbarAbout.paddingRight,
                toolbarAbout.paddingBottom
            )
            aboutContent.setPadding(
                aboutContent.paddingLeft,
                aboutContent.paddingTop,
                aboutContent.paddingRight,
                contentInitialBottom + systemBars.bottom
            )
            insets
        }

        toolbarAbout.setNavigationOnClickListener {
            finish()
        }

        // Implicit Intent to open the DummyJSON API documentation in the user's browser
        btnOpenApiDocs.setOnClickListener {
            val url = getString(R.string.about_api_url)
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            try {
                startActivity(browserIntent)
            } catch (_: ActivityNotFoundException) {
                Snackbar.make(aboutRoot, R.string.about_no_browser_error, Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, AboutActivity::class.java)
        }
    }
}

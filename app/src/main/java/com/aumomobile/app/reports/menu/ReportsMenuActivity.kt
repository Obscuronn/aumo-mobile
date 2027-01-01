package com.aumomobile.app.reports.menu

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aumomobile.app.ui.theme.AumoTheme

// Contents of the "Reports" icon on the Home floating bar. General Journal is NOT
// included here because it has its own icon on that bar (see HomeBottomBar).
class ReportsMenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AumoTheme {
                ReportsMenuScreen(
                    sections = buildReportSections(::open),
                    onBackClick = { finish() },
                )
            }
        }
    }

    private fun open(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }
}

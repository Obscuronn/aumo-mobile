package com.aumomobile.app.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoTheme

class DashboardActivity : ComponentActivity() {
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AumoTheme {
                Scaffold(containerColor = AumoColors.Background) { innerPadding ->
                    DashboardContent(
                        summary = viewModel.summary,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh every time returning to Dashboard — active period might change
        // from the Periods page without this Activity being recreated.
        viewModel.load()
    }
}

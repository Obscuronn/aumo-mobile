package com.aumomobile.app.reports.financials.closingentries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.aumomobile.app.ui.theme.AumoTheme

class ClosingEntriesActivity : ComponentActivity() {
    private val viewModel: ClosingEntriesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AumoTheme {
                ClosingEntriesScreen(report = viewModel.report)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }
}

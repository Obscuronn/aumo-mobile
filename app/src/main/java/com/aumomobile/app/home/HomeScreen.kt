package com.aumomobile.app.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.dashboard.DashboardContent
import com.aumomobile.app.dashboard.DashboardSummary
import com.aumomobile.app.ui.theme.AumoColors

/** Home: ringkasan Dashboard dengan top bar dan floating bar. */
@Composable
fun HomeScreen(
    summary: DashboardSummary?,
    loadFailed: Boolean,
    isDbConnected: Boolean,
    onSettingsClick: () -> Unit,
    onPeriodsClick: () -> Unit,
    onCoaClick: () -> Unit,
    onJournalEntryClick: () -> Unit,
    onGeneralJournalClick: () -> Unit,
    onReportsClick: () -> Unit,
) {
    Scaffold(
        containerColor = AumoColors.Background,
        topBar = { HomeTopBar(isDbConnected, onSettingsClick) },
        bottomBar = {
            HomeFloatingBar(
                onPeriodsClick = onPeriodsClick,
                onCoaClick = onCoaClick,
                onJournalEntryClick = onJournalEntryClick,
                onGeneralJournalClick = onGeneralJournalClick,
                onReportsClick = onReportsClick,
            )
        },
    ) { innerPadding ->
        // Scroll sudah ditangani di dalam DashboardContent.
        DashboardContent(
            summary = summary,
            loadFailed = loadFailed,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

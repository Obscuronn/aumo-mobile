package com.aumomobile.app.reports.journals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// Label periode bawaan, dipakai semua halaman jurnal.
private const val DEFAULT_PERIOD_LABEL = "Belum ada periode dipilih"

/**
 * Halaman General Journal, Adjusting Entries, dan Correcting Entries (hanya
 * tampilan baca; tanpa edit/hapus). Dipakai bersama oleh
 * GeneralJournalReportActivity, AdjustingEntriesActivity, dan
 * CorrectingEntriesActivity.
 */
@Composable
fun JournalReportScreen(
    entries: List<JournalReportEntry>,
    selectedPeriodName: String?,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(AumoDimens.SpacingLarge),
        ) {
            Text(
                text = "${selectedPeriodName ?: DEFAULT_PERIOD_LABEL} \u00B7 Nominal dalam Rupiah",
                color = AumoColors.TextMuted,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                modifier = Modifier.fillMaxWidth(),
            )

            val grouped =
                remember(entries) {
                    entries.groupBy { it.entryDate.substringBefore("T") }.toSortedMap()
                }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = AumoDimens.SpacingSmall, bottom = AumoDimens.SpacingLarge),
            ) {
                grouped.forEach { (dateKey, entriesForDate) ->
                    item(key = "header-$dateKey") {
                        Text(
                            text = formatDateLabel(dateKey),
                            color = AumoColors.TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            modifier = Modifier.padding(top = AumoDimens.SpacingLarge, bottom = AumoDimens.SpacingSmall),
                        )
                    }
                    items(entriesForDate, key = { it.id }) { entry ->
                        EntryCard(entry = entry)
                    }
                }
            }
        }
    }
}

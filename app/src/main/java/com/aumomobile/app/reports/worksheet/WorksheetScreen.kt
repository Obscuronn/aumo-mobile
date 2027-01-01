package com.aumomobile.app.reports.worksheet

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/**
 * Footer WAJIB menampilkan 3 baris total standar akuntansi: 1) Total (sebelum
 * plug), 2) Laba/Rugi Bersih (plug ke Neraca), 3) Total Akhir (setelah plug).
 * Istilah "plug" tidak ditampilkan ke pengguna. Tabel 11 kolom terlalu lebar
 * untuk layar ponsel, jadi dibungkus horizontalScroll.
 */
@Composable
fun WorksheetScreen(report: WorksheetReport?) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(AumoDimens.SpacingLarge)) {
            Text(
                text = report?.selectedPeriodName ?: "Belum ada periode dipilih",
                color = AumoColors.TextMuted,
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
            )

            Column(
                modifier =
                    Modifier
                        .padding(top = AumoDimens.SpacingSmall)
                        .horizontalScroll(rememberScrollState())
                        .verticalScroll(rememberScrollState()),
            ) {
                WorksheetRowView(columnHeaders, isHeader = true)
                report?.rows?.forEach { row -> WorksheetRowView(accountCells(row), isHeader = false) }

                report?.totals?.let { totals ->
                    WorksheetRowView(totalCells(totals), isHeader = true)
                    WorksheetRowView(netIncomeCells(totals), isHeader = false)
                    WorksheetRowView(finalTotalCells(totals), isHeader = true)
                }
            }
        }
    }
}

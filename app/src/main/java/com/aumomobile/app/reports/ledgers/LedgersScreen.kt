package com.aumomobile.app.reports.ledgers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// Buku Besar per akun. Dipakai bareng oleh halaman Permanent & Temporary.
@Composable
fun LedgerScreen(
    report: LedgerResponse?,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(AumoDimens.SpacingLarge)) {
            Text(
                text = headerText(report, isLoading),
                color = AumoColors.TextMuted,
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
            )
            if (report?.isTemporary == true && report.netIncomeBeforeClosing != null) {
                Text(
                    text = "Laba/Rugi Sebelum Penutupan: ${CurrencyFormatter.format(report.netIncomeBeforeClosing)}",
                    color = if (report.netIncomeBeforeClosing >= 0) AumoColors.Good else AumoColors.Bad,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
                )
            }
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = AumoColors.Bad,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
                )
            }
            val accounts = report?.accounts ?: emptyList()
            if (report != null && report.hasPeriodSelected && accounts.isEmpty() && !isLoading) {
                Text(
                    text = "Belum ada transaksi pada periode ini.",
                    color = AumoColors.TextMuted,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    modifier = Modifier.padding(top = AumoDimens.SpacingLarge),
                )
            }
            LazyColumn(modifier = Modifier.fillMaxSize().padding(top = AumoDimens.SpacingSmall)) {
                items(accounts, key = { it.accountId }) { account -> LedgerAccountCard(account) }
            }
        }
    }
}

private fun headerText(
    report: LedgerResponse?,
    isLoading: Boolean,
): String =
    when {
        report == null && isLoading -> "Memuat buku besar..."
        report == null -> "Buku besar belum dimuat"
        !report.hasPeriodSelected -> "Belum ada periode dipilih"
        else -> report.selectedPeriodName ?: "Periode terpilih"
    }

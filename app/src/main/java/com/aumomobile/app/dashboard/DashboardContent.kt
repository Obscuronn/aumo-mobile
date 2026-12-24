package com.aumomobile.app.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Ringkasan posisi keuangan periode berjalan, tanpa Scaffold. */
@Composable
fun DashboardContent(
    summary: DashboardSummary?,
    loadFailed: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AumoDimens.ScreenPadding),
    ) {
        if (loadFailed) {
            StatusText(
                if (summary == null) "Gagal memuat data" else "Gagal memperbarui. Data di bawah adalah data terakhir.",
                AumoColors.Bad,
            )
        }
        if (summary == null) {
            if (!loadFailed) StatusText("Memuat data...", AumoColors.TextMuted)
            return@Column
        }
        if (!summary.hasPeriodSelected) {
            StatusText("Belum ada periode dipilih", AumoColors.TextMuted)
            return@Column
        }

        Text(
            text = summary.selectedPeriodName ?: "-",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelMedium.fontSize,
        )
        if (summary.isPeriodClosed) {
            Text(
                text = "Periode Ditutup",
                color = AumoColors.Bad,
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
            )
        }

        BalanceSheetCard(summary)

        NetIncomeCard(summary)

        CashBankSection(title = "Kas", entries = summary.cashAccounts, total = summary.totalCashOnHand, totalLabel = "Total Kas")
        CashBankSection(title = "Bank", entries = summary.bankAccounts, total = summary.totalBankBalance, totalLabel = "Total Bank")
    }
}

@Composable
private fun StatusText(
    text: String,
    color: Color,
) {
    Text(text = text, color = color, fontSize = MaterialTheme.typography.labelMedium.fontSize)
}

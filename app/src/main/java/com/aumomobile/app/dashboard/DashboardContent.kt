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
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Ringkasan posisi keuangan periode berjalan, tanpa Scaffold. */
@Composable
fun DashboardContent(
    summary: DashboardSummary?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AumoDimens.ScreenPadding),
    ) {
        if (summary == null || !summary.hasPeriodSelected) {
            Text(
                text = "Belum ada periode dipilih",
                color = AumoColors.TextMuted,
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
            )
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

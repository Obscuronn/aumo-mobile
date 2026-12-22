package com.aumomobile.app.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Ringkasan posisi keuangan periode berjalan. */
@Composable
fun DashboardScreen(summary: DashboardSummary?) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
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

            // Ringkasan Laba Rugi
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = AumoDimens.SpacingLarge)
                        .background(AumoColors.SurfaceElevated)
                        .padding(AumoDimens.SpacingLarge),
            ) {
                Text("Laba Bersih Periode Ini", color = AumoColors.TextMuted, fontSize = MaterialTheme.typography.labelSmall.fontSize)
                Text(
                    text = CurrencyFormatter.format(summary.netIncome),
                    color = AumoColors.Good,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                )
                Text(
                    text = "Pendapatan ${CurrencyFormatter.format(
                        summary.totalRevenue,
                    )}  \u2022  Beban ${CurrencyFormatter.format(summary.totalExpenses)}",
                    color = AumoColors.TextMuted,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
                )
            }

            CashBankSection(title = "Kas", entries = summary.cashAccounts, total = summary.totalCashOnHand, totalLabel = "Total Kas")
            CashBankSection(title = "Bank", entries = summary.bankAccounts, total = summary.totalBankBalance, totalLabel = "Total Bank")
        }
    }
}

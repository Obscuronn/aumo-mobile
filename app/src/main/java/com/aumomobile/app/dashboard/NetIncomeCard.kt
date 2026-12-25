package com.aumomobile.app.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Ringkasan laba rugi periode berjalan. */
@Composable
internal fun NetIncomeCard(summary: DashboardSummary) {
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
            color = if (summary.netIncome < 0) AumoColors.Bad else AumoColors.Good,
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
}

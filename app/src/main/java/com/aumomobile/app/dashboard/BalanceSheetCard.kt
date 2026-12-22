package com.aumomobile.app.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Ringkasan neraca: aset, liabilitas, dan ekuitas. */
@Composable
internal fun BalanceSheetCard(summary: DashboardSummary) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = AumoDimens.SpacingLarge)
                .background(AumoColors.Surface)
                .padding(AumoDimens.SpacingLarge),
    ) {
        BalanceLine(
            label = "Total Aset",
            value = summary.totalAssets,
            valueSize = MaterialTheme.typography.titleMedium.fontSize,
            bold = true,
        )
        BalanceLine(
            label = "Total Liabilitas",
            value = summary.totalLiabilities,
            valueSize = MaterialTheme.typography.bodyLarge.fontSize,
            topPadding = 12.dp,
        )
        BalanceLine(
            label = "Total Ekuitas",
            value = summary.totalEquity,
            valueSize = MaterialTheme.typography.bodyLarge.fontSize,
            topPadding = 12.dp,
        )
    }
}

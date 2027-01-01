package com.aumomobile.app.reports.trialbalances

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun TrialBalancesRowItem(row: TrialBalancesRow) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = AumoDimens.SpacingSmall)) {
        Text(
            text = "${row.referenceNumber} - ${row.accountName}",
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.bodySmall.fontSize,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (row.debit > 0) CurrencyFormatter.format(row.debit) else "",
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.bodySmall.fontSize,
            modifier = Modifier.padding(end = AumoDimens.SpacingLarge),
        )
        Text(
            text = if (row.credit > 0) CurrencyFormatter.format(row.credit) else "",
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.bodySmall.fontSize,
        )
    }
}

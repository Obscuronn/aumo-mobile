package com.aumomobile.app.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun CashBankSection(
    title: String,
    entries: List<CashAccountEntry>,
    total: Double,
    totalLabel: String,
) {
    Text(
        text = title,
        color = AumoColors.TextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = MaterialTheme.typography.bodyMedium.fontSize,
        modifier = Modifier.padding(top = 20.dp),
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingSmall),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        entries.forEach { entry ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = AumoDimens.SpacingSmall),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    entry.accountName,
                    color = AumoColors.TextPrimary,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    CurrencyFormatter.format(entry.balance),
                    color = if (entry.balance < 0) AumoColors.Bad else AumoColors.TextPrimary,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                )
            }
        }
    }
    Text(
        text = "$totalLabel: ${CurrencyFormatter.format(total)}",
        color = if (total < 0) AumoColors.Bad else AumoColors.TextMuted,
        fontSize = MaterialTheme.typography.labelSmall.fontSize,
        modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
    )
}

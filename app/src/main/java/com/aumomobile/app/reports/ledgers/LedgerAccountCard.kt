package com.aumomobile.app.reports.ledgers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
internal fun LedgerAccountCard(account: LedgerAccount) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = AumoDimens.SpacingLarge),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
    ) {
        Column(modifier = Modifier.padding(AumoDimens.SpacingLarge)) {
            Text(
                text = "${account.referenceNumber} - ${account.accountName.orEmpty()}",
                color = AumoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )
            Text(
                text = "Saldo Awal: ${CurrencyFormatter.format(account.beginningBalance)}",
                color = AumoColors.TextMuted,
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
            )
            LedgerHeaderRow()
            (account.lines ?: emptyList()).forEach { line -> LedgerLineRow(line) }
            Text(
                text = "Saldo Akhir: ${CurrencyFormatter.format(account.endingBalance)}",
                color = AumoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
            )
        }
    }
}

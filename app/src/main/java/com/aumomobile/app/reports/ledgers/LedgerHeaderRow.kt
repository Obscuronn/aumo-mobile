package com.aumomobile.app.reports.ledgers

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun LedgerHeaderRow() {
    Row(modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingSmall)) {
        Text("Tgl", color = AumoColors.TextMuted, fontSize = MaterialTheme.typography.labelSmall.fontSize, modifier = Modifier.weight(0.7f))
        Text(
            "Keterangan",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(2f),
        )
        Text(
            "Debit",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.3f),
        )
        Text(
            "Kredit",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.3f),
        )
        Text(
            "Saldo",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.4f),
        )
    }
}

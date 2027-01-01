package com.aumomobile.app.reports.ledgers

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

// Backend mengirim EntryDate ISO ("2026-09-15T00:00:00" atau dengan pecahan
// detik); cukup 10 karakter pertama (yyyy-MM-dd) lalu diubah ke dd/MM.
private fun formatDate(iso: String): String =
    if (iso.length >= 10 && iso[4] == '-' && iso[7] == '-') {
        "${iso.substring(8, 10)}/${iso.substring(5, 7)}"
    } else {
        iso
    }

private fun amountOrDash(value: Double): String = if (value > 0) CurrencyFormatter.formatBare(value) else "-"

@Composable
internal fun LedgerLineRow(line: LedgerLine) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = AumoDimens.SpacingSmall)) {
        Text(
            text = formatDate(line.entryDate),
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(0.7f),
        )
        Text(
            text = line.description?.takeIf { it.isNotBlank() } ?: line.transactionNumber.orEmpty(),
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(2f),
        )
        Text(
            text = amountOrDash(line.debit),
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.3f),
        )
        Text(
            text = amountOrDash(line.credit),
            color = AumoColors.TextPrimary,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.3f),
        )
        Text(
            text = CurrencyFormatter.formatBare(line.runningBalance),
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.weight(1.4f),
        )
    }
}

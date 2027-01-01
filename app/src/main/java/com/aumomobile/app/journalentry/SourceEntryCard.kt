package com.aumomobile.app.journalentry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.aumomobile.app.reports.journals.JournalReportEntry
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun SourceEntryCard(entry: JournalReportEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, AumoColors.SurfaceElevated),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(AumoDimens.SpacingLarge),
            verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall),
        ) {
            Text(
                text = "${entry.transactionNumber} \u00B7 ${entry.journalType} \u00B7 ${entry.entryDate.substringBefore("T")}",
                color = AumoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )
            entry.lines.orEmpty().sortedBy { it.lineOrder }.forEach { line ->
                val description =
                    line.lineDescription
                        ?.takeIf { it.isNotBlank() }
                        ?.let { " - $it" }
                        .orEmpty()
                val isDebit = line.debit > 0
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${line.referenceNumber} - ${line.accountName}$description",
                        color = AumoColors.TextSecondary,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text =
                            (if (isDebit) "D " else "K ") +
                                CurrencyFormatter.formatBare(if (isDebit) line.debit else line.credit),
                        color = AumoColors.TextPrimary,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    )
                }
            }
        }
    }
}

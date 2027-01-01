package com.aumomobile.app.reports.journals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun EntryCard(entry: JournalReportEntry) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = AumoDimens.SpacingSmall),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
    ) {
        Column(modifier = Modifier.padding(AumoDimens.SpacingLarge)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = entry.transactionNumber,
                    color = AumoColors.TextPrimary,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatTimestampLabel(entry),
                    color = AumoColors.TextMuted,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    modifier = Modifier.padding(end = AumoDimens.SpacingSmall),
                )
            }

            Spacer(modifier = Modifier.height(AumoDimens.SpacingSmall))

            entry.lines.orEmpty().sortedBy { it.lineOrder }.forEach { line ->
                JournalLineRow(line)
            }
        }
    }
}

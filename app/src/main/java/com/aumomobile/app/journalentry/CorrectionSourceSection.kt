package com.aumomobile.app.journalentry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.reports.journals.JournalReportEntry
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// Dropdown nomor transaksi yang dapat dikoreksi, diikuti card entri terpilih
// yang hanya untuk dibaca.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CorrectionSourceSection(
    entries: List<JournalReportEntry>,
    selected: JournalReportEntry?,
    isLoading: Boolean,
    isPeriodClosed: Boolean,
    onSelect: (JournalReportEntry) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
        if (isPeriodClosed) {
            Text(
                text = "Periode ini sudah ditutup. Entri koreksi dicatat pada tanggal yang Anda pilih di form.",
                color = AumoColors.Bad,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )
        }

        FieldLabel("Entry to Correct")
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.fillMaxWidth(),
        ) {
            val placeholder =
                when {
                    isLoading -> "Memuat..."
                    entries.isEmpty() -> "Belum ada entri yang dapat dikoreksi"
                    else -> "Pilih nomor transaksi"
                }
            OutlinedTextField(
                value = selected?.transactionNumber.orEmpty(),
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(placeholder, color = AumoColors.TextSecondary) },
                trailingIcon = { TablerIcon(TablerIcons.Selector, tint = AumoColors.TextSecondary, size = AumoDimens.IconSmall) },
                colors = journalFieldColors(),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            DropdownMenu(
                expanded = expanded && entries.isNotEmpty(),
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(AumoColors.SurfaceElevated),
            ) {
                entries.forEach { entry ->
                    DropdownMenuItem(
                        text = { Text(entry.transactionNumber, color = AumoColors.TextPrimary) },
                        onClick = {
                            onSelect(entry)
                            expanded = false
                        },
                    )
                }
            }
        }

        if (selected != null) {
            SourceEntryCard(selected)
        }
    }
}

@Composable
private fun SourceEntryCard(entry: JournalReportEntry) {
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

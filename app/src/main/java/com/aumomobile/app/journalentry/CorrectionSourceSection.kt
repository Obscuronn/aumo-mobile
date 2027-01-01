package com.aumomobile.app.journalentry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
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

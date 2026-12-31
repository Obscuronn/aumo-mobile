package com.aumomobile.app.journalentry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens
import java.util.Calendar

/**
 * Kartu Journal Type + Entry Date + Transaction Number.
 * Ketiganya SATU KOLOM (fillMaxWidth masing-masing) sehingga rata kiri
 * konsisten satu sama lain.
 */
@Composable
internal fun JournalDetailsCard(
    journalType: String,
    onJournalTypeChange: (String) -> Unit,
    entryDate: Calendar,
    onEntryDateClick: () -> Unit,
    transactionNumber: String,
    isEditable: Boolean,
    journalTypes: List<String>,
    reason: String?,
    onReasonChange: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, AumoColors.SurfaceElevated),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(AumoDimens.SpacingLarge), verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingLarge)) {
            FieldLabel("Journal Type")
            JournalTypeDropdown(journalType, journalTypes, isEditable, onJournalTypeChange)
            FieldLabel("Entry Date")
            EntryDateField(entryDate, isEditable, onEntryDateClick)

            // --- Transaction Number: teks polos, tanpa kotak/border ---
            FieldLabel("Transaction Number")
            Text(
                text = transactionNumber.ifBlank { "…" },
                color = AumoColors.TextSecondary,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )

            // --- Keterangan koreksi (hanya tipe Correcting) ---
            if (reason != null) {
                FieldLabel("Reason")
                OutlinedTextField(
                    value = reason,
                    onValueChange = onReasonChange,
                    enabled = isEditable,
                    singleLine = true,
                    colors = journalFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

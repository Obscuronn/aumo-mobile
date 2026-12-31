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
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.coa.Account
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun JournalLineCard(
    line: JournalLineDraft,
    accounts: List<Account>,
    isEditable: Boolean,
    canRemove: Boolean,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, AumoColors.SurfaceElevated),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(AumoDimens.SpacingLarge), verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
            // Row 1: Account dropdown & Delete button
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
                LineAccountDropdown(line, accounts, isEditable, Modifier.weight(1f))

                if (isEditable && canRemove) {
                    IconButton(
                        onClick = onRemove,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = AumoColors.Bad.copy(alpha = 0.15f)),
                    ) {
                        TablerIcon(TablerIcons.Trash, tint = AumoColors.Bad, size = 16.dp)
                    }
                }
            }

            // Description
            OutlinedTextField(
                value = line.description,
                onValueChange = { line.description = it },
                enabled = isEditable,
                placeholder = { Text("Description", color = AumoColors.TextSecondary) },
                colors = journalFieldColors(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            // Debit & Credit — dengan pemisah ribuan otomatis
            Row(horizontalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
                ThousandsAmountField(
                    label = "Debit",
                    rawDigits = line.debit,
                    isEditable = isEditable,
                    onValueChange = { line.debit = it },
                    modifier = Modifier.weight(1f),
                )
                ThousandsAmountField(
                    label = "Credit",
                    rawDigits = line.credit,
                    isEditable = isEditable,
                    onValueChange = { line.credit = it },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

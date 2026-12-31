package com.aumomobile.app.periods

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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// Dropdown sederhana untuk memilih salah satu akun yang tersedia dari
// backend (availableCashAndBankAccounts / availableRetainedEarningsAccounts)
// saat membuka periode dalam mode LoadExisting.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountPickerField(
    label: String,
    options: List<AvailableAccount>,
    selected: AvailableAccount?,
    onSelect: (AvailableAccount) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
        Text(label, color = AumoColors.TextSecondary, fontWeight = FontWeight.Bold, fontSize = MaterialTheme.typography.labelSmall.fontSize)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            OutlinedTextField(
                value = selected?.displayLabel ?: "Select an account",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { TablerIcon(TablerIcons.Selector, tint = AumoColors.TextSecondary, size = 14.dp) },
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AumoColors.Background,
                        unfocusedContainerColor = AumoColors.Background,
                        focusedTextColor = AumoColors.TextPrimary,
                        unfocusedTextColor = AumoColors.TextPrimary,
                    ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                if (options.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No accounts available") },
                        onClick = { expanded = false },
                    )
                }
                options.forEach { account ->
                    DropdownMenuItem(
                        text = { Text(account.displayLabel) },
                        onClick = {
                            onSelect(account)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

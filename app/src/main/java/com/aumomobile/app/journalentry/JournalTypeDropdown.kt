package com.aumomobile.app.journalentry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun JournalTypeDropdown(
    journalType: String,
    journalTypes: List<String>,
    isEditable: Boolean,
    onJournalTypeChange: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded && isEditable,
        onExpandedChange = { if (isEditable) expanded = it },
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = journalType,
            onValueChange = {},
            readOnly = true,
            enabled = isEditable,
            trailingIcon = { TablerIcon(TablerIcons.Selector, tint = AumoColors.TextSecondary, size = AumoDimens.IconSmall) },
            colors = journalFieldColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        // DropdownMenu biasa (bukan ExposedDropdownMenuDefaults.DropdownMenu
        // — API itu baru ada di Material3 1.3.0+, project ini masih di 1.2.1
        // lewat compose-bom 2024.05.00).
        DropdownMenu(
            expanded = expanded && isEditable,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(AumoColors.SurfaceElevated),
        ) {
            journalTypes.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = AumoColors.TextPrimary) },
                    onClick = {
                        onJournalTypeChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

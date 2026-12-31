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
import com.aumomobile.app.coa.Account
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LineAccountDropdown(
    line: JournalLineDraft,
    accounts: List<Account>,
    isEditable: Boolean,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel =
        accounts
            .firstOrNull { it.id == line.accountId }
            ?.let { "${it.referenceNumber} - ${it.accountName}" } ?: ""

    ExposedDropdownMenuBox(
        expanded = expanded && isEditable,
        onExpandedChange = { if (isEditable) expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = isEditable,
            placeholder = { Text("Select Account", color = AumoColors.TextSecondary) },
            trailingIcon = { TablerIcon(TablerIcons.Selector, tint = AumoColors.TextSecondary, size = AumoDimens.IconSmall) },
            colors = journalFieldColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        // Popup di-background eksplisit + teks putih terang —
        // warna default popup gelap di atas latar gelap sehingga
        // daftar akun tidak terlihat.
        DropdownMenu(
            expanded = expanded && isEditable,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(AumoColors.SurfaceElevated),
        ) {
            accounts.forEach { account ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${account.referenceNumber} - ${account.accountName}",
                            color = AumoColors.TextPrimary,
                        )
                    },
                    onClick = {
                        line.accountId = account.id
                        expanded = false
                    },
                )
            }
        }
    }
}

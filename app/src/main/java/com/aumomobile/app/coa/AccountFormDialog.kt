package com.aumomobile.app.coa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.ui.components.aumoSwitchColors
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun AccountFormDialog(
    title: String,
    existing: Account?,
    onDismiss: () -> Unit,
    onSave: (referenceNumber: Int, name: String, type: String, isActive: Boolean?) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var refNumber by remember { mutableStateOf(existing?.referenceNumber?.toString() ?: "") }
    var name by remember { mutableStateOf(existing?.accountName ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: CoaAccountTypes.first()) }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AumoColors.Surface,
        title = { Text(title, color = AumoColors.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall),
            ) {
                AccountFormFields(
                    refNumber = refNumber,
                    onRefNumberChange = { refNumber = it },
                    name = name,
                    onNameChange = { name = it },
                    type = type,
                    onTypeChange = { type = it },
                )
                if (existing != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Active", color = AumoColors.TextPrimary, modifier = Modifier.weight(1f))
                        Switch(checked = isActive, onCheckedChange = { isActive = it }, colors = aumoSwitchColors())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val refNumberInt = refNumber.toIntOrNull() ?: return@TextButton
                    onSave(refNumberInt, name, type, if (existing != null) isActive else null)
                },
            ) {
                Text("Save", color = AumoColors.Primary)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    // Backend will reject (400) if the account already has journal
                    // entries — the message (prompting to set to Inactive via the
                    // toggle above) will automatically appear via errorMessage.
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = AumoColors.Bad)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = AumoColors.TextMuted)
                }
            }
        },
    )
}

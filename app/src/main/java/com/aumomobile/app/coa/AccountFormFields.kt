package com.aumomobile.app.coa

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun AccountFormFields(
    refNumber: String,
    onRefNumberChange: (String) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    type: String,
    onTypeChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = refNumber,
        onValueChange = { onRefNumberChange(it.filter(Char::isDigit)) },
        label = { Text("Reference Number (e.g., 101)") },
        singleLine = true,
        colors = coaFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("Account Name") },
        singleLine = true,
        colors = coaFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
    AccountTypeDropdown(selected = type, onSelect = onTypeChange)
}

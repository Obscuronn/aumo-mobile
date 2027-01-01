package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.components.AumoDatePickerDialog
import com.aumomobile.app.ui.components.SnackbarMessageHost
import com.aumomobile.app.ui.theme.AumoTheme

@Composable
internal fun JournalEntryRoute(
    viewModel: JournalEntryViewModel,
    entryId: Int?,
    onFinish: () -> Unit,
) {
    val errorMessage = viewModel.errorMessage
    var confirmationMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    JournalEntryCloseEffects(viewModel, { confirmationMessage = it }, onFinish)

    AumoTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            JournalEntryFormHost(viewModel, entryId, { showDatePicker = true }, onFinish)
            SnackbarMessageHost(
                message = confirmationMessage ?: errorMessage,
                onConsumed = {
                    if (confirmationMessage != null) confirmationMessage = null else viewModel.clearError()
                },
            )
        }

        if (showDatePicker) {
            AumoDatePickerDialog(
                initial = viewModel.entryDate,
                onDismiss = { showDatePicker = false },
                onConfirm = { picked ->
                    viewModel.setEntryDate(picked)
                    showDatePicker = false
                },
            )
        }
    }
}

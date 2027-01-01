package com.aumomobile.app.journalentry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay

private const val CLOSE_DELAY_MS = 1_200L

// Menampilkan konfirmasi setelah simpan/update, lalu menutup layar.
@Composable
internal fun JournalEntryCloseEffects(
    viewModel: JournalEntryViewModel,
    onConfirmation: (String) -> Unit,
    onFinish: () -> Unit,
) {
    val saveResult = viewModel.saveResult
    val updateResult = viewModel.updateResult

    // LaunchedEffect agar finish() hanya berjalan SEKALI saat sinyal
    // berubah, bukan berulang di setiap recomposition (mis. tiap
    // ketikan di baris lain me-recompose seluruh layar ini).
    LaunchedEffect(saveResult) {
        if (saveResult != null) {
            onConfirmation(
                if (viewModel.isCorrecting) {
                    "Correcting entry ${saveResult.transactionNumber.orEmpty()} saved"
                } else {
                    "Entry saved"
                },
            )
            delay(CLOSE_DELAY_MS)
            onFinish()
        }
    }
    LaunchedEffect(updateResult) {
        if (updateResult == true) {
            onConfirmation("Entry updated")
            delay(CLOSE_DELAY_MS)
            onFinish()
        }
    }
}

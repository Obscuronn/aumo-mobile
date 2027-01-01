package com.aumomobile.app.journalentry

import androidx.compose.runtime.Composable

// Menghubungkan state ViewModel ke JournalEntryScreen.
@Composable
internal fun JournalEntryFormHost(
    viewModel: JournalEntryViewModel,
    entryId: Int?,
    onPickDate: () -> Unit,
    onFinish: () -> Unit,
) {
    val isEditable = !viewModel.isLocked
    val isClosing = viewModel.saveResult != null || viewModel.updateResult == true

    JournalEntryScreen(
        pageTitle =
            when {
                viewModel.isCorrecting -> "Correcting Entry"
                viewModel.journalType == "Adjusting" ->
                    if (entryId != null) "Edit Adjusting Entry" else "Adjusting Entry"
                entryId != null -> "Edit Journal Entry"
                else -> "Journal Entry"
            },
        journalType = viewModel.journalType,
        onJournalTypeChange = { viewModel.setJournalType(it) },
        entryDate = viewModel.entryDate,
        onEntryDateClick = { onPickDate() },
        transactionNumber = viewModel.transactionNumber,
        isLocked = viewModel.isLocked,
        isEditable = isEditable,
        lines = viewModel.lines,
        accounts = viewModel.accounts,
        onAddLine = { viewModel.addLine() },
        onRemoveLine = { viewModel.removeLine(it) },
        isEditingMode = entryId != null,
        submitButtonText = if (entryId == null) "Save" else "Update",
        onCancel = onFinish,
        // Tolak submit ulang selama layar menunggu ditutup,
        // supaya ketukan ganda tidak membuat entri duplikat.
        onSubmit = { if (!isClosing) viewModel.save() },
        notice =
            viewModel.correctingSource?.let {
                "Correcting entry baru atas ${it.transactionNumber}. Entri asli tidak diubah. " +
                    "Isi ayat jurnal koreksi pada Transaction Lines, lalu simpan."
            },
        journalTypes = viewModel.journalTypeOptions,
        reason = if (viewModel.isCorrecting) viewModel.correctionReason else null,
        onReasonChange = { viewModel.updateCorrectionReason(it) },
        correctionSection =
            if (viewModel.isCorrecting) {
                {
                    CorrectionSourceSection(
                        entries = viewModel.correctableEntries,
                        selected = viewModel.correctingSource,
                        isLoading = viewModel.isLoadingCorrectable,
                        isPeriodClosed = viewModel.isCorrectingPeriodClosed,
                        onSelect = { viewModel.selectCorrectingSource(it) },
                    )
                }
            } else {
                null
            },
    )
}

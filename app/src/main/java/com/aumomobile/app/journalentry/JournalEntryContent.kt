package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.coa.Account
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun JournalEntryContent(
    isLocked: Boolean,
    notice: String?,
    detailsCard: @Composable () -> Unit,
    correctionSection: (@Composable () -> Unit)?,
    isEditable: Boolean,
    lines: List<JournalLineDraft>,
    accounts: List<Account>,
    onAddLine: () -> Unit,
    onRemoveLine: (JournalLineDraft) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(AumoDimens.SpacingLarge),
        verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingLarge),
    ) {
        if (isLocked) item { LockedPeriodWarning() }
        if (notice != null) item { InfoNotice(notice) }
        item { detailsCard() }
        if (correctionSection != null) item { correctionSection() }
        item { TransactionLinesHeader(isEditable, onAddLine) }
        items(lines) { line ->
            JournalLineCard(
                line = line,
                accounts = accounts,
                isEditable = isEditable,
                canRemove = lines.size > 1,
                onRemove = { onRemoveLine(line) },
            )
        }
    }
}

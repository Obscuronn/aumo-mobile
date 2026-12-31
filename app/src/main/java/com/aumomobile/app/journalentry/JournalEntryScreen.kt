package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.coa.Account
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens
import java.util.Calendar

/**
 * Halaman Journal Entry. Susunan kotak Journal Type / Entry Date / Transaction
 * Number sengaja dibuat SATU KOLOM penuh (bukan sejajar horizontal) supaya
 * semua kotak rata kiri konsisten.
 */
@Composable
fun JournalEntryScreen(
    pageTitle: String,
    journalType: String,
    onJournalTypeChange: (String) -> Unit,
    entryDate: Calendar,
    onEntryDateClick: () -> Unit,
    transactionNumber: String,
    isLocked: Boolean,
    isEditable: Boolean,
    lines: List<JournalLineDraft>,
    accounts: List<Account>,
    onAddLine: () -> Unit,
    onRemoveLine: (JournalLineDraft) -> Unit,
    isEditingMode: Boolean,
    submitButtonText: String,
    onCancel: () -> Unit,
    onSubmit: () -> Unit,
    notice: String? = null,
    journalTypes: List<String>,
    reason: String? = null,
    onReasonChange: (String) -> Unit = {},
    correctionSection: (@Composable () -> Unit)? = null,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = pageTitle,
                color = AumoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                modifier = Modifier.padding(AumoDimens.SpacingLarge, AumoDimens.SpacingLarge, AumoDimens.SpacingLarge, 0.dp),
            )
            JournalEntryContent(
                isLocked = isLocked,
                notice = notice,
                detailsCard = {
                    JournalDetailsCard(
                        journalType,
                        onJournalTypeChange,
                        entryDate,
                        onEntryDateClick,
                        transactionNumber,
                        isEditable,
                        journalTypes,
                        reason,
                        onReasonChange,
                    )
                },
                correctionSection = correctionSection,
                isEditable = isEditable,
                lines = lines,
                accounts = accounts,
                onAddLine = onAddLine,
                onRemoveLine = onRemoveLine,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            BottomActionBar(isEditingMode, submitButtonText, onCancel, onSubmit)
        }
    }
}

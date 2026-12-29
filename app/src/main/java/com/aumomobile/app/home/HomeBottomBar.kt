package com.aumomobile.app.home

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
private fun NavIcon(
    glyph: String,
    label: String,
) {
    TablerIcon(
        glyph,
        modifier = Modifier.clearAndSetSemantics { contentDescription = label },
        size = AumoDimens.IconStandard,
    )
}

/** Bottom app bar halaman Home; Journal Entry sebagai FAB. */
@Composable
internal fun HomeBottomBar(
    onPeriodsClick: () -> Unit,
    onCoaClick: () -> Unit,
    onJournalEntryClick: () -> Unit,
    onGeneralJournalClick: () -> Unit,
    onReportsClick: () -> Unit,
) {
    BottomAppBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        actions = {
            IconButton(onClick = onPeriodsClick) {
                NavIcon(TablerIcons.Calendar, "Periods")
            }
            IconButton(onClick = onCoaClick) {
                NavIcon(TablerIcons.GitFork, "COA")
            }
            IconButton(onClick = onGeneralJournalClick) {
                NavIcon(TablerIcons.Book, "General Journal")
            }
            IconButton(onClick = onReportsClick) {
                NavIcon(TablerIcons.ReportAnalytics, "Reports")
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onJournalEntryClick) {
                NavIcon(TablerIcons.FilePlus, "Journal Entry")
            }
        },
    )
}

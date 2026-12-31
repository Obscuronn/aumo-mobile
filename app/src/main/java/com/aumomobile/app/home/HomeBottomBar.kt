package com.aumomobile.app.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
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

/** Toolbar kapsul melayang di Home: lima tombol berjarak sama, Journal Entry di tengah. */
@Composable
internal fun HomeBottomBar(
    onPeriodsClick: () -> Unit,
    onCoaClick: () -> Unit,
    onJournalEntryClick: () -> Unit,
    onGeneralJournalClick: () -> Unit,
    onReportsClick: () -> Unit,
) {
    // Semua tombol berukuran sama agar jarak antarikon seragam.
    val slot = Modifier.padding(horizontal = AumoDimens.SpacingSmall)

    HorizontalFloatingToolbar(
        expanded = true,
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .padding(bottom = AumoDimens.SpacingLarge),
        colors =
            FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = AumoColors.SurfaceElevated,
                toolbarContentColor = AumoColors.TextPrimary,
            ),
    ) {
        IconButton(onClick = onPeriodsClick, modifier = slot) {
            NavIcon(TablerIcons.Calendar, "Periods")
        }
        IconButton(onClick = onCoaClick, modifier = slot) {
            NavIcon(TablerIcons.GitFork, "COA")
        }
        FilledIconButton(
            onClick = onJournalEntryClick,
            modifier = slot,
            colors =
                IconButtonDefaults.filledIconButtonColors(
                    containerColor = AumoColors.Primary,
                    contentColor = AumoColors.TextPrimary,
                ),
        ) {
            NavIcon(TablerIcons.FilePlus, "Journal Entry")
        }
        IconButton(onClick = onGeneralJournalClick, modifier = slot) {
            NavIcon(TablerIcons.Book, "General Journal")
        }
        IconButton(onClick = onReportsClick, modifier = slot) {
            NavIcon(TablerIcons.ReportAnalytics, "Reports")
        }
    }
}

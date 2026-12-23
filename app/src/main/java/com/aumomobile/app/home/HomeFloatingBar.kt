package com.aumomobile.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Floating bar berbentuk kapsul, khusus halaman Home. */
@Composable
internal fun HomeFloatingBar(
    onPeriodsClick: () -> Unit,
    onCoaClick: () -> Unit,
    onJournalEntryClick: () -> Unit,
    onGeneralJournalClick: () -> Unit,
    onReportsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(100.dp)

    // Tinggi Box mencakup seluruh tombol tengah, sehingga tidak terpotong dan tetap bisa ditekan.
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AumoDimens.ScreenPadding, vertical = AumoDimens.SpacingSmall),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = JournalEntryButtonSize / 2)
                    .clip(shape)
                    .background(AumoColors.SurfaceElevated)
                    .border(1.dp, AumoColors.TextPrimary.copy(0.06f), shape)
                    .padding(AumoDimens.SpacingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavSlot(HomeNavItem("Periods", TablerIcons.Calendar, onPeriodsClick), Modifier.weight(1f))
            NavSlot(HomeNavItem("COA", TablerIcons.GitFork, onCoaClick), Modifier.weight(1f))
            Spacer(Modifier.width(JournalEntryButtonSize))
            NavSlot(HomeNavItem("General Journal", TablerIcons.Book, onGeneralJournalClick), Modifier.weight(1f))
            NavSlot(HomeNavItem("Reports", TablerIcons.ReportAnalytics, onReportsClick), Modifier.weight(1f))
        }
        JournalEntryButton(onClick = onJournalEntryClick, modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun NavSlot(
    item: HomeNavItem,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(AumoDimens.ButtonHeight)
                .clickable(role = Role.Button, onClick = item.onClick)
                .semantics { contentDescription = item.label },
        contentAlignment = Alignment.Center,
    ) {
        TablerIcon(
            item.icon,
            modifier = Modifier.clearAndSetSemantics {},
            tint = AumoColors.TextPrimary,
            size = AumoDimens.IconSmall,
        )
    }
}

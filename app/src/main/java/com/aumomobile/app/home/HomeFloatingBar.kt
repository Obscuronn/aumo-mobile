package com.aumomobile.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(100.dp)
    val leftItems =
        listOf(
            HomeNavItem("Periods", TablerIcons.Calendar, onPeriodsClick),
            HomeNavItem("COA", TablerIcons.GitFork, onCoaClick),
        )

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = AumoDimens.ScreenPadding, vertical = AumoDimens.SpacingSmall)
                .clip(shape)
                .background(AumoColors.SurfaceElevated)
                .border(1.dp, AumoColors.TextPrimary.copy(0.06f), shape)
                .padding(AumoDimens.SpacingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leftItems.forEach { item -> NavSlot(item, Modifier.weight(1f)) }
        JournalEntryButton(onClick = onJournalEntryClick)
        // Slot General Journal dan Reports diisi pada butir 12.
        Spacer(Modifier.weight(2f))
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
                .height(48.dp)
                .clickable(onClick = item.onClick),
        contentAlignment = Alignment.Center,
    ) {
        TablerIcon(item.icon, tint = AumoColors.TextPrimary, size = AumoDimens.IconSmall)
    }
}

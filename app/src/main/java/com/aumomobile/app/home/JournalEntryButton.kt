package com.aumomobile.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors

internal val JournalEntryButtonSize = 64.dp

/** Tombol utama Journal Entry di tengah floating bar. */
@Composable
internal fun JournalEntryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(JournalEntryButtonSize)
                .clip(CircleShape)
                .background(AumoColors.Primary)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = "Journal Entry" },
        contentAlignment = Alignment.Center,
    ) {
        TablerIcon(
            TablerIcons.FilePlus,
            modifier = Modifier.clearAndSetSemantics {},
            tint = Color.White,
            size = 28.dp,
        )
    }
}

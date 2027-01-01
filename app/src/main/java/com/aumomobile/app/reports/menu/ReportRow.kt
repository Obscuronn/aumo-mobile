package com.aumomobile.app.reports.menu

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun ReportRow(item: ReportMenuItem) {
    ListItem(
        headlineContent = { Text(item.title) },
        leadingContent = { Icon(item.icon, contentDescription = null) },
        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
        colors =
            ListItemDefaults.colors(
                containerColor = AumoColors.Surface,
                headlineColor = AumoColors.TextPrimary,
                leadingIconColor = AumoColors.Primary,
                trailingIconColor = AumoColors.TextMuted,
            ),
        modifier = Modifier.clickable(onClick = item.onClick),
    )
}

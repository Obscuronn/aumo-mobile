package com.aumomobile.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun HomeTopBar(
    isDbConnected: Boolean,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = AumoDimens.ScreenPadding, vertical = AumoDimens.SpacingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Aumo Finance",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = AumoColors.TextPrimary,
            )
            Spacer(Modifier.height(2.dp))
            ConnectionBadge(isDbConnected)
        }

        Box(
            Modifier
                .size(AumoDimens.ButtonHeight)
                .clip(CircleShape)
                .background(AumoColors.SurfaceElevated)
                .border(1.dp, AumoColors.TextPrimary.copy(0.06f), CircleShape)
                .clickable(role = Role.Button, onClick = onSettingsClick)
                .semantics { contentDescription = "Settings" },
            contentAlignment = Alignment.Center,
        ) {
            TablerIcon(
                TablerIcons.Settings,
                modifier = Modifier.clearAndSetSemantics {},
                tint = AumoColors.TextPrimary,
                size = AumoDimens.IconSmall,
            )
        }
    }
}

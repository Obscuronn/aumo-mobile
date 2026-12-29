package com.aumomobile.app.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeTopBar(
    isDbConnected: Boolean,
    onSettingsClick: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                "Aumo Finance",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            )
        },
        actions = {
            ConnectionBadge(isDbConnected)
            FilledTonalIconButton(
                onClick = onSettingsClick,
                colors =
                    IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = AumoColors.SurfaceElevated,
                        contentColor = AumoColors.TextPrimary,
                    ),
                modifier = Modifier.padding(horizontal = AumoDimens.SpacingSmall),
            ) {
                TablerIcon(
                    TablerIcons.Settings,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = "Settings" },
                    size = AumoDimens.IconSmall,
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = AumoColors.Background,
                titleContentColor = AumoColors.TextPrimary,
            ),
    )
}

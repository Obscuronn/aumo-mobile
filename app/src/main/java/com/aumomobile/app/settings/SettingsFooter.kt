package com.aumomobile.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aumomobile.app.BuildConfig
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun SettingsFooter() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall),
    ) {
        HorizontalDivider(color = AumoColors.Border)
        Text(
            text = "Versi ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
        )
        Text(
            text = "\u00A9 ${BuildConfig.BUILD_YEAR} Obscuronn",
            color = AumoColors.TextMuted,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.padding(bottom = AumoDimens.SpacingSmall),
        )
    }
}

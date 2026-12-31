package com.aumomobile.app.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.R
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun LoginHeader() {
    Image(
        painter = painterResource(id = R.drawable.app_logo),
        contentDescription = null,
        modifier = Modifier.size(88.dp),
    )
    Text(
        text = "Aumo Finance",
        color = AumoColors.TextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = MaterialTheme.typography.headlineSmall.fontSize,
        modifier = Modifier.padding(top = AumoDimens.SpacingLarge),
    )
    Text(
        text = "Kelola pembukuan keuangan Anda",
        color = AumoColors.TextMuted,
        fontSize = MaterialTheme.typography.bodySmall.fontSize,
        modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
    )
}

package com.aumomobile.app.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors

/** Status koneksi server; titiknya berkedip selama server belum siap. */
@Composable
internal fun ConnectionBadge(isDbConnected: Boolean) {
    val infinite = rememberInfiniteTransition(label = "blink")
    val blinkAlpha by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "blink",
    )

    AssistChip(
        // Penanda status saja, tanpa aksi.
        onClick = {},
        label = {
            Text(
                text = if (isDbConnected) "Connected" else "Waking up server...",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        },
        leadingIcon = {
            Badge(
                modifier = Modifier.alpha(if (isDbConnected) 1f else blinkAlpha),
                containerColor = if (isDbConnected) AumoColors.ConnectedDot else AumoColors.WakingDot,
            )
        },
        colors =
            AssistChipDefaults.assistChipColors(
                containerColor = if (isDbConnected) AumoColors.ConnectedContainer else AumoColors.WakingContainer,
                labelColor = if (isDbConnected) AumoColors.ConnectedText else AumoColors.WakingText,
            ),
        border =
            BorderStroke(
                1.dp,
                if (isDbConnected) AumoColors.ConnectedOutline.copy(0.5f) else AumoColors.WakingOutline,
            ),
    )
}

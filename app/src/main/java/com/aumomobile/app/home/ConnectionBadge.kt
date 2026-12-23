package com.aumomobile.app.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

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

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(RoundedCornerShape(100.dp))
                .background(if (isDbConnected) Color(0xFFDCFCE7) else Color(0xFFFFF8E1))
                .border(1.dp, if (isDbConnected) Color(0xFF86EFAC).copy(0.5f) else Color(0xFFFFE082), RoundedCornerShape(100.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .alpha(if (isDbConnected) 1f else blinkAlpha)
                .clip(CircleShape)
                .background(if (isDbConnected) Color(0xFF16A34A) else Color(0xFFFFC107)),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (isDbConnected) "Connected" else "Waking up server...",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isDbConnected) Color(0xFF15803D) else Color(0xFF8D6E00),
        )
    }
}

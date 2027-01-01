package com.aumomobile.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun AumoTheme(content: @Composable () -> Unit) {
    // Aplikasi ini satu tema saja (dark, matte) — tidak mengikuti tema sistem.
    MaterialTheme(
        colorScheme = AumoDarkScheme,
        typography = AumoTypography,
        content = content,
    )
}

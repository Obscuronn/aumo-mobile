package com.aumomobile.app.ui.components

import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import com.aumomobile.app.ui.theme.AumoColors

// Warna Switch bersama. Keadaan mati dibuat terang supaya kontras di latar gelap.
@Composable
fun aumoSwitchColors() =
    SwitchDefaults.colors(
        checkedThumbColor = AumoColors.TextPrimary,
        checkedTrackColor = AumoColors.Primary,
        uncheckedThumbColor = AumoColors.TextSecondary,
        uncheckedTrackColor = AumoColors.SurfaceElevated,
        uncheckedBorderColor = AumoColors.TextMuted,
    )

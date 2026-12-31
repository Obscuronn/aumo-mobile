package com.aumomobile.app.coa

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun coaFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = AumoColors.Background,
        unfocusedContainerColor = AumoColors.Background,
        focusedTextColor = AumoColors.TextPrimary,
        unfocusedTextColor = AumoColors.TextPrimary,
        focusedBorderColor = AumoColors.Primary,
        unfocusedBorderColor = AumoColors.SurfaceElevated,
        unfocusedPlaceholderColor = AumoColors.TextMuted,
        focusedPlaceholderColor = AumoColors.TextMuted,
    )

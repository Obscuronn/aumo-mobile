package com.aumomobile.app.periods

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun dialogFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = AumoColors.Background,
        unfocusedContainerColor = AumoColors.Background,
        disabledContainerColor = AumoColors.Background,
        focusedTextColor = AumoColors.TextPrimary,
        unfocusedTextColor = AumoColors.TextPrimary,
        disabledTextColor = AumoColors.TextSecondary,
        focusedBorderColor = AumoColors.Primary,
        unfocusedBorderColor = AumoColors.SurfaceElevated,
        disabledBorderColor = AumoColors.SurfaceElevated,
    )

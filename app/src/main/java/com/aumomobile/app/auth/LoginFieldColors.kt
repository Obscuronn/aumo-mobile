package com.aumomobile.app.auth

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun loginFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = AumoColors.TextPrimary,
        unfocusedTextColor = AumoColors.TextPrimary,
        focusedContainerColor = AumoColors.Background,
        unfocusedContainerColor = AumoColors.Background,
        focusedBorderColor = AumoColors.Border,
        unfocusedBorderColor = AumoColors.Border,
        unfocusedPlaceholderColor = AumoColors.TextMuted,
        focusedPlaceholderColor = AumoColors.TextMuted,
    )

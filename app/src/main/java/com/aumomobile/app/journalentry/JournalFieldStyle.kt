package com.aumomobile.app.journalentry

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun FieldLabel(text: String) {
    Text(
        text = text,
        color = AumoColors.TextSecondary,
        fontWeight = FontWeight.Bold,
        fontSize = MaterialTheme.typography.labelSmall.fontSize,
    )
}

@Composable
internal fun journalFieldColors() =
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

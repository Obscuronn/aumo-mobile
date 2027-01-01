package com.aumomobile.app.reports.financials

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
fun ReportDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
        color = AumoColors.Border,
    )
}

/** Kotak informasi singkat, dipakai mis. saat periode belum ditutup. */
@Composable
fun ReportInfoNote(text: String) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingLarge),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = AumoColors.SurfaceElevated),
    ) {
        Text(
            text = text,
            color = AumoColors.TextSecondary,
            fontSize = MaterialTheme.typography.bodySmall.fontSize,
            modifier = Modifier.padding(AumoDimens.SpacingLarge),
        )
    }
}

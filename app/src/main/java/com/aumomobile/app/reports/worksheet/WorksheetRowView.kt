package com.aumomobile.app.reports.worksheet

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun WorksheetRowView(
    cells: List<String>,
    isHeader: Boolean,
) {
    Row {
        cells.forEachIndexed { index, text ->
            Text(
                text = text,
                color = if (isHeader) AumoColors.Primary else AumoColors.TextPrimary,
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                fontSize = MaterialTheme.typography.labelMedium.fontSize,
                modifier =
                    Modifier
                        .width(if (index == 0) 140.dp else 110.dp)
                        .padding(horizontal = AumoDimens.SpacingLarge, vertical = AumoDimens.SpacingSmall),
            )
        }
    }
}

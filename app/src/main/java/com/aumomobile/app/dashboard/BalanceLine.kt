package com.aumomobile.app.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors

@Composable
internal fun BalanceLine(
    label: String,
    value: Double,
    valueSize: TextUnit,
    bold: Boolean = false,
    topPadding: Dp = 0.dp,
) {
    Column(modifier = Modifier.padding(top = topPadding)) {
        Text(label, color = AumoColors.TextMuted, fontSize = MaterialTheme.typography.labelSmall.fontSize)
        Text(
            text = CurrencyFormatter.format(value),
            color = if (value < 0) AumoColors.Bad else AumoColors.TextPrimary,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            fontSize = valueSize,
        )
    }
}

package com.aumomobile.app.periods

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun PeriodCard(
    period: Period,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onCloseRequest: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, if (isSelected) AumoColors.Primary else AumoColors.SurfaceElevated),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(AumoDimens.SpacingLarge)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = period.periodName,
                    color = AumoColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                )
                Badge(
                    containerColor = if (period.isClosed) AumoColors.Bad else AumoColors.Good,
                    contentColor = AumoColors.TextPrimary,
                ) {
                    Text(
                        text = if (period.isClosed) "Closed" else "Open",
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    )
                }
            }

            Spacer(modifier = Modifier.height(AumoDimens.SpacingSmall))
            Text(
                text = "${period.startDate.take(10)} \u2013 ${period.endDate.take(10)}",
                color = AumoColors.TextSecondary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )

            Spacer(modifier = Modifier.height(AumoDimens.SpacingSmall))
            Row(horizontalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
                ActionChip(
                    icon = TablerIcons.Eye,
                    label = if (isSelected) "Viewing" else "View",
                    tint = if (isSelected) AumoColors.Primary else AumoColors.TextSecondary,
                    onClick = onSelect,
                )
                if (!period.isClosed) {
                    ActionChip(icon = TablerIcons.Lock, label = "Close", tint = AumoColors.Bad, onClick = onCloseRequest)
                }
            }
        }
    }
}

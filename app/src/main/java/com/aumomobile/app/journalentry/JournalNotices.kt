package com.aumomobile.app.journalentry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// Catatan informasi netral (mis. petunjuk tipe Correcting).
@Composable
internal fun InfoNotice(text: String) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, AumoColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(AumoDimens.SpacingLarge, AumoDimens.SpacingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TablerIcon(TablerIcons.Edit, tint = AumoColors.TextMuted, size = 16.dp)
            Spacer(modifier = Modifier.width(AumoDimens.SpacingSmall))
            Text(
                text = text,
                color = AumoColors.TextSecondary,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )
        }
    }
}

@Composable
internal fun LockedPeriodWarning() {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = AumoColors.Surface),
        border = BorderStroke(1.dp, AumoColors.Bad),
    ) {
        Row(
            modifier = Modifier.padding(AumoDimens.SpacingLarge, AumoDimens.SpacingSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TablerIcon(TablerIcons.AlertTriangle, tint = AumoColors.Bad, size = 16.dp)
            Spacer(modifier = Modifier.width(AumoDimens.SpacingSmall))
            Text(
                text = "This entry falls in a closed accounting period and cannot be modified.",
                color = AumoColors.Bad,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
            )
        }
    }
}

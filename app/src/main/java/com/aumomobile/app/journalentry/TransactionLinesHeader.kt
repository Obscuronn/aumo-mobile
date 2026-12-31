package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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

@Composable
internal fun TransactionLinesHeader(
    isEditable: Boolean,
    onAddLine: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Transaction Lines",
            color = AumoColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
        )
        if (isEditable) {
            Button(
                onClick = onAddLine,
                colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Primary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.heightIn(min = AumoDimens.ButtonHeight),
            ) {
                TablerIcon(TablerIcons.Plus, tint = AumoColors.TextPrimary, size = 14.dp)
                Spacer(modifier = Modifier.width(AumoDimens.SpacingSmall))
                Text(
                    "Add Line",
                    color = AumoColors.TextPrimary,
                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                )
            }
        }
    }
}

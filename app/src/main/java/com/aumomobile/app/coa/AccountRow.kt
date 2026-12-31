package com.aumomobile.app.coa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.core.CurrencyFormatter
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountRow(
    account: Account,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = AumoDimens.SpacingSmall),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AumoDimens.SpacingLarge),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${account.referenceNumber} - ${account.accountName}",
                    color = AumoColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                )
                Text(
                    text = account.type,
                    color = AumoColors.TextMuted,
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.format(account.balance),
                    color = AumoColors.TextPrimary,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                )
                if (!account.isActive) {
                    Text(
                        text = "Nonaktif",
                        color = AumoColors.Bad,
                        fontSize = MaterialTheme.typography.labelSmall.fontSize,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
    }
}

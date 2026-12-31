package com.aumomobile.app.periods

import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon

@Composable
internal fun ActionChip(
    icon: String,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = { TablerIcon(icon, size = 14.dp) },
        colors =
            AssistChipDefaults.assistChipColors(
                containerColor = tint.copy(alpha = 0.15f),
                labelColor = tint,
                leadingIconContentColor = tint,
            ),
        border = null,
    )
}

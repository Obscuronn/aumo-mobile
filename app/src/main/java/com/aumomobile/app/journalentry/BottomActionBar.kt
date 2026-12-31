package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun BottomActionBar(
    isEditingMode: Boolean,
    submitButtonText: String,
    onCancel: () -> Unit,
    onSubmit: () -> Unit,
) {
    BottomAppBar(
        containerColor = AumoColors.Surface,
        contentPadding = PaddingValues(horizontal = AumoDimens.SpacingLarge),
        // Inset sistem sudah diterapkan oleh Scaffold.
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
            if (isEditingMode) {
                TextButton(
                    onClick = onCancel,
                    colors =
                        ButtonDefaults.textButtonColors(
                            containerColor = AumoColors.SurfaceElevated,
                            contentColor = AumoColors.TextSecondary,
                        ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = AumoDimens.ButtonHeight),
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Good),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).heightIn(min = AumoDimens.ButtonHeight),
            ) {
                Text(submitButtonText, color = AumoColors.TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

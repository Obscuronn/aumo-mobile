package com.aumomobile.app.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun LoginButtons(
    isLoading: Boolean,
    onLoginClick: () -> Unit,
    showBiometricLoginButton: Boolean,
    onBiometricLoginClick: () -> Unit,
) {
    Button(
        onClick = onLoginClick,
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Primary),
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp).heightIn(min = AumoDimens.ButtonHeight),
    ) {
        Text(if (isLoading) "Memproses..." else "Masuk", fontSize = MaterialTheme.typography.bodyMedium.fontSize)
    }

    if (showBiometricLoginButton) {
        Button(
            onClick = onBiometricLoginClick,
            colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Background),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = AumoDimens.SpacingSmall,
                    ).heightIn(min = AumoDimens.ButtonHeight),
        ) {
            Text(
                "\uD83D\uDD12  Masuk dengan biometrik",
                color = AumoColors.TextPrimary,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize,
            )
        }
    }
}

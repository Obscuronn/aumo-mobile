package com.aumomobile.app.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun LoginOptions(
    keepSignedIn: Boolean,
    onKeepSignedInChange: (Boolean) -> Unit,
    showBiometricSetupCheckbox: Boolean,
    biometricSetupChecked: Boolean,
    onBiometricSetupChange: (Boolean) -> Unit,
    errorMessage: String?,
) {
    LoginCheckboxRow(
        label = "Ingat saya di perangkat ini",
        checked = keepSignedIn,
        onCheckedChange = onKeepSignedInChange,
        modifier = Modifier.padding(top = 18.dp),
    )

    if (showBiometricSetupCheckbox) {
        LoginCheckboxRow(
            label = "Masuk dengan biometrik lain kali",
            checked = biometricSetupChecked,
            onCheckedChange = onBiometricSetupChange,
            modifier = Modifier.padding(top = AumoDimens.SpacingSmall),
        )
    }

    if (errorMessage != null) {
        Text(
            text = errorMessage,
            color = AumoColors.Bad,
            fontSize = MaterialTheme.typography.labelSmall.fontSize,
            modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingSmall),
        )
    }
}

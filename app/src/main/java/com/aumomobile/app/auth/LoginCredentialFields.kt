package com.aumomobile.app.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun LoginCredentialFields(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
) {
    Text("Email", color = AumoColors.TextMuted, fontSize = MaterialTheme.typography.labelSmall.fontSize)
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        placeholder = { Text("admin@email.com") },
        singleLine = true,
        colors = loginFieldColors(),
        modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingSmall),
    )

    Text(
        "Password",
        color = AumoColors.TextMuted,
        fontSize = MaterialTheme.typography.labelSmall.fontSize,
        modifier = Modifier.padding(top = AumoDimens.SpacingLarge),
    )
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        placeholder = { Text("••••••••") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        colors = loginFieldColors(),
        modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingSmall),
    )
}

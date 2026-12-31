package com.aumomobile.app.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/** Halaman login (email, kata sandi, biometrik). */
@Composable
fun LoginScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    keepSignedIn: Boolean,
    onKeepSignedInChange: (Boolean) -> Unit,
    showBiometricSetupCheckbox: Boolean,
    biometricSetupChecked: Boolean,
    onBiometricSetupChange: (Boolean) -> Unit,
    showBiometricLoginButton: Boolean,
    onBiometricLoginClick: () -> Unit,
    errorMessage: String?,
    isLoading: Boolean,
    onLoginClick: () -> Unit,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AumoDimens.ScreenPadding)
                    .padding(top = 72.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoginHeader()

            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 40.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    LoginCredentialFields(email, onEmailChange, password, onPasswordChange)
                    LoginOptions(
                        keepSignedIn,
                        onKeepSignedInChange,
                        showBiometricSetupCheckbox,
                        biometricSetupChecked,
                        onBiometricSetupChange,
                        errorMessage,
                    )
                    LoginButtons(isLoading, onLoginClick, showBiometricLoginButton, onBiometricLoginClick)
                }
            }
        }
    }
}

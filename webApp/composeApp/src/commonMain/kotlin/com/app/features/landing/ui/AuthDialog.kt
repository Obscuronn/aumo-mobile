package com.app.features.landing.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.app.features.auth.AuthConstants
import com.app.features.auth.ui.AuthMode
import com.app.features.auth.ui.LoginScreen
import com.app.features.auth.ui.RegisterScreen
import com.app.features.auth.ui.components.AuthFormSkeleton

val LocalGoogleClientId = compositionLocalOf { AuthConstants.GOOGLE_CLIENT_ID }

@Composable
fun AuthDialog(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    authMode: AuthMode,
    onSuccess: () -> Unit,
    isLoadingForm: Boolean = false,
) {
    if (!open) return

    Dialog(onDismissRequest = { onOpenChange(false) }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp), // setara sm:max-w-md
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF09090B), // bg-zinc-950
            contentColor = Color.White,
            border = BorderStroke(1.dp, Color(0xFF27272A)), // border-zinc-800
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = when (authMode) {
                        AuthMode.LOGIN -> "Sign In to Aumo"
                        AuthMode.REGISTER -> "Create an Account"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFF4F4F5), // text-zinc-100
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp),
                )

                Spacer(modifier = Modifier.height(16.dp)) // pt-4

                CompositionLocalProvider(LocalGoogleClientId provides AuthConstants.GOOGLE_CLIENT_ID) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                    ) {
                        if (isLoadingForm) {
                            AuthFormSkeleton()
                        } else {
                            when (authMode) {
                                AuthMode.LOGIN -> LoginScreen(
                                    initialMode = AuthMode.LOGIN,
                                    onSuccess = onSuccess,
                                )
                                AuthMode.REGISTER -> RegisterScreen(
                                    initialMode = AuthMode.REGISTER,
                                    onSuccess = onSuccess,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

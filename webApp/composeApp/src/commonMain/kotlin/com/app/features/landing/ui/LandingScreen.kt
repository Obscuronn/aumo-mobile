package com.app.features.landing.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.app.features.auth.ui.AuthMode
import com.app.navigation.AppRoute

@Composable
fun LandingScreen(
    isAuthenticated: Boolean,
    checkingAuth: Boolean,
    onNavigate: (AppRoute, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var openAuthDialog by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf(AuthMode.LOGIN) }

    // Redirect otomatis jika user sudah login (setara <Navigate to="/home" replace />)
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            openAuthDialog = false
            onNavigate(AppRoute.Home, true)
        }
    }

    if (isAuthenticated) return

    fun openModal(mode: AuthMode) {
        authMode = mode
        openAuthDialog = true
    }

    fun handleSuccess() {
        openAuthDialog = false
        onNavigate(AppRoute.Home, true)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        val isSplitLayout = maxWidth >= 1024.dp // lg:grid-cols-[1.15fr_1fr]

        if (isSplitLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                LandingLeft(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                )
                LandingRight(
                    checkingAuth = checkingAuth,
                    onLogin = { openModal(AuthMode.LOGIN) },
                    onRegister = { openModal(AuthMode.REGISTER) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LandingLeft(modifier = Modifier.fillMaxWidth())
                LandingRight(
                    checkingAuth = checkingAuth,
                    onLogin = { openModal(AuthMode.LOGIN) },
                    onRegister = { openModal(AuthMode.REGISTER) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        AuthDialog(
            open = openAuthDialog,
            onOpenChange = { openAuthDialog = it },
            authMode = authMode,
            onSuccess = ::handleSuccess,
        )
    }
}

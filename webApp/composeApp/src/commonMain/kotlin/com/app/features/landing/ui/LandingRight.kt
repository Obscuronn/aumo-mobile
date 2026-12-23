package com.app.features.landing.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LandingRight(
    checkingAuth: Boolean,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(Color.Black), // bg-black
        contentAlignment = Alignment.Center,
    ) {
        val isCompactRow = maxWidth >= 640.dp // sm breakpoint untuk flex-row
        val outerPadding = if (maxWidth >= 1024.dp) 48.dp else 24.dp // p-6 lg:p-12

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(outerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp), // gap-6
        ) {
            Column(
                modifier = Modifier.widthIn(max = 384.dp), // max-w-sm
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Selamat Datang",
                    color = Color.White,
                    fontSize = 24.sp, // text-2xl
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp, // tracking-tight
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp)) // mt-2

                Text(
                    text = "Silakan masuk atau buat akun baru untuk mengakses dashboard.",
                    color = Color(0xFFA1A1AA), // text-zinc-400
                    fontSize = 14.sp, // text-sm
                    textAlign = TextAlign.Center,
                )
            }

            if (isCompactRow) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 384.dp), // max-w-sm
                    horizontalArrangement = Arrangement.spacedBy(12.dp), // gap-3
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SignInButton(
                        checkingAuth = checkingAuth,
                        onClick = onLogin,
                        modifier = Modifier.weight(1f),
                    )
                    RegisterButton(
                        checkingAuth = checkingAuth,
                        onClick = onRegister,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 384.dp), // max-w-sm
                    verticalArrangement = Arrangement.spacedBy(12.dp), // gap-3
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SignInButton(
                        checkingAuth = checkingAuth,
                        onClick = onLogin,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RegisterButton(
                        checkingAuth = checkingAuth,
                        onClick = onRegister,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SignInButton(
    checkingAuth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = !checkingAuth,
        shape = RoundedCornerShape(12.dp), // rounded-xl
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)), // border-white/20
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White, // bg-white
            contentColor = Color.Black, // text-black
            disabledContainerColor = Color.White.copy(alpha = 0.5f),
            disabledContentColor = Color.Black.copy(alpha = 0.5f),
        ),
        modifier = modifier.height(48.dp), // h-12
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp), // gap-2
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (checkingAuth) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp), // h-4 w-4
                    strokeWidth = 2.dp,
                    color = Color.Black,
                )
            } else {
                Text(
                    text = "🔒", // Ganti ke composeResources drawable/icon Lock bila sudah tersedia
                    fontSize = 14.sp,
                )
            }
            Text(
                text = if (checkingAuth) "Checking..." else "Sign In",
                fontSize = 14.sp, // text-sm
                fontWeight = FontWeight.Medium,
            )
            if (!checkingAuth) {
                Text(
                    text = "→", // Ganti ke composeResources drawable/icon ArrowRight bila sudah tersedia
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun RegisterButton(
    checkingAuth: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !checkingAuth,
        shape = RoundedCornerShape(12.dp), // rounded-xl
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, Color(0xFF27272A)), // border-zinc-800
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xFF18181B), // bg-zinc-900
            contentColor = Color.White, // text-white
            disabledContainerColor = Color(0xFF18181B).copy(alpha = 0.5f),
            disabledContentColor = Color.White.copy(alpha = 0.5f),
        ),
        modifier = modifier.height(48.dp), // h-12
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp), // gap-2
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "＋", // Ganti ke composeResources drawable/icon UserPlus bila sudah tersedia
                fontSize = 14.sp,
            )
            Text(
                text = "Register",
                fontSize = 14.sp, // text-sm
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
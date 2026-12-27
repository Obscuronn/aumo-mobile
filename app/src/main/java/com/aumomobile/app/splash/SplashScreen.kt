package com.aumomobile.app.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.aumomobile.app.R
import com.aumomobile.app.ui.theme.AumoColors

/**
 * Splash penuh (logo + atribusi) — bukan API splash minimalis Android 12+,
 * lihat catatan di SplashActivity. Latar warna Background utama, logo di tengah.
 */
@Composable
fun SplashScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = AumoColors.Background) {
        Image(
            painter = painterResource(id = R.drawable.splash_screen),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

package com.aumomobile.app.ui.theme

import androidx.compose.ui.graphics.Color

// Palet Matte Black + Ningrat Purple. Primary dan Background harus sama
// dengan colorPrimary dan colorBackground di res/values/themes.xml (latar
// window sebelum Compose tergambar). Disalin manual (bukan dibaca dari
// resource) karena ColorScheme Compose butuh tipe
// androidx.compose.ui.graphics.Color, bukan Int resource.
object AumoColors {
    val Primary = Color(0xFF523363)
    val Background = Color(0xFF0A0A0A)
    val Surface = Color(0xFF141014)
    val SurfaceElevated = Color(0xFF1E121F)
    val Good = Color(0xFF4FA36A)
    val Bad = Color(0xFFD7192F)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFD8D8D8)
    val TextMuted = Color(0xFF9C8FA6)
    val Border = Color(0xFF4A2E59)

    // Lencana status koneksi (latar terang).
    val ConnectedContainer = Color(0xFFDCFCE7)
    val ConnectedOutline = Color(0xFF86EFAC)
    val ConnectedDot = Color(0xFF16A34A)
    val ConnectedText = Color(0xFF15803D)
    val WakingContainer = Color(0xFFFFF8E1)
    val WakingOutline = Color(0xFFFFE082)
    val WakingDot = Color(0xFFFFC107)
    val WakingText = Color(0xFF8D6E00)
}

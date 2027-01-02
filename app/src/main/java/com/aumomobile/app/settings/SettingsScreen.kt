package com.aumomobile.app.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/**
 * Halaman pengaturan. State dua switch (Notifikasi,
 * Perbarui Otomatis) di-hoist ke SettingsActivity karena sumbernya
 * SharedPreferences (murni preferensi perangkat, belum ada backend untuk ini).
 */
@Composable
fun SettingsScreen(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    autoUpdateEnabled: Boolean,
    onAutoUpdateChange: (Boolean) -> Unit,
    onCheckUpdateClick: () -> Unit,
    onCrashLogClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(AumoDimens.SpacingLarge),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SettingsSwitchRow(
                    label = "Notifikasi",
                    checked = notificationsEnabled,
                    onCheckedChange = onNotificationsChange,
                )
                SettingsSwitchRow(
                    label = "Perbarui Otomatis",
                    checked = autoUpdateEnabled,
                    onCheckedChange = onAutoUpdateChange,
                )

                Button(
                    onClick = onCheckUpdateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Surface),
                    modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingLarge).heightIn(min = AumoDimens.ButtonHeight),
                ) {
                    Text("Cek Pembaruan", color = AumoColors.TextPrimary)
                }

                Button(
                    onClick = onCrashLogClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Surface),
                    modifier = Modifier.fillMaxWidth().padding(top = AumoDimens.SpacingLarge).heightIn(min = AumoDimens.ButtonHeight),
                ) {
                    Text("Lihat Log", color = AumoColors.TextPrimary)
                }

                Button(
                    onClick = onLogoutClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Bad),
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp).heightIn(min = AumoDimens.ButtonHeight),
                ) {
                    Text("Logout", color = AumoColors.TextPrimary)
                }
            }

            SettingsFooter()
        }
    }
}

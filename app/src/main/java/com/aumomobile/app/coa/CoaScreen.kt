package com.aumomobile.app.coa

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

// According to the reference number ranges in AccountClassification.cs in aumo-finance-web.
val CoaAccountTypes =
    listOf(
        "Assets",
        "Liabilities",
        "Equity",
        "OperatingIncome",
        "OperatingExpenses",
        "OtherIncome",
        "OtherExpenses",
    )

/** Daftar Chart of Accounts beserta dialog Add/Edit Account. */
@Composable
fun CoaScreen(
    accounts: List<Account>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onAccountClick: (Account) -> Unit,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(AumoDimens.SpacingLarge)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari nama/nomor akun") },
                    singleLine = true,
                    colors = coaFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onAddClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Primary),
                    modifier = Modifier.padding(start = AumoDimens.SpacingSmall).heightIn(min = AumoDimens.ButtonHeight),
                ) {
                    Text("Tambah")
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize().padding(top = AumoDimens.SpacingLarge)) {
                items(accounts) { account ->
                    AccountRow(account = account, onClick = { onAccountClick(account) })
                }
            }
        }
    }
}

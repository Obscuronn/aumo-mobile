package com.aumomobile.app.reports.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsMenuScreen(
    sections: List<ReportMenuSection>,
    onBackClick: () -> Unit,
) {
    Scaffold(
        containerColor = AumoColors.Background,
        topBar = {
            TopAppBar(
                title = { Text("Reports", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = AumoColors.Background,
                        titleContentColor = AumoColors.TextPrimary,
                        navigationIconContentColor = AumoColors.TextPrimary,
                    ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = AumoDimens.SpacingLarge, vertical = AumoDimens.SpacingSmall),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(sections) { section ->
                ReportSectionBlock(section)
            }
        }
    }
}

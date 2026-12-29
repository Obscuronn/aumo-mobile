package com.aumomobile.app.reports.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

data class ReportMenuItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

data class ReportMenuSection(
    val title: String,
    val items: List<ReportMenuItem>,
)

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
                Column {
                    Text(
                        text = section.title.uppercase(),
                        color = AumoColors.TextMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    )
                    Spacer(modifier = Modifier.padding(top = AumoDimens.SpacingSmall))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AumoColors.Surface),
                    ) {
                        section.items.forEachIndexed { index, item ->
                            ReportRow(item = item)
                            if (index != section.items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 56.dp),
                                    thickness = 1.dp,
                                    color = AumoColors.Border.copy(alpha = 0.4f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(item: ReportMenuItem) {
    ListItem(
        headlineContent = { Text(item.title) },
        leadingContent = { Icon(item.icon, contentDescription = null) },
        trailingContent = { Icon(Icons.Outlined.ChevronRight, contentDescription = null) },
        colors =
            ListItemDefaults.colors(
                containerColor = AumoColors.Surface,
                headlineColor = AumoColors.TextPrimary,
                leadingIconColor = AumoColors.Primary,
                trailingIconColor = AumoColors.TextMuted,
            ),
        modifier = Modifier.clickable(onClick = item.onClick),
    )
}

object ReportMenuIcons {
    val AdjustingEntries = Icons.AutoMirrored.Outlined.MenuBook
    val LedgerPermanent = Icons.Outlined.AccountBalance
    val LedgerTemporary = Icons.Outlined.AccountBalance
    val TrialBalances = Icons.Outlined.Balance
    val Worksheet = Icons.Outlined.TableChart
    val IncomeStatement = Icons.AutoMirrored.Outlined.TrendingUp
    val RetainedEarnings = Icons.Outlined.Savings
    val FinancialPosition = Icons.Outlined.PieChart
    val CashFlow = Icons.Outlined.Payments
    val ClosingEntries = Icons.AutoMirrored.Outlined.ReceiptLong
    val CorrectingEntries = Icons.Outlined.EditNote
}

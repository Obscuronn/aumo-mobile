package com.aumomobile.app.periods

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

/**
 * Halaman Periods. Font mengikuti MaterialTheme.typography global
 * (Aptos Regular/Bold, lihat AumoTheme), ikon memakai TablerIcon.
 */
@Composable
fun PeriodsScreen(
    periods: List<Period>,
    selectedPeriodId: Int?,
    onSelect: (Period) -> Unit,
    onCloseRequest: (Period) -> Unit,
    onOpenNewPeriodClick: () -> Unit,
) {
    Scaffold(containerColor = AumoColors.Background) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = "Periods",
                color = AumoColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                modifier =
                    Modifier.padding(
                        start = AumoDimens.ScreenPadding,
                        top = AumoDimens.ScreenPadding,
                        end = AumoDimens.ScreenPadding,
                    ),
            )

            Button(
                onClick = onOpenNewPeriodClick,
                colors = ButtonDefaults.buttonColors(containerColor = AumoColors.Primary),
                shape = RoundedCornerShape(8.dp),
                modifier =
                    Modifier
                        .padding(
                            AumoDimens.SpacingLarge,
                            AumoDimens.SpacingLarge,
                            AumoDimens.SpacingLarge,
                            AumoDimens.SpacingSmall,
                        ).fillMaxWidth()
                        .heightIn(min = AumoDimens.ButtonHeight),
            ) {
                TablerIcon(TablerIcons.CirclePlus, tint = AumoColors.TextPrimary, size = 16.dp)
                Spacer(modifier = Modifier.width(AumoDimens.SpacingSmall))
                Text("Open New Period", color = AumoColors.TextPrimary, fontWeight = FontWeight.Bold)
            }

            PeriodList(
                periods = periods,
                selectedPeriodId = selectedPeriodId,
                onSelect = onSelect,
                onCloseRequest = onCloseRequest,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

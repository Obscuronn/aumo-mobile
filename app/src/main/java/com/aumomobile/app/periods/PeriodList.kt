package com.aumomobile.app.periods

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun PeriodList(
    periods: List<Period>,
    selectedPeriodId: Int?,
    onSelect: (Period) -> Unit,
    onCloseRequest: (Period) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (periods.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TablerIcon(TablerIcons.CalendarOff, tint = AumoColors.TextMuted, size = 40.dp)
                Spacer(modifier = Modifier.height(AumoDimens.SpacingSmall))
                Text("No periods yet", color = AumoColors.TextMuted)
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding =
                PaddingValues(
                    AumoDimens.SpacingLarge,
                    AumoDimens.SpacingLarge,
                    AumoDimens.SpacingLarge,
                    AumoDimens.SpacingLarge,
                ),
            verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingLarge),
        ) {
            items(periods) { period ->
                PeriodCard(
                    period = period,
                    isSelected = period.id == selectedPeriodId,
                    onSelect = { onSelect(period) },
                    onCloseRequest = { onCloseRequest(period) },
                )
            }
        }
    }
}

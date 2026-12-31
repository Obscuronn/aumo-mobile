package com.aumomobile.app.journalentry

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.icons.TablerIcon
import com.aumomobile.app.ui.icons.TablerIcons
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val DATE_DISPLAY = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))

@Composable
internal fun EntryDateField(
    entryDate: Calendar,
    isEditable: Boolean,
    onEntryDateClick: () -> Unit,
) {
    OutlinedTextField(
        value = DATE_DISPLAY.format(entryDate.time),
        onValueChange = {},
        readOnly = true,
        enabled = isEditable,
        trailingIcon = {
            IconButton(onClick = onEntryDateClick, enabled = isEditable) {
                TablerIcon(TablerIcons.Calendar, tint = AumoColors.TextSecondary, size = AumoDimens.IconSmall)
            }
        },
        colors = journalFieldColors(),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}

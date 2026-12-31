package com.aumomobile.app.periods

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aumomobile.app.ui.theme.AumoColors
import com.aumomobile.app.ui.theme.AumoDimens

@Composable
internal fun OpenPeriodFields(
    info: OpenPeriodInfoResponse,
    form: OpenPeriodFormState,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall),
    ) {
        MonthYearFields(form)
        if (form.hasExisting) ExistingAccountFields(info, form) else NewPermanentAccountFields(form)
        form.errorText?.let {
            Text(text = it, color = AumoColors.Bad, fontSize = MaterialTheme.typography.bodySmall.fontSize)
        }
    }
}

@Composable
private fun MonthYearFields(form: OpenPeriodFormState) {
    Row(horizontalArrangement = Arrangement.spacedBy(AumoDimens.SpacingSmall)) {
        OutlinedTextField(
            value = form.month,
            onValueChange = { form.month = it.filter(Char::isDigit) },
            label = { Text("Month (1-12)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = dialogFieldColors(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = form.year,
            onValueChange = { form.year = it.filter(Char::isDigit) },
            label = { Text("Year") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = dialogFieldColors(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
}

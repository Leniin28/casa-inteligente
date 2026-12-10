package com.ecore.demo2.feature.budget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ecore.demo2.R
import com.ecore.demo2.core.model.Budget
import com.ecore.demo2.core.ui.UiText
import com.ecore.demo2.core.ui.asString
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.components.ValueRow
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.labelRes

@Composable
fun BudgetItem(
    budget: Budget,
    isEditing: Boolean,
    limitInput: String,
    isSaving: Boolean,
    editError: UiText?,
    onEdit: () -> Unit,
    onLimitInputChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, title = stringResource(budget.resourceType.labelRes)) {
        ValueRow(stringResource(R.string.limit), Format.usage(budget.limit, budget.resourceType))
        ValueRow(stringResource(R.string.current_usage), Format.usage(budget.currentUsage, budget.resourceType))
        ValueRow(stringResource(R.string.end_period_estimate), Format.usage(budget.estimatedFinalUsage, budget.resourceType))
        ValueRow(
            stringResource(R.string.estimated_limit_date),
            budget.estimatedLimitDate?.let(Format::date) ?: stringResource(R.string.limit_not_reached),
        )
        LinearProgressIndicator(
            progress = { budget.usedFraction.toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(stringResource(R.string.budget_fraction_used, Format.percent(budget.usedFraction)))
        if (budget.isProjectedOverLimit) {
            Text(stringResource(R.string.limit_warning), color = MaterialTheme.colorScheme.error)
        }

        if (isEditing) {
            OutlinedTextField(
                value = limitInput,
                onValueChange = onLimitInputChange,
                label = { Text(stringResource(R.string.new_limit, budget.resourceType.unit)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            editError?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = !isSaving) { Text(if (isSaving) stringResource(R.string.saving) else stringResource(R.string.save)) }
                TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
            }
        } else {
            TextButton(onClick = onEdit) { Text(stringResource(R.string.edit_limit)) }
        }
    }
}

package com.ecore.demo2.feature.alerts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ecore.demo2.R
import com.ecore.demo2.core.model.Alert
import com.ecore.demo2.core.model.AlertSeverity
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.labelRes

@Composable
fun AlertItem(alert: Alert, onMarkAsRead: () -> Unit, modifier: Modifier = Modifier) {
    val severityContainerColor = when (alert.severity) {
        AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
        AlertSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
        AlertSeverity.INFO -> MaterialTheme.colorScheme.primaryContainer
    }
    val severityContentColor = when (alert.severity) {
        AlertSeverity.CRITICAL -> MaterialTheme.colorScheme.onErrorContainer
        AlertSeverity.WARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        AlertSeverity.INFO -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    SectionCard(modifier = modifier, title = alert.title) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = severityContainerColor,
            ) {
                Text(
                    text = stringResource(R.string.alert_type_summary, stringResource(alert.severity.labelRes), stringResource(alert.type.labelRes)),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = severityContentColor,
                )
            }
            Text(Format.dateTime(alert.timestamp), style = MaterialTheme.typography.bodySmall)
        }

        Text(alert.message, style = MaterialTheme.typography.bodyMedium)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (alert.read) {
                Text(stringResource(R.string.alert_read), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            } else {
                TextButton(onClick = onMarkAsRead) {
                    Text(stringResource(R.string.mark_as_read))
                }
            }
        }
    }
}

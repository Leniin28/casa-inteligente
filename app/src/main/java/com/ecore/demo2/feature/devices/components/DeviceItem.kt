package com.ecore.demo2.feature.devices.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ecore.demo2.core.model.Device
import com.ecore.demo2.core.model.DeviceStatus
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.components.ValueRow
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.label

@Composable
fun DeviceItem(device: Device, modifier: Modifier = Modifier) {
    SectionCard(modifier = modifier, title = device.name) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = device.type.label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )

            val statusContainerColor = when (device.status) {
                DeviceStatus.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                DeviceStatus.PROBABLY_ACTIVE -> MaterialTheme.colorScheme.tertiaryContainer
                DeviceStatus.INACTIVE -> MaterialTheme.colorScheme.surfaceVariant
                DeviceStatus.UNKNOWN -> MaterialTheme.colorScheme.errorContainer
            }
            val statusContentColor = when (device.status) {
                DeviceStatus.ACTIVE -> MaterialTheme.colorScheme.onPrimaryContainer
                DeviceStatus.PROBABLY_ACTIVE -> MaterialTheme.colorScheme.onTertiaryContainer
                DeviceStatus.INACTIVE -> MaterialTheme.colorScheme.onSurfaceVariant
                DeviceStatus.UNKNOWN -> MaterialTheme.colorScheme.onErrorContainer
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = statusContainerColor,
            ) {
                Text(
                    text = device.status.label,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusContentColor,
                )
            }
        }

        ValueRow("Potencia estimada", Format.watts(device.estimatedPowerWatts))
        device.confidence?.let {
            ValueRow("Confianza de detección", Format.percent(it))
        }
    }
}

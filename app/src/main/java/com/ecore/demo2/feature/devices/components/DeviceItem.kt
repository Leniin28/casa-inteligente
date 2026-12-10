package com.ecore.demo2.feature.devices.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ecore.demo2.R
import com.ecore.demo2.core.model.Device
import com.ecore.demo2.core.model.DeviceStatus
import com.ecore.demo2.core.model.DeviceType
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.components.ValueRow
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.labelRes

@Composable
fun DeviceItem(
    device: Device,
    liveVoltage: Double? = null,
    liveWaterPercent: Double? = null,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, title = device.name) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(device.type.labelRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )

            val statusContainerColor = when (device.status) {
                DeviceStatus.ACTIVE -> Color(0xFFECFDF3)
                DeviceStatus.PROBABLY_ACTIVE -> Color(0xFFFEF3C7)
                DeviceStatus.INACTIVE -> Color(0xFFF1F5F9)
                DeviceStatus.UNKNOWN -> Color(0xFFFEE2E2)
            }
            val statusContentColor = when (device.status) {
                DeviceStatus.ACTIVE -> Color(0xFF16A34A)
                DeviceStatus.PROBABLY_ACTIVE -> Color(0xFFD97706)
                DeviceStatus.INACTIVE -> Color(0xFF64748B)
                DeviceStatus.UNKNOWN -> Color(0xFFDC2626)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusContainerColor,
            ) {
                Text(
                    text = stringResource(device.status.labelRes),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusContentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        ValueRow(stringResource(R.string.estimated_power), Format.watts(device.estimatedPowerWatts))

        if (device.type == DeviceType.LIGHTING) {
            val volt = liveVoltage ?: 120.0
            ValueRow(stringResource(R.string.live_led_voltage), Format.volts(volt))
        }

        if (device.type == DeviceType.PUMP) {
            val pct = liveWaterPercent ?: 50.0
            ValueRow(stringResource(R.string.pump_water_level), "${Format.number(pct, 1)} %")
        }

        device.confidence?.let {
            ValueRow(stringResource(R.string.detection_confidence), Format.percent(it))
        }
    }
}

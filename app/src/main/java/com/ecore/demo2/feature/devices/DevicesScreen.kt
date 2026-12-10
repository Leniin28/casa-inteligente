package com.ecore.demo2.feature.devices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.model.DeviceStatus
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme
import com.ecore.demo2.feature.devices.components.DeviceItem

@Composable
fun DevicesRoute(onBack: () -> Unit, viewModel: DevicesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DevicesScreen(state, onRefresh = viewModel::refresh, onBack = onBack)
}

// ---- Diseño (Persona 3) ----

@Composable
fun DevicesScreen(state: DevicesUiState, onRefresh: () -> Unit, onBack: () -> Unit) {
    ScreenScaffold(
        title = stringResource(R.string.devices),
        onBack = onBack,
        actions = { TextButton(onClick = onRefresh) { Text(stringResource(R.string.refresh)) } },
    ) { padding ->
        LoadStateContent(
            state = state.devices,
            onRetry = onRefresh,
            modifier = Modifier.padding(padding),
            emptyMessage = stringResource(R.string.no_devices),
        ) { devices ->
            val activeCount = devices.count { it.status != DeviceStatus.INACTIVE }
            val totalPower = devices.sumOf { if (it.status != DeviceStatus.INACTIVE) it.estimatedPowerWatts else 0.0 }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                stringResource(R.string.device_summary),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                ),
                            )
                            Text(
                                text = stringResource(R.string.active_device_count, activeCount, devices.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF475569),
                            )
                            Text(
                                text = stringResource(R.string.estimated_current_usage, Format.watts(totalPower)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF16A34A),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                items(devices, key = { it.id }) { device ->
                    DeviceItem(
                        device = device,
                        liveVoltage = state.liveVoltage,
                        liveWaterPercent = state.liveWaterPercent,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DevicesScreenPreview() {
    SmartHomeTheme { DevicesScreen(DevicesUiState(LoadState.Success(PreviewData.devices)), {}, {}) }
}

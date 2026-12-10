package com.ecore.demo2.feature.settings.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.components.ValueRow
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.labelRes
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

@Composable
fun SystemStatusRoute(onBack: () -> Unit, viewModel: SystemStatusViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SystemStatusScreen(state, onRefresh = viewModel::refresh, onBack = onBack)
}

@Composable
fun SystemStatusScreen(state: SystemStatusUiState, onRefresh: () -> Unit, onBack: () -> Unit) {
    ScreenScaffold(title = stringResource(R.string.system_status), onBack = onBack) { padding ->
        LoadStateContent(state.status, onRetry = onRefresh, modifier = Modifier.padding(padding)) { status ->
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionCard(title = stringResource(R.string.connections)) {
                    ValueRow(stringResource(R.string.data_source), stringResource(status.dataSource.labelRes))
                    status.backendMode?.let { ValueRow(stringResource(R.string.backend_mode), it) }
                    ValueRow(stringResource(R.string.backend), if (status.backendConnected) stringResource(R.string.connected) else stringResource(R.string.disconnected))
                    ValueRow("ESP32", if (status.esp32Connected) stringResource(R.string.connected) else stringResource(R.string.disconnected))
                    ValueRow("Firebase Realtime DB", stringResource(R.string.firebase_live_status))
                    ValueRow(stringResource(R.string.last_updated), status.lastUpdate?.let(Format::dateTime) ?: "—")
                }
                SectionCard(title = stringResource(R.string.configured_backend)) { Text(state.backendUrl) }
                Button(onClick = onRefresh) { Text(stringResource(R.string.check_again)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SystemStatusScreenPreview() {
    SmartHomeTheme {
        SystemStatusScreen(SystemStatusUiState(LoadState.Success(PreviewData.systemStatus), "http://10.0.2.2:8000/"), {}, {})
    }
}

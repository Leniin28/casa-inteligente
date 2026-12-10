package com.ecore.demo2.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.model.AppSettings
import com.ecore.demo2.core.model.DataSourceType
import com.ecore.demo2.core.model.ThemeMode
import com.ecore.demo2.core.ui.asString
import com.ecore.demo2.core.ui.components.LoadingView
import com.ecore.demo2.core.ui.components.OptionSelector
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.format.labelRes
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

@Composable
fun SettingsRoute(
    onOpenHouseSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onThemeChange = viewModel::setThemeMode,
        onDataSourceChange = viewModel::setDataSource,
        onBackendUrlChange = viewModel::onBackendUrlChange,
        onSaveBackendUrl = viewModel::saveBackendUrl,
        onResetBackendUrl = viewModel::resetBackendUrl,
        onOpenHouseSettings = onOpenHouseSettings,
        onOpenNotificationSettings = onOpenNotificationSettings,
        onBack = onBack,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onThemeChange: (ThemeMode) -> Unit,
    onDataSourceChange: (DataSourceType) -> Unit,
    onBackendUrlChange: (String) -> Unit,
    onSaveBackendUrl: () -> Unit,
    onResetBackendUrl: () -> Unit,
    onOpenHouseSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenScaffold(title = stringResource(R.string.settings), onBack = onBack) { padding ->
        val settings = state.settings
        if (settings == null) {
            LoadingView(Modifier.padding(padding))
            return@ScreenScaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(title = stringResource(R.string.theme)) {
                OptionSelector(ThemeMode.entries, settings.themeMode, { stringResource(it.labelRes) }, onThemeChange)
            }

            SectionCard(title = stringResource(R.string.data_source)) {
                OptionSelector(DataSourceType.entries, settings.dataSource, { stringResource(it.labelRes) }, onDataSourceChange)
                Text(
                    stringResource(R.string.data_source_notice),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            SectionCard(title = stringResource(R.string.local_backend)) {
                OutlinedTextField(
                    value = state.backendUrlInput,
                    onValueChange = onBackendUrlChange,
                    label = { Text(stringResource(R.string.backend_url)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    stringResource(R.string.backend_url_examples),
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onSaveBackendUrl) { Text(stringResource(R.string.save_url)) }
                    TextButton(onClick = onResetBackendUrl) { Text(stringResource(R.string.reset)) }
                }
            }

            state.message?.let { Text(it.asString()) }
            state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }

            TextButton(onClick = onOpenHouseSettings) { Text(stringResource(R.string.house_settings)) }
            TextButton(onClick = onOpenNotificationSettings) { Text(stringResource(R.string.notifications)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SmartHomeTheme {
        SettingsScreen(
            SettingsUiState(AppSettings(backendUrl = "http://10.0.2.2:8000/"), backendUrlInput = "http://10.0.2.2:8000/"),
            {}, {}, {}, {}, {}, {}, {}, {},
        )
    }
}

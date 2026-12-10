package com.ecore.demo2.feature.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.asString
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.components.SectionCard
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme
import com.ecore.demo2.feature.alerts.components.AlertItem

@Composable
fun AlertsRoute(viewModel: AlertsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AlertsScreen(state, onRefresh = viewModel::refresh, onMarkAsRead = viewModel::markAsRead)
}

// ---- Diseño (Persona 4) ----

@Composable
fun AlertsScreen(state: AlertsUiState, onRefresh: () -> Unit, onMarkAsRead: (String) -> Unit) {
    var showOnlyUnread by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = stringResource(R.string.alerts),
        actions = { TextButton(onClick = onRefresh) { Text(stringResource(R.string.refresh)) } },
    ) { padding ->
        LoadStateContent(
            state = state.alerts,
            onRetry = onRefresh,
            modifier = Modifier.padding(padding),
            emptyMessage = stringResource(R.string.no_alerts),
        ) { alerts ->
            val filteredAlerts = if (showOnlyUnread) alerts.filter { !it.read } else alerts

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.unread_count, state.unreadCount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (state.unreadCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = !showOnlyUnread,
                                    onClick = { showOnlyUnread = false },
                                    label = { Text(stringResource(R.string.all_count, alerts.size)) },
                                )
                                FilterChip(
                                    selected = showOnlyUnread,
                                    onClick = { showOnlyUnread = true },
                                    label = { Text(stringResource(R.string.filter_unread_count, state.unreadCount)) },
                                )
                            }
                        }
                    }
                }

                state.actionError?.let { error ->
                    item { Text(error.asString(), color = MaterialTheme.colorScheme.error) }
                }

                if (filteredAlerts.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.no_filtered_alerts),
                            modifier = Modifier.padding(vertical = 24.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                } else {
                    items(filteredAlerts, key = { it.id }) { alert ->
                        AlertItem(alert, onMarkAsRead = { onMarkAsRead(alert.id) })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlertsScreenPreview() {
    SmartHomeTheme { AlertsScreen(AlertsUiState(LoadState.Success(PreviewData.alerts)), {}, {}) }
}

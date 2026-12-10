package com.ecore.demo2.feature.water

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.model.WaterReading
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.components.ArcLegendItem
import com.ecore.demo2.core.ui.components.AutoRefreshEffect
import com.ecore.demo2.core.ui.components.BudgetArcCard
import com.ecore.demo2.core.ui.components.HomeTab
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.SmartHomeHeroHeader
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

@Composable
fun WaterRoute(
    onOpenHistory: () -> Unit,
    onOpenAlerts: () -> Unit = {},
    onBack: () -> Unit,
    onOpenHome: () -> Unit = onBack,
    onOpenElectricity: () -> Unit = {},
    viewModel: WaterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AutoRefreshEffect(onStart = viewModel::startAutoRefresh, onStop = viewModel::stopAutoRefresh)
    WaterScreen(
        state = state,
        onRetry = viewModel::refresh,
        onOpenHistory = onOpenHistory,
        onOpenAlerts = onOpenAlerts,
        onBack = onBack,
        onOpenHome = onOpenHome,
        onOpenElectricity = onOpenElectricity,
    )
}

@Composable
fun WaterScreen(
    state: WaterUiState,
    onRetry: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAlerts: () -> Unit = {},
    onBack: () -> Unit,
    onOpenHome: () -> Unit = onBack,
    onOpenElectricity: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LoadStateContent(state.reading, onRetry = onRetry, modifier = Modifier.fillMaxSize()) { reading ->
            WaterContent(
                reading = reading,
                onOpenHistory = onOpenHistory,
                onOpenAlerts = onOpenAlerts,
                onOpenHome = onOpenHome,
                onOpenElectricity = onOpenElectricity,
            )
        }
    }
}

@Composable
private fun WaterContent(
    reading: WaterReading,
    onOpenHistory: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenElectricity: () -> Unit,
) {
    val clampedPercent = reading.litersToday.coerceIn(0.0, 100.0)
    val waterPercentText = "${Format.number(clampedPercent, 1)} %"
    val progress: Float = (clampedPercent / 100.0).toFloat().coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SmartHomeHeroHeader(
                userName = stringResource(R.string.my_home),
                activeTab = HomeTab.AGUA,
                unreadAlerts = 0,
                onSelectTab = { tab ->
                    when (tab) {
                        HomeTab.AGUA -> Unit
                        HomeTab.PRINCIPAL -> onOpenHome()
                        HomeTab.LUZ -> onOpenElectricity()
                    }
                },
                onOpenAlerts = onOpenAlerts,
            )
        }

        item {
            BudgetArcCard(
                title = stringResource(R.string.live_firebase_water),
                consumedText = waterPercentText,
                budgetSubtitle = stringResource(R.string.capacity_total),
                progressFraction = progress,
                primaryArcColor = Color(0xFF1565C0),
                secondaryArcColor = Color(0xFF29B6F6),
                legendItems = listOf(
                    ArcLegendItem(stringResource(R.string.level), waterPercentText, Color(0xFF1565C0)),
                    ArcLegendItem(stringResource(R.string.flow), Format.flow(reading.flowLitersPerMinute), Color(0xFF0284C7)),
                    ArcLegendItem(stringResource(R.string.limit), "100%", Color(0xFFE2E8F0)),
                ),
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WaterMetricTile(
                        label = stringResource(R.string.water_level_upper),
                        value = waterPercentText,
                        containerColor = Color(0xFFEBF5FF),
                        accentColor = Color(0xFF1976D2),
                        modifier = Modifier.weight(1f),
                    )
                    WaterMetricTile(
                        label = stringResource(R.string.current_flow_upper),
                        value = Format.flow(reading.flowLitersPerMinute),
                        containerColor = Color(0xFFEBF5FF),
                        accentColor = Color(0xFF3949AB),
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WaterMetricTile(
                        label = stringResource(R.string.tank_status_upper),
                        value = if (clampedPercent > 20.0) stringResource(R.string.tank_normal) else stringResource(R.string.tank_low),
                        containerColor = Color(0xFFEBF5FF),
                        accentColor = Color(0xFF8E24AA),
                        modifier = Modifier.weight(1f),
                    )
                    WaterMetricTile(
                        label = stringResource(R.string.updated_upper),
                        value = Format.time(reading.timestamp),
                        containerColor = Color(0xFFEBF5FF),
                        accentColor = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenHistory),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEBF5FF),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.water_history_summary, waterPercentText, Format.flow(reading.flowLitersPerMinute)),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = stringResource(R.string.updated_time, Format.time(reading.timestamp)),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569),
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterMetricTile(
    label: String,
    value: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WaterScreenPreview() {
    SmartHomeTheme {
        WaterScreen(
            state = WaterUiState(LoadState.Success(PreviewData.water)),
            onRetry = {},
            onOpenHistory = {},
            onOpenAlerts = {},
            onBack = {},
            onOpenHome = {},
            onOpenElectricity = {},
        )
    }
}

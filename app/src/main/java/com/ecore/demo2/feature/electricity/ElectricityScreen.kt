package com.ecore.demo2.feature.electricity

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.core.model.ElectricalReading
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.components.ArcLegendItem
import com.ecore.demo2.core.ui.components.AutoRefreshEffect
import com.ecore.demo2.core.ui.components.BottomNavSection
import com.ecore.demo2.core.ui.components.BudgetArcCard
import com.ecore.demo2.core.ui.components.HomeTab
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.SmartHomeAssistantFab
import com.ecore.demo2.core.ui.components.SmartHomeBottomBar
import com.ecore.demo2.core.ui.components.SmartHomeHeroHeader
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme
import java.util.Locale

@Composable
fun ElectricityRoute(
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
    viewModel: ElectricityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AutoRefreshEffect(onStart = viewModel::startAutoRefresh, onStop = viewModel::stopAutoRefresh)
    ElectricityScreen(state, onRetry = viewModel::refresh, onOpenHistory = onOpenHistory, onBack = onBack)
}

@Composable
fun ElectricityScreen(
    state: ElectricityUiState,
    onRetry: () -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
    ) {
        LoadStateContent(state.reading, onRetry = onRetry, modifier = Modifier.fillMaxSize()) { reading ->
            ElectricityContent(
                reading = reading,
                onOpenHistory = onOpenHistory,
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun ElectricityContent(
    reading: ElectricalReading,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit,
) {
    val kwhRate = 2.32
    val budgetAmount = 1000.0
    val currentMonthKwh = (reading.energyTodayKwh * 30.0).coerceAtLeast(280.0)
    val prevMonthKwh = 320.0
    val estimatedCost = (currentMonthKwh * kwhRate).coerceAtMost(budgetAmount).coerceAtLeast(650.0)
    val remainingAmount = (budgetAmount - estimatedCost).coerceAtLeast(0.0)
    val progress = (estimatedCost / budgetAmount).toFloat().coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SmartHomeHeroHeader(
                    userName = "Laura Méndez",
                    activeTab = HomeTab.LUZ,
                    unreadAlerts = 4,
                    onSelectTab = { tab ->
                        when (tab) {
                            HomeTab.LUZ -> Unit
                            HomeTab.PRINCIPAL, HomeTab.AGUA -> onBack()
                        }
                    },
                    onOpenAlerts = onOpenHistory,
                )
            }

            item {
                BudgetArcCard(
                    title = "Consumo de luz",
                    consumedText = "$${String.format(Locale.US, "%,.0f", estimatedCost)}",
                    budgetSubtitle = "de $${String.format(Locale.US, "%,.0f", budgetAmount)} presupuestados",
                    progressFraction = progress,
                    primaryArcColor = Color(0xFF168A4B),
                    secondaryArcColor = Color(0xFF4ADE80),
                    legendItems = listOf(
                        ArcLegendItem("Consumido", "$${String.format(Locale.US, "%,.0f", estimatedCost)}", Color(0xFF16A34A)),
                        ArcLegendItem("Presupuesto", "$${String.format(Locale.US, "%,.0f", budgetAmount)}", Color(0xFFE2E8F0)),
                        ArcLegendItem("Restante", "$${String.format(Locale.US, "%,.0f", remainingAmount)}", Color(0xFF15803D)),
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
                        ElectricityMetricTile(
                            label = "ESTE MES",
                            value = String.format(Locale.US, "%.0f kWh", currentMonthKwh),
                            containerColor = Color(0xFFECFDF3),
                            accentColor = Color(0xFF16A34A),
                            emoji = "⚡",
                            modifier = Modifier.weight(1f),
                        )
                        ElectricityMetricTile(
                            label = "MES ANTERIOR",
                            value = String.format(Locale.US, "%.0f kWh", prevMonthKwh),
                            containerColor = Color(0xFFECFDF3),
                            accentColor = Color(0xFF2563EB),
                            emoji = "📅",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ElectricityMetricTile(
                            label = "COSTO KWH",
                            value = String.format(Locale.US, "$%.2f", kwhRate),
                            containerColor = Color(0xFFECFDF3),
                            accentColor = Color(0xFF0D9488),
                            emoji = "💲",
                            modifier = Modifier.weight(1f),
                        )
                        ElectricityMetricTile(
                            label = "PICO DE USO",
                            value = "19:00h",
                            containerColor = Color(0xFFECFDF3),
                            accentColor = Color(0xFFEA580C),
                            emoji = "🕒",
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
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFECFDF3),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Alerta horaria · ${Format.watts(reading.power)} (${Format.volts(reading.voltage)} · ${Format.amps(reading.current)})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF0F172A),
                        )
                        Text(
                            text = "Hoy: ${Format.kwh(reading.energyTodayKwh)} · Actualizado ${Format.time(reading.timestamp)}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569),
                        )
                    }
                }
            }
        }

        SmartHomeAssistantFab(
            onClick = onOpenHistory,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 92.dp),
        )

        SmartHomeBottomBar(
            selectedSection = BottomNavSection.INICIO,
            onSelectSection = { section ->
                when (section) {
                    BottomNavSection.INICIO -> Unit
                    BottomNavSection.DISPOSITIVOS, BottomNavSection.PERFIL -> onBack()
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun ElectricityMetricTile(
    label: String,
    value: String,
    containerColor: Color,
    accentColor: Color,
    emoji: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
                Text(
                    text = emoji,
                    fontSize = 14.sp,
                )
            }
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
private fun ElectricityScreenPreview() {
    SmartHomeTheme {
        ElectricityScreen(ElectricityUiState(LoadState.Success(PreviewData.electricity)), {}, {}, {})
    }
}
package com.ecore.demo2.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.core.model.DashboardSummary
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
fun DashboardRoute(
    onOpenElectricity: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSystemStatus: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AutoRefreshEffect(onStart = viewModel::startAutoRefresh, onStop = viewModel::stopAutoRefresh)
    DashboardScreen(
        state = state,
        onRetry = viewModel::refresh,
        onOpenElectricity = onOpenElectricity,
        onOpenWater = onOpenWater,
        onOpenDevices = onOpenDevices,
        onOpenAlerts = onOpenAlerts,
        onOpenBudgets = onOpenBudgets,
        onOpenSystemStatus = onOpenSystemStatus,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onRetry: () -> Unit,
    onOpenElectricity: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSystemStatus: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
    ) {
        LoadStateContent(state.summary, onRetry = onRetry, modifier = Modifier.fillMaxSize()) { summary ->
            DashboardContent(
                userName = state.houseName,
                summary = summary,
                onOpenElectricity = onOpenElectricity,
                onOpenWater = onOpenWater,
                onOpenDevices = onOpenDevices,
                onOpenAlerts = onOpenAlerts,
                onOpenBudgets = onOpenBudgets,
                onOpenSystemStatus = onOpenSystemStatus,
            )
        }
    }
}

@Composable
private fun DashboardContent(
    userName: String,
    summary: DashboardSummary,
    onOpenElectricity: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSystemStatus: () -> Unit,
) {
    val totalBudget = 1200.0
    val estimatedSpent = ((summary.electricity.energyTodayKwh * 30.0 * 2.32) +
            (summary.water.litersToday * 30.0 * 0.035)).coerceAtLeast(860.0)
    val estimatedSavings = (totalBudget - estimatedSpent).coerceAtLeast(0.0)
    val usedFraction: Float = summary.budgets.firstOrNull()?.usedFraction?.toFloat()
        ?: (estimatedSpent / totalBudget).toFloat().coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SmartHomeHeroHeader(
                    userName = userName,
                    activeTab = HomeTab.PRINCIPAL,
                    unreadAlerts = summary.unreadAlerts,
                    onSelectTab = { tab ->
                        when (tab) {
                            HomeTab.PRINCIPAL -> Unit
                            HomeTab.AGUA -> onOpenWater()
                            HomeTab.LUZ -> onOpenElectricity()
                        }
                    },
                    onOpenAlerts = onOpenAlerts,
                )
            }

            item {
                BudgetArcCard(
                    title = "Gasto total mensual",
                    consumedText = formatCurrencyWhole(estimatedSpent),
                    budgetSubtitle = "de ${formatCurrencyWhole(totalBudget)} presupuestados",
                    progressFraction = usedFraction,
                    primaryArcColor = Color(0xFF1D6FE5),
                    secondaryArcColor = Color(0xFF1AA37A),
                    legendItems = listOf(
                        ArcLegendItem("Consumido", formatCurrencyWhole(estimatedSpent), Color(0xFF1D6FE5)),
                        ArcLegendItem("Esperado", formatCurrencyWhole(totalBudget), Color(0xFFE2E8F0)),
                        ArcLegendItem("Ahorro est.", formatCurrencyWhole(estimatedSavings), Color(0xFF16A34A)),
                    ),
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenBudgets),
                )
            }

            item {
                MonthlyHistoryCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    UtilityShortcutCard(
                        title = "GASTO LUZ",
                        valueText = Format.watts(summary.electricity.power),
                        subtitle = Format.kwh(summary.electricity.energyTodayKwh),
                        backgroundColor = Color(0xFFFFF8E1),
                        accentColor = Color(0xFFF59E0B),
                        emoji = "⚡",
                        onClick = onOpenElectricity,
                        modifier = Modifier.weight(1f),
                    )
                    UtilityShortcutCard(
                        title = "GASTO AGUA",
                        valueText = Format.liters(summary.water.litersToday),
                        subtitle = Format.flow(summary.water.flowLitersPerMinute),
                        backgroundColor = Color(0xFFEBF4FF),
                        accentColor = Color(0xFF2563EB),
                        emoji = "💧",
                        onClick = onOpenWater,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SmartHomeAssistantFab(
            onClick = onOpenSystemStatus,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 92.dp),
        )

        SmartHomeBottomBar(
            selectedSection = BottomNavSection.INICIO,
            onSelectSection = { section ->
                when (section) {
                    BottomNavSection.INICIO -> Unit
                    BottomNavSection.DISPOSITIVOS -> onOpenDevices()
                    BottomNavSection.PERFIL -> onOpenSystemStatus()
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun MonthlyHistoryCard(
    modifier: Modifier = Modifier,
) {
    val monthLabels = listOf("E", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    val barFractions = listOf(0.55f, 0.62f, 0.44f, 0.52f, 0.76f, 0.58f, 0.64f, 0.60f, 0.72f, 0.56f, 0.48f, 0.54f)
    val highlightedIndex = 8

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Histórico 2026",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1E293B),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEFF6FF),
                ) {
                    Text(
                        text = "Mensual",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2563EB),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                monthLabels.forEachIndexed { index, label ->
                    val isHighlighted = index == highlightedIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 3.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            val barModifier = if (isHighlighted) {
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barFractions[index])
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF1D6FE5), Color(0xFF1AA37A)),
                                        ),
                                    )
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barFractions[index])
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Color(0xFFE8EEF5))
                            }
                            Box(modifier = barModifier)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                            color = if (isHighlighted) Color(0xFF1D6FE5) else Color(0xFF94A3B8),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UtilityShortcutCard(
    title: String,
    valueText: String,
    subtitle: String,
    backgroundColor: Color,
    accentColor: Color,
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
                Text(
                    text = emoji,
                    fontSize = 15.sp,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0F172A),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569),
            )
        }
    }
}

private fun formatCurrencyWhole(amount: Double): String {
    return "$" + String.format(Locale.US, "%,.0f", amount)
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    SmartHomeTheme {
        DashboardScreen(
            state = DashboardUiState("Laura Méndez", LoadState.Success(PreviewData.dashboard)),
            onRetry = {},
            onOpenElectricity = {},
            onOpenWater = {},
            onOpenDevices = {},
            onOpenAlerts = {},
            onOpenBudgets = {},
            onOpenSystemStatus = {},
        )
    }
}
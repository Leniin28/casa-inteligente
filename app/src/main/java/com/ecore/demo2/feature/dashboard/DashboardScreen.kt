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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecore.demo2.R
import com.ecore.demo2.core.model.Budget
import com.ecore.demo2.core.model.DashboardSummary
import com.ecore.demo2.core.model.ResourceType
import com.ecore.demo2.core.ui.LoadState
import com.ecore.demo2.core.ui.components.ArcLegendItem
import com.ecore.demo2.core.ui.components.AutoRefreshEffect
import com.ecore.demo2.core.ui.components.BudgetArcCard
import com.ecore.demo2.core.ui.components.HomeTab
import com.ecore.demo2.core.ui.components.LoadStateContent
import com.ecore.demo2.core.ui.components.SmartHomeHeroHeader
import com.ecore.demo2.core.ui.format.Format
import com.ecore.demo2.core.ui.format.labelRes
import com.ecore.demo2.core.ui.preview.PreviewData
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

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
            .background(MaterialTheme.colorScheme.background),
    ) {
        LoadStateContent(state.summary, onRetry = onRetry, modifier = Modifier.fillMaxSize()) { summary ->
            DashboardContent(
                houseName = state.houseName,
                summary = summary,
                onOpenElectricity = onOpenElectricity,
                onOpenWater = onOpenWater,
                onOpenAlerts = onOpenAlerts,
                onOpenBudgets = onOpenBudgets,
            )
        }
    }
}

@Composable
private fun DashboardContent(
    houseName: String,
    summary: DashboardSummary,
    onOpenElectricity: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenBudgets: () -> Unit,
) {
    val electricityBudget = summary.budgets.firstOrNull { it.resourceType == ResourceType.ELECTRICITY }
    val waterBudget = summary.budgets.firstOrNull { it.resourceType == ResourceType.WATER }
    val primaryBudget = electricityBudget ?: waterBudget ?: summary.budgets.firstOrNull()
    val progress: Float = primaryBudget?.usedFraction?.toFloat()?.coerceIn(0f, 1f) ?: 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SmartHomeHeroHeader(
                userName = houseName,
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
                title = primaryBudget?.let { stringResource(R.string.budget_for_resource, stringResource(it.resourceType.labelRes)) } ?: stringResource(R.string.budget_per_resource),
                consumedText = formatBudgetUsage(primaryBudget),
                budgetSubtitle = formatBudgetLimit(primaryBudget),
                progressFraction = progress,
                primaryArcColor = Color(0xFF1D6FE5),
                secondaryArcColor = Color(0xFF1AA37A),
                legendItems = listOf(
                    ArcLegendItem(
                        label = stringResource(R.string.power_short),
                        value = formatBudgetUsage(electricityBudget),
                        dotColor = Color(0xFFF59E0B),
                    ),
                    ArcLegendItem(
                        label = stringResource(R.string.water),
                        value = formatBudgetUsage(waterBudget),
                        dotColor = Color(0xFF2563EB),
                    ),
                    ArcLegendItem(
                        label = stringResource(R.string.alerts),
                        value = summary.unreadAlerts.toString(),
                        dotColor = Color(0xFF16A34A),
                    ),
                ),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenBudgets),
            )
        }

        item {
            ResourceBudgetsCard(
                budgets = summary.budgets,
                onOpenBudgets = onOpenBudgets,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        item {
            MonthlyHistoryExampleCard(modifier = Modifier.padding(horizontal = 16.dp))
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                UtilityShortcutCard(
                    title = stringResource(R.string.electricity_usage_upper),
                    valueText = Format.watts(summary.electricity.power),
                    subtitle = stringResource(R.string.today_value, Format.kwh(summary.electricity.energyTodayKwh)),
                    backgroundColor = Color(0xFFFFF8E1),
                    accentColor = Color(0xFFF59E0B),
                    onClick = onOpenElectricity,
                    modifier = Modifier.weight(1f),
                )
                UtilityShortcutCard(
                    title = stringResource(R.string.water_usage_upper),
                    valueText = Format.liters(summary.water.litersToday),
                    subtitle = stringResource(R.string.flow_value, Format.flow(summary.water.flowLitersPerMinute)),
                    backgroundColor = Color(0xFFEBF4FF),
                    accentColor = Color(0xFF2563EB),
                    onClick = onOpenWater,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun formatBudgetUsage(budget: Budget?): String {
    if (budget == null) return stringResource(R.string.data_unavailable)
    return Format.usage(budget.currentUsage, budget.resourceType)
}

@Composable
private fun formatBudgetLimit(budget: Budget?): String {
    if (budget == null) return stringResource(R.string.no_budget_available)
    return stringResource(R.string.budget_limit_progress, Format.usage(budget.limit, budget.resourceType), Format.percent(budget.usedFraction))
}

@Composable
private fun ResourceBudgetsCard(
    budgets: List<Budget>,
    onOpenBudgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenBudgets),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.budgets_per_resource),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF1E293B),
            )
            if (budgets.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_stored_budgets),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                )
            } else {
                budgets.forEach { budget ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(budget.resourceType.labelRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF334155),
                        )
                        Text(
                            text = "${Format.usage(budget.currentUsage, budget.resourceType)} / ${Format.usage(budget.limit, budget.resourceType)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF0F172A),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyHistoryExampleCard(modifier: Modifier = Modifier) {
    val monthLabels = stringArrayResource(R.array.month_initials)
    val barFractions = listOf(0.55f, 0.62f, 0.44f, 0.52f, 0.76f, 0.58f, 0.64f, 0.60f, 0.72f, 0.56f, 0.48f, 0.54f)
    val highlightedIndex = 8

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.annual_history),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1E293B),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEFF6FF),
                ) {
                    Text(
                        text = stringResource(R.string.example_label),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2563EB),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(barFractions[index])
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .then(
                                        if (isHighlighted) {
                                            Modifier.background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFF1D6FE5), Color(0xFF1AA37A)),
                                                ),
                                            )
                                        } else {
                                            Modifier.background(Color(0xFFE8EEF5))
                                        },
                                    ),
                            )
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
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

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    SmartHomeTheme {
        DashboardScreen(
            state = DashboardUiState(summary = LoadState.Success(PreviewData.dashboard)),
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

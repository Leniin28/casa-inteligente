package com.ecore.demo2.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class HomeTab {
    PRINCIPAL,
    AGUA,
    LUZ,
}

enum class BottomNavSection {
    INICIO,
    DISPOSITIVOS,
    PERFIL,
}

data class ArcLegendItem(
    val label: String,
    val value: String,
    val dotColor: Color,
)

@Composable
fun SmartHomeHeroHeader(
    userName: String,
    activeTab: HomeTab,
    unreadAlerts: Int,
    onSelectTab: (HomeTab) -> Unit,
    onOpenAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val headerBrush = when (activeTab) {
        HomeTab.PRINCIPAL -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF1D6FE5), Color(0xFF1AA37A)),
        )
        HomeTab.AGUA -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF186AD6), Color(0xFF33A3E8)),
        )
        HomeTab.LUZ -> Brush.horizontalGradient(
            colors = listOf(Color(0xFF168A4B), Color(0xFF36B864)),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(headerBrush)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buenos días 👋",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = userName.ifBlank { "Laura Méndez" },
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(onClick = onOpenAlerts),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "🔔",
                        fontSize = 20.sp,
                    )
                    if (unreadAlerts > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = unreadAlerts.coerceAtMost(99).toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HomePillButton(
                    text = "PRINCIPAL",
                    selected = activeTab == HomeTab.PRINCIPAL,
                    leadingEmoji = null,
                    onClick = { onSelectTab(HomeTab.PRINCIPAL) },
                    modifier = Modifier.weight(1f),
                )
                HomePillButton(
                    text = "AGUA",
                    selected = activeTab == HomeTab.AGUA,
                    leadingEmoji = "💧",
                    onClick = { onSelectTab(HomeTab.AGUA) },
                    modifier = Modifier.weight(1f),
                )
                HomePillButton(
                    text = "LUZ",
                    selected = activeTab == HomeTab.LUZ,
                    leadingEmoji = "⚡",
                    onClick = { onSelectTab(HomeTab.LUZ) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HomePillButton(
    text: String,
    selected: Boolean,
    leadingEmoji: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) Color.White else Color.White.copy(alpha = 0.18f)
    val contentColor = if (selected) Color(0xFF1565C0) else Color.White

    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bgColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingEmoji != null) {
                Text(
                    text = leadingEmoji,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BudgetArcCard(
    title: String,
    consumedText: String,
    budgetSubtitle: String,
    progressFraction: Float,
    primaryArcColor: Color,
    secondaryArcColor: Color,
    legendItems: List<ArcLegendItem>,
    modifier: Modifier = Modifier,
    minLabel: String = "0",
    maxLabel: String = "máx",
) {
    val clampedProgress = progressFraction.coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF1E293B),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = minOf(size.width, size.height * 1.6f) - strokeWidth
                    val topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter / 2f) * 0.72f,
                    )
                    val arcSize = Size(diameter, diameter)
                    val startAngle = 180f
                    val sweepTotal = 180f

                    drawArc(
                        color = Color(0xFFE9EEF5),
                        startAngle = startAngle,
                        sweepAngle = sweepTotal,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )

                    val activeBrush = Brush.horizontalGradient(
                        colors = listOf(primaryArcColor, secondaryArcColor),
                    )
                    drawArc(
                        brush = activeBrush,
                        startAngle = startAngle,
                        sweepAngle = sweepTotal * clampedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset(y = 14.dp),
                ) {
                    Text(
                        text = consumedText,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F172A),
                    )
                    Text(
                        text = "consumido",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(minLabel, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Text(maxLabel, fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }

            Text(
                text = budgetSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                legendItems.forEach { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(item.dotColor),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.label, fontSize = 11.sp, color = Color(0xFF64748B))
                        Text(
                            text = item.value,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartHomeAssistantFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
) {
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = Color(0xFF5E4AE3),
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        modifier = modifier.size(size),
    ) {
        Text(
            text = "?",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

private data class NavBarEntry(
    val section: BottomNavSection,
    val label: String,
    val emoji: String,
)

@Composable
fun SmartHomeBottomBar(
    selectedSection: BottomNavSection,
    onSelectSection: (BottomNavSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = Color.White,
        tonalElevation = 4.dp,
    ) {
        val items = listOf(
            NavBarEntry(BottomNavSection.INICIO, "Inicio", "🏠"),
            NavBarEntry(BottomNavSection.DISPOSITIVOS, "Dispositivos", "📺"),
            NavBarEntry(BottomNavSection.PERFIL, "Perfil", "👤"),
        )
        items.forEach { entry ->
            val isSelected = selectedSection == entry.section
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectSection(entry.section) },
                icon = { Text(text = entry.emoji, fontSize = 18.sp) },
                label = { Text(text = entry.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF1D6FE5),
                    selectedTextColor = Color(0xFF1D6FE5),
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8),
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}
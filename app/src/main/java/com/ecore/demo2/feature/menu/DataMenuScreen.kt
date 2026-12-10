package com.ecore.demo2.feature.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

/** Pestaña "Datos": acceso a Electricidad, Agua, Dispositivos e Historial. */
@Composable
fun DataMenuScreen(
    onOpenElectricity: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    ScreenScaffold(title = "Datos y Monitoreo") { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DashboardMenuCard(title = "Electricidad (Luz)", subtitle = "Voltaje, potencia y consumo en vivo", onClick = onOpenElectricity)
            DashboardMenuCard(title = "Agua", subtitle = "Nivel de agua en porcentaje y caudal", onClick = onOpenWater)
            DashboardMenuCard(title = "Dispositivos", subtitle = "Luces LED y bomba de agua en tiempo real", onClick = onOpenDevices)
            DashboardMenuCard(title = "Historial", subtitle = "Registros y métricas anteriores", onClick = onOpenHistory)
        }
    }
}

@Composable
internal fun DashboardMenuCard(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DataMenuScreenPreview() {
    SmartHomeTheme { DataMenuScreen({}, {}, {}, {}) }
}

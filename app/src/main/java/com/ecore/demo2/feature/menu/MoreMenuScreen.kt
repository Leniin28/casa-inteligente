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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ecore.demo2.core.ui.components.ScreenScaffold
import com.ecore.demo2.core.ui.theme.SmartHomeTheme

/** Pestaña "Más": presupuestos, perfil, ajustes, estado del sistema y acerca de. */
@Composable
fun MoreMenuScreen(
    onOpenBudgets: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSystemStatus: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    ScreenScaffold(title = "Más Opciones") { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DashboardMenuCard(title = "Presupuestos", subtitle = "Límites de consumo para luz y agua", onClick = onOpenBudgets)
            DashboardMenuCard(title = "Perfil", subtitle = "Información de cuenta y usuario", onClick = onOpenProfile)
            DashboardMenuCard(title = "Ajustes", subtitle = "Configuración de la casa y conexión", onClick = onOpenSettings)
            DashboardMenuCard(title = "Estado del sistema", subtitle = "Conexión con backend y ESP32", onClick = onOpenSystemStatus)
            DashboardMenuCard(title = "Acerca de", subtitle = "Información de la versión y desarrolladores", onClick = onOpenAbout)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoreMenuScreenPreview() {
    SmartHomeTheme { MoreMenuScreen({}, {}, {}, {}, {}) }
}

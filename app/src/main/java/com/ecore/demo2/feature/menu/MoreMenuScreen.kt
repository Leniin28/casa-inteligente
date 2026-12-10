package com.ecore.demo2.feature.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ecore.demo2.R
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
    ScreenScaffold(title = stringResource(R.string.more_options)) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DashboardMenuCard(title = stringResource(R.string.budgets), subtitle = stringResource(R.string.budgets_menu_description), onClick = onOpenBudgets)
            DashboardMenuCard(title = stringResource(R.string.profile), subtitle = stringResource(R.string.profile_menu_description), onClick = onOpenProfile)
            DashboardMenuCard(title = stringResource(R.string.settings), subtitle = stringResource(R.string.settings_menu_description), onClick = onOpenSettings)
            DashboardMenuCard(title = stringResource(R.string.system_status), subtitle = stringResource(R.string.status_menu_description), onClick = onOpenSystemStatus)
            DashboardMenuCard(title = stringResource(R.string.about), subtitle = stringResource(R.string.about_menu_description), onClick = onOpenAbout)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoreMenuScreenPreview() {
    SmartHomeTheme { MoreMenuScreen({}, {}, {}, {}, {}) }
}

package com.ecore.demo2.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import com.ecore.demo2.R

/**
 * Contenedor principal: barra inferior + NavHost.
 * También redirige a Login o a Inicio cuando cambia la sesión.
 */
@Composable
fun SmartHomeApp(
    isLoggedIn: Boolean?,
    termsAccepted: Boolean?,
    onAcceptTerms: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    LaunchedEffect(isLoggedIn, termsAccepted, currentDestination) {
        val loggedIn = isLoggedIn ?: return@LaunchedEffect
        val accepted = termsAccepted ?: return@LaunchedEffect

        val destination = navController.currentDestination
        val onAuthScreen = destination != null &&
                AUTH_ROUTES.any { destination.hasRoute(it) }

        val onSplash = destination?.hasRoute(Routes.Splash::class) ?: true

        when {
            loggedIn && (onSplash || onAuthScreen) -> {
                navController.navigate(Routes.HomeGraph) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                }
            }

            !loggedIn && onSplash -> {
                navController.navigate(
                    if (accepted) Routes.Login else Routes.Terms
                ) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                }
            }

            !loggedIn && !onAuthScreen -> {
                navController.navigate(
                    if (accepted) Routes.Login else Routes.Terms
                ) {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                }
            }
        }
    }

    val showBottomBar = isLoggedIn == true &&
            TopLevelDestination.entries.any { currentDestination.isInGraph(it) }

    Scaffold(
        // Cada pantalla gestiona su barra superior; aquí solo se reserva la barra inferior.
        contentWindowInsets = WindowInsets(0),
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(Routes.AssistantGraph) {
                            launchSingleTop = true
                        }
                    },
                    shape = CircleShape,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_assistant),
                        contentDescription = "Abrir asistente",
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination.isInGraph(destination),
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            onAcceptTerms = onAcceptTerms
        )
    }
}

//Autenticacion Terminos y condiciones
private val AUTH_ROUTES = listOf(
    Routes.Terms::class,
    Routes.Login::class,
    Routes.Register::class,
    Routes.ForgotPassword::class
)
private fun NavDestination?.isInGraph(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.graphClass) } == true

private fun NavController.navigateToTopLevel(destination: TopLevelDestination) {
    if (destination == TopLevelDestination.HOME) {
        navigate(Routes.HomeGraph) {
            popUpTo(Routes.HomeGraph) { inclusive = true }
            launchSingleTop = true
        }
        return
    }

    navigate(destination.graph) {
        // Vuelve a Inicio al pulsar "atrás" y conserva el estado de cada pestaña.
        popUpTo(Routes.Dashboard) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
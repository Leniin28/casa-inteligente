package com.ecore.demo2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.ecore.demo2.core.ui.theme.SmartHomeTheme
import com.ecore.demo2.navigation.AppViewModel
import com.ecore.demo2.navigation.LocalNetworkPermissionEffect
import com.ecore.demo2.navigation.SmartHomeApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var keepSplash = true

    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        splashScreen.setKeepOnScreenCondition {
            keepSplash
        }

        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            delay(1000)

            keepSplash = false
        }

        enableEdgeToEdge()

        setContent {

            val appViewModel: AppViewModel = hiltViewModel()

            val themeMode by appViewModel.themeMode.collectAsStateWithLifecycle()
            val isLoggedIn by appViewModel.isLoggedIn.collectAsStateWithLifecycle()
            val termsAccepted by appViewModel.termsAccepted.collectAsStateWithLifecycle()
            val dataSource by appViewModel.dataSource.collectAsStateWithLifecycle()

            SmartHomeTheme(themeMode = themeMode) {

                LocalNetworkPermissionEffect(dataSource)

                SmartHomeApp(
                    isLoggedIn = isLoggedIn,
                    termsAccepted = termsAccepted,
                    onAcceptTerms = appViewModel::acceptTerms
                )
            }
        }
    }
}

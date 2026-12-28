package com.javiimiralles.openmoney

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiimiralles.openmoney.data.model.AppearanceMode
import com.javiimiralles.openmoney.ui.navigation.OpenMoneyNavHost
import com.javiimiralles.openmoney.ui.screens.recurring.RecurringHostViewModel
import com.javiimiralles.openmoney.ui.theme.OpenMoneyTheme

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer
        get() = (application as OpenMoneyApp).container

    private val recurringHostViewModel: RecurringHostViewModel by viewModels {
        RecurringHostViewModel.factory(appContainer.recurringEngine)
    }

    private val foregroundObserver = object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            recurringHostViewModel.runNow()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ProcessLifecycleOwner.get().lifecycle.addObserver(foregroundObserver)

        setContent {
            val appearanceMode by appContainer.settingsRepository
                .observeAppearanceMode()
                .collectAsStateWithLifecycle(initialValue = AppearanceMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (appearanceMode) {
                AppearanceMode.SYSTEM -> systemDark
                AppearanceMode.LIGHT -> false
                AppearanceMode.DARK -> true
            }
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.TRANSPARENT,
                        darkScrim = Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            OpenMoneyTheme(darkTheme = darkTheme) {
                OpenMoneyNavHost(
                    container = appContainer,
                    recurringHostViewModel = recurringHostViewModel,
                )
            }
        }
    }

    override fun onDestroy() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(foregroundObserver)
        super.onDestroy()
    }
}

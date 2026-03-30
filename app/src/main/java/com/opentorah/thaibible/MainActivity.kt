package com.opentorah.thaibible

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentorah.thaibible.ui.adaptive.AdaptiveScaffold
import com.opentorah.thaibible.ui.theme.ThaiBlibleTheme
import com.opentorah.thaibible.ui.theme.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as App
        setContent {
            val themeMode by app.userPreferences.themeMode.collectAsStateWithLifecycle(
                initialValue = ThemeMode.NORMAL
            )
            val scope = rememberCoroutineScope()
            val windowSizeClass = calculateWindowSizeClass(this)
            ThaiBlibleTheme(themeMode = themeMode) {
                AdaptiveScaffold(
                    windowWidthSizeClass = windowSizeClass.widthSizeClass,
                    themeMode = themeMode,
                    onCycleTheme = { scope.launch { app.userPreferences.cycleThemeMode(themeMode) } }
                )
            }
        }
    }
}

package com.kyansoftco.instore.ordering

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.domain.api.BarcodeScannerProvider
import com.kyansoftco.instore.ordering.core.hardware.scanner.drivers.HardwareKeyScannerDecoder
import com.kyansoftco.instore.ordering.core.navigation.EntryInstaller
import com.kyansoftco.instore.ordering.ui.MainApp
import com.kyansoftco.instore.ordering.ui.SplashScreen
import com.kyansoftco.instore.ordering.ui.rememberMainAppState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var entryInstallers: Set<@JvmSuppressWildcards EntryInstaller>

    @Inject
    lateinit var barcodeScannerProvider: BarcodeScannerProvider

    @Inject
    lateinit var keyScannerDecoder: HardwareKeyScannerDecoder

    private val viewModel: MainActivityViewModel by viewModels()

    // Allocated once instead of on every key event.
    private val onKeyScanned: (String) -> Unit = { barcode ->
        barcodeScannerProvider.emitScannedBarcode(barcode)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition { viewModel.startDestination.value == null }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        hideSystemUi()

        setContent {
            MainActivityContent(viewModel = viewModel, entryInstallers = entryInstallers)
        }
    }

    override fun onResume() {
        super.onResume()
        barcodeScannerProvider.onAppResume()
    }

    override fun onPause() {
        super.onPause()
        barcodeScannerProvider.onAppPause()
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val consumedByScanner = keyScannerDecoder.handleKeyEvent(event, onKeyScanned)
        return consumedByScanner || super.dispatchKeyEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        hideSystemUi()
    }

    private fun hideSystemUi() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}

/**
 * Root composable content of [MainActivity]. Kept out of `setContent {}` so it can be
 * previewed/tested on its own and `onCreate` only wires up the activity.
 */
@Composable
private fun MainActivityContent(
    viewModel: MainActivityViewModel,
    entryInstallers: Set<EntryInstaller>,
) {
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()

    // Content is rendered once the start destination is known.
    startDestination?.let { initialKey ->
        val appState = rememberMainAppState(rootStartKey = initialKey)

        // Saveable so rotation / process recreation doesn't replay the splash.
        var isSplashVisible by rememberSaveable { mutableStateOf(true) }

        KyanTheme(
            darkTheme = false,
            disableDynamicTheming = true,
        ) {
            if (isSplashVisible) {
                SplashScreen(onSplashFinished = { isSplashVisible = false })
            } else {
                MainApp(
                    appState = appState,
                    entryInstallers = entryInstallers,
                    viewModel = viewModel,
                )
            }
        }
    }
}

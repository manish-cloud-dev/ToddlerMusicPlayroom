package com.toddler.musicplayroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.toddler.musicplayroom.audio.ProceduralSoundEngine
import com.toddler.musicplayroom.ui.screens.AnimalDrumScreen
import com.toddler.musicplayroom.ui.screens.FingerPaintSynthScreen
import com.toddler.musicplayroom.ui.screens.FollowLightsPianoScreen
import com.toddler.musicplayroom.ui.screens.HomePlayroomScreen
import com.toddler.musicplayroom.ui.screens.PlayroomDestination
import com.toddler.musicplayroom.ui.screens.XylophoneScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()

        setContent {
            val soundEngine = remember { ProceduralSoundEngine() }
            var currentDestination by remember { mutableStateOf<PlayroomDestination?>(null) }

            DisposableEffect(Unit) {
                onDispose { soundEngine.release() }
            }

            // Prevent system back gesture from exiting while a toddler is playing
            BackHandler(enabled = true) {
                // Intentionally consumed; exit only via 2.5s ParentGateBackButton
            }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (currentDestination) {
                        null -> HomePlayroomScreen(
                            onSelectDestination = { currentDestination = it }
                        )
                        PlayroomDestination.XYLOPHONE -> XylophoneScreen(
                            soundEngine = soundEngine,
                            onBack = { currentDestination = null }
                        )
                        PlayroomDestination.DRUMS -> AnimalDrumScreen(
                            soundEngine = soundEngine,
                            onBack = { currentDestination = null }
                        )
                        PlayroomDestination.SYNTH -> FingerPaintSynthScreen(
                            soundEngine = soundEngine,
                            onBack = { currentDestination = null }
                        )
                        PlayroomDestination.PIANO -> FollowLightsPianoScreen(
                            soundEngine = soundEngine,
                            onBack = { currentDestination = null }
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

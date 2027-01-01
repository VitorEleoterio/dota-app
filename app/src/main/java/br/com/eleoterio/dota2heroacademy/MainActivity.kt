package br.com.eleoterio.dota2heroacademy

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import br.com.eleoterio.dota2heroacademy.ui.home.HomeScreen
import br.com.eleoterio.dota2heroacademy.ui.opening.OpeningScreen
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            DotaHeroAcademyTheme {
                var showOpening by remember { mutableStateOf(true) }

                Crossfade(
                    targetState = showOpening,
                    animationSpec = tween(durationMillis = 450),
                    label = "opening_to_home"
                ) { isOpening ->
                    if (isOpening) {
                        OpeningScreen(onFinished = { showOpening = false })
                    } else {
                        HomeScreen()
                    }
                }
            }
        }
    }
}

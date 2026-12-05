package com.quadai.shield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.quadai.shield.ui.IntroScreen
import com.quadai.shield.ui.analyze.AnalyzeRoute
import com.quadai.shield.ui.theme.QuadShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuadShieldTheme {
                // Show the event title card once per launch, then crossfade into
                // the checker so the app feels like part of PromptWars.
                var showIntro by rememberSaveable { mutableStateOf(true) }
                Crossfade(
                    targetState = showIntro,
                    animationSpec = tween(durationMillis = 420),
                    label = "intro-crossfade",
                ) { intro ->
                    if (intro) {
                        IntroScreen(onFinished = { showIntro = false })
                    } else {
                        AnalyzeRoute()
                    }
                }
            }
        }
    }
}

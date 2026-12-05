package com.quadai.shield

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.quadai.shield.ui.IntroScreen
import com.quadai.shield.ui.analyze.AnalyzeRoute
import com.quadai.shield.ui.theme.QuadShieldTheme

class MainActivity : ComponentActivity() {

    /** Set when the app is opened from the share sheet or text-selection menu. */
    private val incomingMessage = mutableStateOf<IncomingMessage?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incomingMessage.value = readIncoming(intent)
        enableEdgeToEdge()
        setContent {
            QuadShieldTheme {
                // A share is an explicit request to check something, so skip the
                // event title card and land directly on the result.
                val startWithIntro = incomingMessage.value == null
                var showIntro by rememberSaveable { mutableStateOf(startWithIntro) }
                val incoming = incomingMessage.value

                // If a message is shared while the title card is on screen,
                // skip straight to the check.
                LaunchedEffect(incoming?.requestId) {
                    if (incoming != null) showIntro = false
                }

                Crossfade(
                    targetState = showIntro,
                    animationSpec = tween(durationMillis = 420),
                    label = "intro-crossfade",
                ) { intro ->
                    if (intro) {
                        IntroScreen(onFinished = { showIntro = false })
                    } else {
                        AnalyzeRoute(incomingMessage = incoming)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIncoming(intent)?.let { incomingMessage.value = it }
    }

    private fun readIncoming(intent: Intent?): IncomingMessage? {
        val raw = when (intent?.action) {
            Intent.ACTION_SEND -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            else -> null
        }?.toString()?.trim()

        if (raw.isNullOrEmpty()) return null
        return IncomingMessage(
            text = raw.take(MAX_INCOMING_CHARS),
            requestId = System.nanoTime(),
        )
    }

    private companion object {
        const val MAX_INCOMING_CHARS = 4_000
    }
}

package com.quadai.shield.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quadai.shield.R
import com.quadai.shield.ui.components.QuadTicker
import com.quadai.shield.ui.theme.ArchivoBlack
import com.quadai.shield.ui.theme.QuadCrimson
import com.quadai.shield.ui.theme.QuadGray
import com.quadai.shield.ui.theme.QuadInk
import com.quadai.shield.ui.theme.QuadPaper
import com.quadai.shield.ui.theme.QuadPaperWarm
import kotlinx.coroutines.delay

/**
 * A short, skippable title card in the event's own visual language:
 * Quad AI wordmark, crimson accent, PromptWars badge, and the running ticker.
 * It doubles as the app's "belongs to this event" moment in the demo.
 */
@Composable
fun IntroScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "introAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.9f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "introScale",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2_600)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuadPaper)
            .clickable { onFinished() }
            .semantics {
                contentDescription = "Quad AI Shield. PromptWars × Quad AI. Tap to continue."
            }
            .systemBarsPadding()
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(QuadCrimson),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shield),
                    contentDescription = null,
                    tint = QuadPaper,
                    modifier = Modifier.size(42.dp),
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.brand_quad),
                fontFamily = ArchivoBlack,
                fontSize = 30.sp,
                color = QuadInk,
                letterSpacing = (-0.5).sp,
            )
            Text(
                text = stringResource(R.string.brand_shield),
                fontFamily = ArchivoBlack,
                fontSize = 58.sp,
                color = QuadCrimson,
                letterSpacing = (-1).sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.intro_title),
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                color = QuadInk,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.intro_sub),
                style = MaterialTheme.typography.bodyLarge,
                color = QuadGray,
            )
            Spacer(Modifier.height(16.dp))
            Surface(color = QuadPaperWarm, shape = RoundedCornerShape(50)) {
                Text(
                    text = stringResource(R.string.intro_kicker),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = QuadCrimson,
                    letterSpacing = 2.sp,
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.intro_events),
                style = MaterialTheme.typography.bodySmall,
                color = QuadGray,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Surface(color = QuadInk, shape = RoundedCornerShape(50)) {
                Text(
                    text = stringResource(R.string.event_badge),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = QuadPaper,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(16.dp))
            QuadTicker()
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.intro_skip),
                style = MaterialTheme.typography.bodySmall,
                color = QuadGray,
            )
        }
    }
}

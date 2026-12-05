package com.quadai.shield.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quadai.shield.R
import com.quadai.shield.ui.theme.QuadCrimson
import com.quadai.shield.ui.theme.QuadGray
import com.quadai.shield.ui.theme.QuadInk
import com.quadai.shield.ui.theme.QuadPaper
import com.quadai.shield.ui.theme.QuadPaperWarm
import kotlinx.coroutines.delay

/**
 * A short, skippable product title card using Quad AI's real wordmark.
 * It appears once per launch, never when the user shares a message in.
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
        targetValue = if (visible) 1f else 0.94f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "introScale",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2_200)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(QuadPaper)
            .clickable { onFinished() }
            .semantics {
                contentDescription = "Quad AI Shield. Spot it. Stop it. Tap to continue."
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
            Image(
                painter = painterResource(R.drawable.quad_ai_wordmark),
                contentDescription = stringResource(R.string.brand_content_desc),
                modifier = Modifier.height(46.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(20.dp))
            Surface(color = QuadPaperWarm, shape = RoundedCornerShape(50)) {
                Text(
                    text = stringResource(R.string.intro_kicker),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = QuadCrimson,
                    letterSpacing = 2.sp,
                )
            }
            Spacer(Modifier.height(28.dp))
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
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.intro_skip),
                style = MaterialTheme.typography.bodySmall,
                color = QuadGray,
            )
        }
    }
}

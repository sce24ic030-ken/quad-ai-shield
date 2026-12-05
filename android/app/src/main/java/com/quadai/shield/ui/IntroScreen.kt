package com.quadai.shield.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quadai.shield.R
import com.quadai.shield.ui.analyze.BrandRow
import com.quadai.shield.ui.theme.QuadCrimson
import com.quadai.shield.ui.theme.QuadGray
import com.quadai.shield.ui.theme.QuadInk
import com.quadai.shield.ui.theme.QuadPaper
import com.quadai.shield.ui.theme.QuadPaperWarm
import kotlinx.coroutines.delay

/**
 * A short, skippable product title card that uses the same header, type scale,
 * paper surfaces, crimson accent and pill buttons as the rest of the app.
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
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "introScale",
    )
    val rise by animateDpAsState(
        targetValue = if (visible) 0.dp else 18.dp,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "introRise",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(3_000)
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
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BrandRow()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    modifier = Modifier.graphicsLayer {
                        this.alpha = alpha
                        scaleX = scale
                        scaleY = scale
                        translationY = rise.toPx()
                    },
                ) {
                    Text(
                        text = stringResource(R.string.intro_kicker),
                        style = MaterialTheme.typography.labelLarge,
                        color = QuadCrimson,
                        letterSpacing = 1.5.sp,
                    )
                    Spacer(Modifier.height(14.dp))

                    val title = stringResource(R.string.intro_title)
                    val accentStart = title.indexOf("STOP IT")
                    Text(
                        text = buildAnnotatedString {
                            append(title)
                            if (accentStart > 0) {
                                addStyle(
                                    SpanStyle(
                                        color = QuadCrimson,
                                        fontStyle = FontStyle.Italic,
                                        fontFamily = FontFamily.Serif,
                                    ),
                                    accentStart,
                                    title.length,
                                )
                            }
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = QuadInk,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.intro_sub),
                        style = MaterialTheme.typography.bodyLarge,
                        color = QuadGray,
                    )
                    Spacer(Modifier.height(28.dp))
                    IntroTrustCard()
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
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
                Button(
                    onClick = onFinished,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(stringResource(R.string.intro_cta))
                    Spacer(Modifier.width(8.dp))
                    Text("→", fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun IntroTrustCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = QuadPaperWarm,
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IntroTrustRow(Icons.Filled.Lock, R.string.trust_private)
            IntroTrustRow(Icons.Filled.CheckCircle, R.string.trust_on_device)
            IntroTrustRow(Icons.Filled.Search, R.string.trust_offline)
        }
    }
}

@Composable
private fun IntroTrustRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    labelRes: Int,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = QuadCrimson,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

package com.quadai.shield.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quadai.shield.R
import com.quadai.shield.ui.theme.QuadCrimson

/**
 * The crimson ticker that runs across Quad AI's site, reused here as a moving
 * reminder of the product promise. It is decorative, so TalkBack skips it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuadTicker(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(QuadCrimson)
            .clearAndSetSemantics { },
    ) {
        Text(
            text = stringResource(R.string.ticker).repeat(3),
            modifier = Modifier
                .basicMarquee(iterations = Int.MAX_VALUE)
                .padding(horizontal = 16.dp, vertical = 9.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )
    }
}

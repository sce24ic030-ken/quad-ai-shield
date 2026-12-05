package com.quadai.shield.ui.analyze

import android.content.Context
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quadai.shield.R
import com.quadai.shield.IncomingMessage
import com.quadai.shield.data.AnalysisResult
import com.quadai.shield.data.AnalysisSource
import com.quadai.shield.data.RiskLevel
import com.quadai.shield.data.RiskSignal
import com.quadai.shield.data.Sample
import com.quadai.shield.data.ScamMove
import com.quadai.shield.data.buildReportPack
import com.quadai.shield.data.scamScript
import com.quadai.shield.ui.theme.QuadCrimson
import com.quadai.shield.ui.theme.QuadInk
import com.quadai.shield.ui.theme.QuadPaper
import com.quadai.shield.ui.theme.QuadPaperWarm
import com.quadai.shield.ui.theme.QuadShieldTheme
import java.util.Locale
import kotlinx.coroutines.launch

/** The three purposes of the app, always one tap apart. */
enum class AppTab(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
) {
    CHECK(R.string.tab_check, Icons.Filled.Search, TestTags.TAB_CHECK),
    TYPES(R.string.tab_types, Icons.Filled.Warning, TestTags.TAB_TYPES),
    HELP(R.string.tab_help, Icons.Filled.Phone, TestTags.TAB_HELP),
}

@Composable
fun AnalyzeRoute(
    incomingMessage: IncomingMessage? = null,
    viewModel: AnalyzeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.CHECK) }

    // A message shared from WhatsApp, SMS, or any other app is checked once
    // per share and always lands on the Check tab.
    LaunchedEffect(incomingMessage?.requestId) {
        val incoming = incomingMessage ?: return@LaunchedEffect
        selectedTab = AppTab.CHECK
        viewModel.checkIncoming(incoming.text)
    }

    AnalyzeScreen(
        state = state,
        aiAvailable = viewModel.aiAvailable,
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it },
        onTextChange = viewModel::onTextChange,
        onClear = viewModel::clear,
        onAnalyze = viewModel::analyze,
        onExplain = viewModel::explainWithAi,
        onSample = viewModel::useSample,
        onTrySample = { sample ->
            viewModel.useSample(sample)
            selectedTab = AppTab.CHECK
        },
    )
}

@Composable
fun AnalyzeScreen(
    state: AnalyzeUiState,
    aiAvailable: Boolean,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    onAnalyze: () -> Unit,
    onExplain: () -> Unit,
    onSample: (Sample) -> Unit,
    modifier: Modifier = Modifier,
    selectedTab: AppTab = AppTab.CHECK,
    onTabSelected: (AppTab) -> Unit = {},
    onTrySample: (Sample) -> Unit = onSample,
) {
    val listState = rememberLazyListState()
    val result = state.result
    val context = LocalContext.current
    val speech = rememberSpeechReader()
    val scope = rememberCoroutineScope()

    // A fresh launch always starts at the top of the chosen tab.
    LaunchedEffect(Unit) { listState.scrollToItem(0) }

    // Bring the result into view after a check, especially on small phones
    // where the input card fills the first screen. Stop any previous readout.
    LaunchedEffect(result, selectedTab) {
        speech.stop()
        if (selectedTab == AppTab.CHECK && result != null) {
            listState.animateScrollToItem(3)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { AppTabBar(selected = selectedTab, onSelected = onTabSelected) },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            when (selectedTab) {
                AppTab.CHECK -> {
                    item(key = "header") { Header() }
                    item(key = "trust") { TrustStrip() }
                    item(key = "input") {
                        InputCard(
                            text = state.text,
                            isAnalyzing = state.isAnalyzing,
                            onTextChange = onTextChange,
                            onClear = onClear,
                            onAnalyze = onAnalyze,
                            onSample = onSample,
                        )
                    }
                    if (result != null) {
                        item(key = "result") {
                            ResultCard(
                                result = result,
                                message = state.text,
                                aiAvailable = aiAvailable,
                                isExplaining = state.isExplaining,
                                aiFailed = state.aiFailed,
                                onExplain = onExplain,
                                onReadAloud = { speech.speak(result.spokenText(context)) },
                                onCheckAnother = {
                                    onClear()
                                    scope.launch { listState.animateScrollToItem(2) }
                                },
                            )
                        }
                    } else {
                        item(key = "checks") { WhatWeCheckCard() }
                    }
                    item(key = "tips") { SafetyTips() }
                    item(key = "footer") { Footer() }
                }

                AppTab.TYPES -> scamTypesContent(onTrySample = onTrySample)
                AppTab.HELP -> helpContent()
            }
        }
    }
}

@Composable
private fun AppTabBar(selected: AppTab, onSelected: (AppTab) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AppTab.entries.forEach { tab ->
                val active = tab == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .selectable(
                            selected = active,
                            onClick = { onSelected(tab) },
                            role = Role.Tab,
                        )
                        .testTag(tab.tag)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) QuadPaperWarm else Color.Transparent)
                            .padding(horizontal = 18.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (active) QuadCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) QuadCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BrandRow()

        val hero = stringResource(R.string.hero_title)
        val accentStart = hero.indexOf("costs you")
        Text(
            text = buildAnnotatedString {
                append(hero)
                if (accentStart > 0) {
                    addStyle(
                        SpanStyle(
                            color = QuadCrimson,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif,
                        ),
                        accentStart,
                        hero.length,
                    )
                }
            },
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.hero_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrustStrip() {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TrustItem(Icons.Filled.Lock, R.string.trust_private)
        TrustItem(Icons.Filled.CheckCircle, R.string.trust_on_device)
        TrustItem(Icons.Filled.Search, R.string.trust_offline)
    }
}

@Composable
private fun TrustItem(icon: ImageVector, @StringRes labelRes: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = QuadCrimson,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun BrandRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.quad_ai_wordmark),
            contentDescription = stringResource(R.string.brand_content_desc),
            modifier = Modifier.height(25.dp),
            contentScale = ContentScale.Fit,
        )
        Spacer(Modifier.weight(1f))
        Surface(color = QuadPaperWarm, shape = RoundedCornerShape(50)) {
            Text(
                text = stringResource(R.string.brand_product),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = QuadCrimson,
            )
        }
    }
}

@Composable
private fun InputCard(
    text: String,
    isAnalyzing: Boolean,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    onAnalyze: () -> Unit,
    onSample: (Sample) -> Unit,
) {
    val context = LocalContext.current

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        val clip = clipboard.primaryClip ?: return
        if (clip.itemCount == 0) return
        val value = clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
        if (value.isNotBlank()) {
            onTextChange(value.take(AnalyzeViewModel.MAX_INPUT))
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.input_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = { pasteFromClipboard() },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(TestTags.PASTE),
                ) {
                    Text(stringResource(R.string.paste))
                }
                if (text.isNotEmpty()) {
                    TextButton(
                        onClick = onClear,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.clear))
                    }
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestTags.INPUT),
                placeholder = { Text(stringResource(R.string.input_placeholder)) },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                ),
                supportingText = {
                    Text(
                        text = stringResource(
                            R.string.char_count,
                            text.length,
                            AnalyzeViewModel.MAX_INPUT,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
            )

            Text(
                text = stringResource(R.string.share_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(R.string.samples_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val fadeColor = MaterialTheme.colorScheme.surface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, fadeColor),
                            ),
                            topLeft = Offset(size.width - 24.dp.toPx(), 0f),
                            size = Size(24.dp.toPx(), size.height),
                        )
                    },
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Sample.entries.forEach { sample ->
                        FilterChip(
                            selected = false,
                            onClick = { onSample(sample) },
                            label = { Text(stringResource(sample.labelRes)) },
                        )
                    }
                }
            }

            Button(
                onClick = onAnalyze,
                enabled = text.isNotBlank() && !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag(TestTags.ANALYZE),
                shape = RoundedCornerShape(50),
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.analyzing))
                } else {
                    Text(stringResource(R.string.analyze))
                }
            }
        }
    }
}

@Composable
private fun WhatWeCheckCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle(R.string.what_we_check)
            CheckRow(R.string.check_1)
            CheckRow(R.string.check_2)
            CheckRow(R.string.check_3)
            CheckRow(R.string.check_4)
        }
    }
}

@Composable
private fun CheckRow(@StringRes textRes: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ResultCard(
    result: AnalysisResult,
    message: String,
    aiAvailable: Boolean,
    isExplaining: Boolean,
    aiFailed: Boolean,
    onExplain: () -> Unit,
    onReadAloud: () -> Unit,
    onCheckAnother: () -> Unit,
) {
    val context = LocalContext.current
    val accent = result.level.accent()
    val shareText = stringResource(
        R.string.share_body,
        result.headline,
        result.score,
        result.actions.firstOrNull().orEmpty(),
    )
    val shareTitle = stringResource(R.string.share_title)
    val reportTitle = stringResource(R.string.report_pack_title)
    val script = remember(result) { scamScript(result) }
    val reportPack = remember(result, message) { buildReportPack(result, message) }

    fun shareWarning() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(send, shareTitle))
    }

    fun shareReportPack() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, reportPack)
        }
        context.startActivity(Intent.createChooser(send, reportTitle))
    }

    fun callHelpline() {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1930")))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestTags.RESULT)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VerdictBanner(level = result.level)

            if (result.level == RiskLevel.HIGH) {
                Button(
                    onClick = { callHelpline() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag(TestTags.CALL_HELPLINE),
                    shape = RoundedCornerShape(50),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.call_helpline))
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                RiskGauge(score = result.score, level = result.level)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.result_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(result.level.labelRes()),
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                    )
                    Text(
                        text = result.headline,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Text(
                text = result.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (message.isNotBlank()) {
                Surface(
                    color = QuadPaperWarm,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.checked_message),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (script.isNotEmpty()) {
                ScamScriptCard(moves = script)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(R.string.signals_title)
                if (result.signals.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.no_signals),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                } else {
                    result.signals.forEach { signal ->
                        SignalRow(signal = signal, accent = accent)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(R.string.actions_title)
                result.actions.forEachIndexed { index, action ->
                    ActionRow(number = index + 1, action = action)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onReadAloud,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.read_aloud), maxLines = 1)
                }
                OutlinedButton(
                    onClick = { shareWarning() },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.share_warning), maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = { shareReportPack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(50),
            ) {
                Text(stringResource(R.string.report_pack))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (result.source == AnalysisSource.GEMINI) {
                        Icons.Filled.Info
                    } else {
                        Icons.Filled.CheckCircle
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(
                        if (result.source == AnalysisSource.GEMINI) {
                            R.string.source_gemini
                        } else {
                            R.string.source_on_device
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (aiAvailable) {
                    TextButton(
                        onClick = onExplain,
                        enabled = !isExplaining,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag(TestTags.AI_BUTTON),
                    ) {
                        if (isExplaining) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.explaining_ai))
                        } else {
                            Text(stringResource(R.string.explain_ai))
                        }
                    }
                }
            }

            if (aiFailed) {
                Text(
                    text = stringResource(R.string.ai_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Text(
                text = stringResource(R.string.privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedButton(
                onClick = onCheckAnother,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag(TestTags.CHECK_ANOTHER),
                shape = RoundedCornerShape(50),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.check_another))
            }
        }
    }
}

@Composable
private fun VerdictBanner(level: RiskLevel) {
    val container = when (level) {
        RiskLevel.HIGH -> MaterialTheme.colorScheme.error
        RiskLevel.CAUTION -> MaterialTheme.colorScheme.secondary
        RiskLevel.SAFE -> MaterialTheme.colorScheme.tertiary
    }
    val onContainer = when (level) {
        RiskLevel.HIGH -> MaterialTheme.colorScheme.onError
        RiskLevel.CAUTION -> MaterialTheme.colorScheme.onSecondary
        RiskLevel.SAFE -> MaterialTheme.colorScheme.onTertiary
    }
    val word = stringResource(
        when (level) {
            RiskLevel.HIGH -> R.string.verdict_stop
            RiskLevel.CAUTION -> R.string.verdict_caution
            RiskLevel.SAFE -> R.string.verdict_safe
        },
    )
    val instruction = stringResource(
        when (level) {
            RiskLevel.HIGH -> R.string.verdict_stop_sub
            RiskLevel.CAUTION -> R.string.verdict_caution_sub
            RiskLevel.SAFE -> R.string.verdict_safe_sub
        },
    )

    Surface(color = container, shape = RoundedCornerShape(20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = when (level) {
                    RiskLevel.HIGH -> Icons.Filled.Warning
                    RiskLevel.CAUTION -> Icons.Filled.Info
                    RiskLevel.SAFE -> Icons.Filled.CheckCircle
                },
                contentDescription = null,
                tint = onContainer,
                modifier = Modifier.size(34.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = word,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = onContainer,
                )
                Text(
                    text = instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = onContainer,
                )
            }
        }
    }
}

@Composable
private fun RiskGauge(score: Int, level: RiskLevel) {
    val progress by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 700),
        label = "riskScore",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val accent = level.accent()
    val description = stringResource(
        R.string.score_content_desc,
        score,
        stringResource(level.labelRes()),
    )

    Box(
        modifier = Modifier
            .size(96.dp)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.risk_out_of),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ScamScriptCard(moves: List<ScamMove>) {
    Surface(color = QuadPaperWarm, shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(R.string.script_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = QuadCrimson,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = stringResource(R.string.script_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            moves.forEachIndexed { index, move ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(QuadInk, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = QuadPaper,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = move.title,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "“${move.line}”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalRow(signal: RiskSignal, accent: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = accent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = signal.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = signal.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ActionRow(number: Int, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = action,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SafetyTips() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionTitle(R.string.tips_title)
            TipRow(
                icon = Icons.Filled.Lock,
                titleRes = R.string.tip_1_title,
                bodyRes = R.string.tip_1_body,
            )
            TipRow(
                icon = Icons.Filled.Phone,
                titleRes = R.string.tip_2_title,
                bodyRes = R.string.tip_2_body,
            )
            TipRow(
                icon = Icons.Filled.Warning,
                titleRes = R.string.tip_3_title,
                bodyRes = R.string.tip_3_body,
            )
        }
    }
}

@Composable
private fun TipRow(icon: ImageVector, @StringRes titleRes: Int, @StringRes bodyRes: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionTitle(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
internal fun Footer() {
    Text(
        text = stringResource(R.string.footer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    )
}

private fun RiskLevel.labelRes(): Int = when (this) {
    RiskLevel.HIGH -> R.string.risk_high
    RiskLevel.CAUTION -> R.string.risk_caution
    RiskLevel.SAFE -> R.string.risk_safe
}

@Composable
private fun RiskLevel.accent(): Color = when (this) {
    RiskLevel.HIGH -> MaterialTheme.colorScheme.error
    RiskLevel.CAUTION -> MaterialTheme.colorScheme.secondary
    RiskLevel.SAFE -> MaterialTheme.colorScheme.tertiary
}

/** Builds the short read-aloud script shown and spoken for a result. */
private fun AnalysisResult.spokenText(context: Context): String {
    val levelLabel = context.getString(level.labelRes())
    return buildString {
        append(context.getString(R.string.app_name)).append(". ")
        append(levelLabel).append(". ")
        append(headline).append(". ")
        append(summary).append(' ')
        actions.take(2).forEach { append(it).append(' ') }
    }
}

@Composable
private fun rememberSpeechReader(): SpeechReader {
    val context = LocalContext.current
    val reader = remember(context) { SpeechReader(context) }
    DisposableEffect(reader) {
        onDispose { reader.shutdown() }
    }
    return reader
}

/** Thin TextToSpeech wrapper so the screen stays declarative. */
private class SpeechReader(context: Context) {
    private var engine: TextToSpeech? = null
    private var ready = false

    init {
        engine = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                engine?.language = Locale.US
            }
        }
    }

    fun speak(text: String) {
        if (!ready || text.isBlank()) return
        engine?.stop()
        engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
    }

    private companion object {
        const val UTTERANCE_ID = "quad-shield-result"
    }
}

private val previewResult = AnalysisResult(
    score = 82,
    level = RiskLevel.HIGH,
    headline = "Likely digital-arrest scam",
    summary = "Strong signs of fraud were found. Stop, verify through an official channel, and do not pay or share anything.",
    signals = listOf(
        RiskSignal(
            id = "digital_arrest",
            title = "Digital arrest tactic",
            detail = "The message uses arrest, police, CBI, customs, or legal threats to pressure you.",
            weight = 35,
        ),
        RiskSignal(
            id = "credentials",
            title = "OTP or credential request",
            detail = "Someone is asking you to share an OTP, PIN, CVV, password, or verification code.",
            weight = 30,
        ),
        RiskSignal(
            id = "payment",
            title = "Payment or UPI pressure",
            detail = "The message asks for a payment, transfer, QR scan, or a fee to release something.",
            weight = 22,
        ),
    ),
    actions = listOf(
        "Do not share OTPs, PINs, CVVs, passwords, or verification codes.",
        "Do not transfer money, scan QR codes, or approve collect requests.",
        "Report now: call 1930 or file a complaint at cybercrime.gov.in.",
    ),
)

@Preview(showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
fun AnalyzeScreenPreview() {
    QuadShieldTheme(darkTheme = false) {
        AnalyzeScreen(
            state = AnalyzeUiState(text = Sample.DIGITAL_ARREST.text, result = previewResult),
            aiAvailable = true,
            onTextChange = {},
            onClear = {},
            onAnalyze = {},
            onExplain = {},
            onSample = {},
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 1100,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun AnalyzeScreenDarkPreview() {
    QuadShieldTheme(darkTheme = true) {
        AnalyzeScreen(
            state = AnalyzeUiState(text = Sample.UPI_REFUND.text, result = previewResult),
            aiAvailable = true,
            onTextChange = {},
            onClear = {},
            onAnalyze = {},
            onExplain = {},
            onSample = {},
        )
    }
}

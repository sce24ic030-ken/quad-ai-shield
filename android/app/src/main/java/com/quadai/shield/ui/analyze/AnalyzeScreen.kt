package com.quadai.shield.ui.analyze

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quadai.shield.R
import com.quadai.shield.data.AnalysisResult
import com.quadai.shield.data.AnalysisSource
import com.quadai.shield.data.RiskLevel
import com.quadai.shield.data.RiskSignal
import com.quadai.shield.data.Sample
import com.quadai.shield.ui.theme.QuadShieldTheme

@Composable
fun AnalyzeRoute(viewModel: AnalyzeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AnalyzeScreen(
        state = state,
        aiAvailable = viewModel.aiAvailable,
        onTextChange = viewModel::onTextChange,
        onClear = viewModel::clear,
        onAnalyze = viewModel::analyze,
        onExplain = viewModel::explainWithAi,
        onSample = viewModel::useSample,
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
) {
    val listState = rememberLazyListState()
    val result = state.result

    // Bring the result into view after a check, especially on small phones
    // where the input card fills the first screen.
    LaunchedEffect(result) {
        if (result != null) {
            listState.animateScrollToItem(2)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "header") { Header() }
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
                        aiAvailable = aiAvailable,
                        isExplaining = state.isExplaining,
                        aiFailed = state.aiFailed,
                        onExplain = onExplain,
                    )
                }
            } else {
                item(key = "checks") { WhatWeCheckCard() }
            }
            item(key = "tips") { SafetyTips() }
            item(key = "footer") { Footer() }
        }
    }
}

@Composable
private fun Header() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shield),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(30.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = stringResource(R.string.hero_title),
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

@Composable
private fun InputCard(
    text: String,
    isAnalyzing: Boolean,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    onAnalyze: () -> Unit,
    onSample: (Sample) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                text = stringResource(R.string.samples_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

            Button(
                onClick = onAnalyze,
                enabled = text.isNotBlank() && !isAnalyzing,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag(TestTags.ANALYZE),
                shape = RoundedCornerShape(16.dp),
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
    aiAvailable: Boolean,
    isExplaining: Boolean,
    aiFailed: Boolean,
    onExplain: () -> Unit,
) {
    val accent = result.level.accent()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestTags.RESULT)
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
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
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
private fun Footer() {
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
    RiskLevel.SAFE -> MaterialTheme.colorScheme.primary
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

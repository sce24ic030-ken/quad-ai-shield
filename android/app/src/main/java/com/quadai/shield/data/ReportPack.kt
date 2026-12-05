package com.quadai.shield.data

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Builds a complaint-ready summary that can be pasted into a cybercrime.gov.in
 * report, sent to a bank, or handed to a family member.
 */
fun buildReportPack(
    result: AnalysisResult,
    message: String,
    checkedAt: LocalDateTime = LocalDateTime.now(),
): String {
    val stamp = checkedAt.format(
        DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a", Locale.ENGLISH),
    )
    val risk = when (result.level) {
        RiskLevel.HIGH -> "High risk"
        RiskLevel.CAUTION -> "Suspicious"
        RiskLevel.SAFE -> "No obvious scam signals"
    }
    val flags = result.signals
        .take(6)
        .joinToString(separator = "\n") { "• ${it.title}" }
        .ifBlank { "• No common scam patterns found" }

    return buildString {
        appendLine("Quad AI Shield — scam evidence pack")
        appendLine("Checked: $stamp")
        appendLine("Risk: $risk (${result.score}/100)")
        appendLine("Verdict: ${result.headline}")
        appendLine()
        appendLine("Message:")
        appendLine(message.trim().take(1_500))
        appendLine()
        appendLine("Red flags:")
        appendLine(flags)
        appendLine()
        appendLine("Next step: call 1930 or report at cybercrime.gov.in.")
    }.trim()
}

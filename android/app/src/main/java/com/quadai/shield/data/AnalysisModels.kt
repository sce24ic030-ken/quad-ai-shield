package com.quadai.shield.data

/** How risky the message looks after analysis. */
enum class RiskLevel {
    SAFE,
    CAUTION,
    HIGH,
}

/** Where the result came from. The UI always labels this honestly. */
enum class AnalysisSource {
    ON_DEVICE,
    GEMINI,
}

/**
 * One suspicious pattern found in a message.
 *
 * @param weight how much this signal contributes to the 0-100 risk score.
 */
data class RiskSignal(
    val id: String,
    val title: String,
    val detail: String,
    val weight: Int,
)

/**
 * The complete result shown to the user.
 *
 * Scores are clamped to 0-100 at construction so the UI can render them
 * without defensive checks.
 */
data class AnalysisResult(
    val score: Int,
    val level: RiskLevel,
    val headline: String,
    val summary: String,
    val signals: List<RiskSignal>,
    val actions: List<String>,
    val source: AnalysisSource = AnalysisSource.ON_DEVICE,
) {
    init {
        require(score in 0..100) { "Risk score must be between 0 and 100." }
    }
}

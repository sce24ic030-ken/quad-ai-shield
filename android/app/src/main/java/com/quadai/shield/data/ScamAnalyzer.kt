package com.quadai.shield.data

import java.util.Locale

/**
 * A fast, private, deterministic scam-pattern detector.
 *
 * Everything here runs on the device. It deliberately uses explainable rules
 * instead of a black-box model so a user can see exactly why a message was
 * flagged. Optional Gemini explanations are layered on top by the ViewModel.
 */
class ScamAnalyzer {

    private data class Rule(
        val id: String,
        val title: String,
        val detail: String,
        val weight: Int,
        val pattern: Regex,
    )

    private val rules = listOf(
        Rule(
            id = "digital_arrest",
            title = "Digital arrest tactic",
            detail = "The message uses arrest, police, CBI, customs, or legal threats to pressure you.",
            weight = 35,
            pattern = Regex(
                """(?i)\b(digital arrest|arrest warrant|money laundering|enforcement directorate|cbi|narcotics|narcotics control|customs officer|trai|non-bailable|supreme court|police case|fir)\b""",
            ),
        ),
        Rule(
            id = "payment",
            title = "Payment or UPI pressure",
            detail = "The message asks for a payment, transfer, QR scan, or a fee to release something.",
            weight = 22,
            pattern = Regex(
                """(?i)(\b(?:pay|transfer|send)\s+(?:₹|rs\.?|inr|\d|money|the\s+fee|amount|now)\b|\b(?:scan|share)\s+(?:this\s+|the\s+)?qr(?:\s+code)?\b|\b(?:collect request|money request|approve the request|upi request)\b|\b(?:processing fee|clearance fee|customs duty|security deposit|refund fee|gift card)\b|\b(?:upi|gpay|google pay|phonepe|paytm)\b.{0,30}\b(?:transfer|pay|send|request|collect)\b|\b(?:refund|cashback)\b.{0,30}\b(?:link|claim|fee|details|account|qr)\b)""",
            ),
        ),
        Rule(
            id = "remote_access",
            title = "Remote-access trap",
            detail = "The message asks you to install a remote-access app, share your screen, or open an APK.",
            weight = 30,
            pattern = Regex(
                """(?i)\b(anydesk|teamviewer|quick support|screen share|share your screen|remote access|install (?:this|the) app|download (?:this|the) apk|\.apk)\b""",
            ),
        ),
        Rule(
            id = "urgency",
            title = "Urgency and threats",
            detail = "The message creates urgency or threatens your account, SIM, or service.",
            weight = 15,
            pattern = Regex(
                """(?i)\b(urgent|urgently|immediately|right now|within 24 hours|within 2 hours|last warning|final notice|last chance|account will be blocked|sim will be blocked|service will be disconnected|legal action|case filed|pay now|act now|turant|jaldi)\b""",
            ),
        ),
        Rule(
            id = "lottery",
            title = "Prize or lottery lure",
            detail = "A prize, lottery, or reward is being used to lure you into acting.",
            weight = 20,
            pattern = Regex(
                """(?i)\b(lottery|prize|winner|you have won|jackpot|lucky draw|crore|free gift|claim your|inaam|jeeta)\b""",
            ),
        ),
        Rule(
            id = "job_investment",
            title = "Job or investment lure",
            detail = "A job or investment offer promises easy or guaranteed money.",
            weight = 15,
            pattern = Regex(
                """(?i)\b(work from home|part[- ]time job|earn daily|guaranteed returns|double your money|investment plan|trading group|telegram group|naukri|ghar se kaam)\b""",
            ),
        ),
        Rule(
            id = "impersonation",
            title = "Possible impersonation",
            detail = "A bank, delivery company, government body, or well-known brand is mentioned.",
            weight = 8,
            pattern = Regex(
                """(?i)\b(bank|rbi|sbi|hdfc|icici|axis bank|kotak|paytm|amazon|flipkart|india post|dtdc|bluedart|uidai|aadhaar|pan card|income tax|epfo|electricity board|government)\b""",
            ),
        ),
        Rule(
            id = "link",
            title = "Link in the message",
            detail = "The message contains a link. Verify the domain before tapping it.",
            weight = 10,
            pattern = Regex("""(?i)https?://[^\s]+"""),
        ),
        Rule(
            id = "shortener",
            title = "Hidden link destination",
            detail = "The link uses a shortener, so its real destination is hidden.",
            weight = 20,
            pattern = Regex(
                """(?i)\b(bit\.ly|tinyurl\.com|t\.co|rb\.gy|is\.gd|shorturl\.at|wa\.me|t\.me)\b""",
            ),
        ),
        Rule(
            id = "callback",
            title = "Callback request",
            detail = "The message asks you to call a number. Verify it independently.",
            weight = 8,
            pattern = Regex(
                """(?i)\b(call (?:this|us at|me at|on)|contact (?:us|me) (?:at|on)|call back)\b""",
            ),
        ),
    )

    /**
     * Credential requests need a request verb, not just the word "OTP".
     * A legitimate "Your OTP is 123456. Do not share it." must stay safe.
     */
    private val credentialRequestPatterns = listOf(
        Regex(
            """(?i)(?<!not )(?<!never )(?<!ever )(?<!don't )(?<!do not )(?:share|send|tell|provide|forward|read out|enter|type)\s+(?:me\s+)?(?:the\s+|your\s+|this\s+)?(?:otp|one[- ]time password|verification code|pin|cvv|password)\b""",
        ),
        Regex(
            """(?i)\b(?:otp|one[- ]time password|verification code|pin|cvv|password)\b\s+(?:to|with|at)\s+(?:me|us|this number|this account)\b""",
        ),
        Regex(
            """(?i)\b(?:otp|pin|cvv|password)\b.{0,24}\b(?:batao|bataye|bhejo|share karo|de do)\b""",
        ),
    )

    /** Analyses [raw] and returns an explainable result. Never performs I/O. */
    fun analyze(raw: String): AnalysisResult {
        val text = raw.lowercase(Locale.ROOT).replace(Regex("""\s+"""), " ").trim()
        if (text.isEmpty()) {
            return AnalysisResult(
                score = 0,
                level = RiskLevel.SAFE,
                headline = "Nothing to check yet",
                summary = "Paste a message to check it for common scam patterns.",
                signals = emptyList(),
                actions = emptyList(),
            )
        }

        val signals = buildList {
            rules.forEach { rule ->
                if (rule.pattern.containsMatchIn(text)) {
                    add(RiskSignal(rule.id, rule.title, rule.detail, rule.weight))
                }
            }
            if (credentialRequestPatterns.any { it.containsMatchIn(text) }) {
                add(
                    RiskSignal(
                        id = "credentials",
                        title = "OTP or credential request",
                        detail = "Someone is asking you to share an OTP, PIN, CVV, password, or verification code.",
                        weight = 30,
                    ),
                )
            }
        }
            .distinctBy { it.id }
            .sortedByDescending { it.weight }

        val score = signals.sumOf { it.weight }.coerceIn(0, 100)
        val level = when {
            score >= HIGH_RISK_THRESHOLD -> RiskLevel.HIGH
            score >= CAUTION_THRESHOLD -> RiskLevel.CAUTION
            else -> RiskLevel.SAFE
        }

        return AnalysisResult(
            score = score,
            level = level,
            headline = headlineFor(level, signals),
            summary = summaryFor(level),
            signals = signals,
            actions = actionsFor(level, signals),
        )
    }

    private fun headlineFor(level: RiskLevel, signals: List<RiskSignal>): String {
        if (level == RiskLevel.SAFE) return "No obvious scam signals"
        return when (signals.firstOrNull()?.id) {
            "digital_arrest" -> "Likely digital-arrest scam"
            "credentials" -> "Likely OTP or credential theft"
            "payment" -> "Suspicious payment request"
            "remote_access" -> "Remote-access trap"
            "lottery" -> "Prize or lottery lure"
            "job_investment" -> "Job or investment lure"
            else -> if (level == RiskLevel.HIGH) "High-risk scam indicators" else "This message looks suspicious"
        }
    }

    private fun summaryFor(level: RiskLevel): String = when (level) {
        RiskLevel.HIGH ->
            "Strong signs of fraud were found. Stop, verify through an official channel, and do not pay or share anything."
        RiskLevel.CAUTION ->
            "Some patterns commonly used by scammers were found. Verify the sender independently before you act."
        RiskLevel.SAFE ->
            "No common scam patterns were detected. Unexpected requests can still be fraudulent — verify before you act."
    }

    private fun actionsFor(level: RiskLevel, signals: List<RiskSignal>): List<String> {
        val ids = signals.map { it.id }.toSet()
        return buildList {
            add("Do not share OTPs, PINs, CVVs, passwords, or verification codes.")
            if ("payment" in ids) {
                add("Do not transfer money, scan QR codes, or approve collect requests.")
            }
            if ("link" in ids || "shortener" in ids) {
                add("Do not tap the link. Open the official app or website yourself.")
            }
            if ("remote_access" in ids) {
                add("Do not install remote-access apps or share your screen.")
            }
            if ("digital_arrest" in ids || "impersonation" in ids) {
                add("Hang up and verify using the organisation's official number.")
            }
            when (level) {
                RiskLevel.HIGH -> add("Report now: call 1930 or file a complaint at cybercrime.gov.in.")
                RiskLevel.CAUTION -> add("Verify the sender through an official app or a number you find yourself.")
                RiskLevel.SAFE -> add("If the request is unexpected, verify it through a known channel before acting.")
            }
        }
            .distinct()
            .take(5)
    }

    private companion object {
        const val HIGH_RISK_THRESHOLD = 55
        const val CAUTION_THRESHOLD = 20
    }
}

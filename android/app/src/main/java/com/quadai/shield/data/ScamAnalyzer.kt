package com.quadai.shield.data

import java.util.Locale

/**
 * A fast, private, deterministic scam-pattern detector.
 *
 * Everything here runs on the device. It deliberately uses explainable rules
 * instead of a black-box model so a user can see exactly why a message was
 * flagged. Optional Gemini explanations are layered on top by the ViewModel.
 *
 * The engine is built around the tactics that recur in real Indian SMS and
 * WhatsApp fraud: fake authority, urgency, payment pressure, credential
 * theft, remote access, and links that imitate a trusted brand. Rules are
 * weighted so a single weak phrase does not turn a normal message red, while
 * a genuine combination of tactics reaches HIGH quickly.
 */
class ScamAnalyzer {

    private val linkInspector = LinkInspector()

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
                """(?i)\b(digital arrest|arrest warrant|money laundering|enforcement directorate|cbi|narcotics|narcotics control|customs officer|non-bailable|supreme court|police case|fir|crime branch|cyber cell|giraftar|arrest ho jayega|warrant nikal)\b""",
            ),
        ),
        Rule(
            id = "payment",
            title = "Payment or UPI pressure",
            detail = "The message asks for a payment, transfer, QR scan, gift card, or a fee to release something.",
            weight = 22,
            pattern = Regex(
                """(?i)(\b(?:pay|transfer|send|deposit)\s+(?:₹|rs\.?|inr|\d|money|the\s+fee|amount|now)\b|\b(?:scan|share)\s+(?:this\s+|the\s+)?qr(?:\s+code)?\b|\b(?:collect request|money request|approve the request|upi request|request money)\b|\b(?:processing fee|clearance fee|customs duty|security deposit|refund fee|registration fee|gift card|google play code|voucher code|western union|moneygram)\b|\b(?:upi|gpay|google pay|phonepe|paytm)\b.{0,30}\b(?:transfer|pay|send|request|collect)\b|\b(?:refund|cashback)\b.{0,30}\b(?:link|claim|fee|details|account|qr)\b|\b(?:usdt|bitcoin|crypto)\b.{0,30}\b(?:pay|transfer|send|wallet)\b|\b(?:\d[\d,]*|paisa|paise|rupaye)\b.{0,12}\b(?:bhej\w*|transfer|jama)\b)""",
            ),
        ),
        Rule(
            id = "remote_access",
            title = "Remote-access trap",
            detail = "The message asks you to install a remote-access app, share your screen, or open an APK.",
            weight = 30,
            pattern = Regex(
                """(?i)\b(anydesk|team ?viewer|quick support|rustdesk|ultraviewer|airdroid|screen shar(?:e|ing)|share your screen|mirror your screen|remote access|install (?:this|the) app|download (?:this|the) app|download (?:this|the) apk|\.apk)\b""",
            ),
        ),
        Rule(
            id = "urgency",
            title = "Urgency and threats",
            detail = "The message creates urgency or threatens your account, SIM, or service.",
            weight = 15,
            pattern = Regex(
                """(?i)\b(urgent|urgently|immediately|right now|within 24 hours|within 48 hours|within 2 hours|last warning|final notice|final reminder|last chance|account will be blocked|sim will be blocked|service will be disconnected|legal action|case filed|pay now|act now|today itself|last date|turant|jaldi|aaj hi|abhi|foran)\b""",
            ),
        ),
        Rule(
            id = "lottery",
            title = "Prize or lottery lure",
            detail = "A prize, lottery, or reward is being used to lure you into acting.",
            weight = 20,
            pattern = Regex(
                """(?i)\b(lottery|lucky draw|lucky winner|prize money|you have won|jackpot|free gift|gift voucher|claim your prize|crore|inaam|jeeta)\b""",
            ),
        ),
        Rule(
            id = "job_investment",
            title = "Job or task lure",
            detail = "A job, task, or investment offer promises easy or guaranteed money.",
            weight = 25,
            pattern = Regex(
                """(?i)\b(work from home|part[- ]time job|earn daily|earn ₹?\s?\d[\d,]*\s?(?:daily|per day)|guaranteed returns|double your money|investment plan|trading group|telegram group|naukri|ghar se kaam|daily income|simple tasks?|task[- ]based|like and subscribe|commission per task|join (?:our|the) telegram|join telegram)\b""",
            ),
        ),
        Rule(
            id = "investment",
            title = "Investment or trading lure",
            detail = "The message pushes an investment, trading, crypto, or IPO opportunity with unrealistic returns.",
            weight = 22,
            pattern = Regex(
                """(?i)\b(?:(?:guaranteed|assured|fixed)\s+(?:returns?|profit)|(?:double|triple)\s+your\s+(?:money|investment)|(?:stock|trading|forex|crypto|bitcoin|usdt)\s+(?:tips|group|signals?|investment|platform)|(?:ipo|mutual fund|portfolio)\b.{0,30}\b(?:guaranteed|profit|returns?|invest)|(?:invest|deposit)\s+(?:₹|rs\.?|inr|\d).{0,30}\b(?:profit|return|double))\b""",
            ),
        ),
        Rule(
            id = "kyc_bank",
            title = "KYC or bank-account threat",
            detail = "The message claims your KYC, PAN, card, or account will be blocked unless you act through it.",
            weight = 25,
            pattern = Regex(
                """(?i)\b(?:kyc|e-?kyc)\b.{0,50}\b(?:expired|expiring|suspend(?:ed)?|block(?:ed)?|frozen|update (?:now|immediately|today)|re-?activate|verify)\b|\b(?:account|card)\s+(?:will be\s+|is\s+)?(?:blocked|suspended|frozen)\b.{0,40}\b(?:kyc|pan|aadhaar|update|verify)\b|\b(?:account|khata)\b.{0,20}\b(?:band|block) ho(?: jayega| jayegi| gaya| gayi)?\b""",
            ),
        ),
        Rule(
            id = "courier_parcel",
            title = "Courier or parcel trap",
            detail = "A parcel is said to be held, rejected, or linked to illegal items, with a fee or link to resolve it.",
            weight = 25,
            pattern = Regex(
                """(?i)\b(?:parcel|package|courier|consignment|shipment|delivery)\b.{0,80}\b(?:held|detained|customs|illegal|contraband|rejected|undelivered|delivery failed|address incomplete|clearance|clearance fee|customs duty|redelivery|reschedule)\b|\b(?:customs|delivery)\b.{0,50}\b(?:parcel|package|fee|duty|clearance|failed)\b""",
            ),
        ),
        Rule(
            id = "family_emergency",
            title = "Family-emergency impersonation",
            detail = "Someone claims to be a relative in trouble, often from a new number, and asks for money.",
            weight = 28,
            pattern = Regex(
                """(?i)\b(?:this is|it'?s|i am|i'm)\s+(?:your\s+)?(?:mom|mum|dad|father|mother|son|daughter|brother|sister|uncle|aunty)\b.{0,100}\b(?:new number|accident|hospital|emergency|arrest|need money|transfer|otp|lost my phone|don'?t tell)\b|\b(?:mom|mum|dad|father|mother)\b.{0,50}\b(?:new number|accident|hospital|need money|transfer)\b|\b(?:mummy|papa|bhai|behen|beta|beti)\b.{0,100}\b(?:naya number|accident|hospital|paisa|paise|bhejo|mat batao)\b""",
            ),
        ),
        Rule(
            id = "secrecy",
            title = "Secrecy and stay-on-the-line pressure",
            detail = "You are told to keep the conversation secret, not hang up, or not tell family or bank staff.",
            weight = 26,
            pattern = Regex(
                """(?i)\b(?:do not|don'?t|never)\s+tell\s+(?:anyone|anybody|your family|your bank|the bank|police|others|dad|mom|mum|father|mother|husband|wife)\b|\b(?:stay|remain)\s+on\s+(?:the|this)\s+(?:line|call|video call)\b|\b(?:do not|don'?t)\s+(?:hang up|disconnect|end the call)\b|\bkeep (?:this|it)\s+(?:secret|confidential|between us)\b|\bmat batao\b|\b(?:kisi|papa|mummy|mumma|dad|mom)\s+ko\s+(?:mat|na)\s+batao\b""",
            ),
        ),
        Rule(
            id = "impersonation",
            title = "Possible impersonation",
            detail = "A bank, delivery company, government body, or well-known brand is mentioned.",
            weight = 8,
            pattern = Regex(
                """(?i)\b(bank|rbi|sbi|hdfc|icici|axis bank|kotak|paytm|amazon|flipkart|india post|dtdc|bluedart|uidai|aadhaar|pan card|income tax|epfo|electricity board|government|trai|lic)\b""",
            ),
        ),
        Rule(
            id = "loan_offer",
            title = "Unsolicited loan offer",
            detail = "The message advertises an instant or pre-approved loan with little or no verification.",
            weight = 18,
            pattern = Regex(
                """(?i)\b(?:(?:instant|pre[- ]?approved|guaranteed|easy)\s+loan|loan\s+(?:approved|without documents|without cibil|in 5 minutes)|(?:personal|home|business)\s+loan\b.{0,30}\b(?:approved|offer|apply now)|loan app)\b""",
            ),
        ),
        Rule(
            id = "utility_threat",
            title = "Utility or power disconnection threat",
            detail = "The message claims your electricity or power supply will be cut unless you pay through its link.",
            weight = 24,
            pattern = Regex(
                """(?i)\b(?:electricity|power|bijli)\b.{0,60}\b(?:disconnect(?:ed|ion)?|cut off|will be cut|shut down)\b|\b(?:electricity bill|power bill|bijli bill)\b.{0,40}\b(?:overdue|last date|pay today|avoid disconnection)\b""",
            ),
        ),
        Rule(
            id = "refund_scheme",
            title = "Government refund or scheme lure",
            detail = "A tax refund, subsidy, pension, or scheme payment is used to collect your details.",
            weight = 22,
            pattern = Regex(
                """(?i)\b(?:income tax|tds|gst|pm[- ]?kisan|subsidy|pension|scholarship)\b.{0,50}\b(?:refund|claim|approved|credit|release)\b|\b(?:refund|claim)\b.{0,40}\b(?:link|verify|bank details|account details|otp)\b""",
            ),
        ),
        Rule(
            id = "sim_threat",
            title = "SIM or number disconnection threat",
            detail = "The message says your SIM or mobile number will be deactivated unless you act.",
            weight = 22,
            pattern = Regex(
                """(?i)\b(?:sim|number|mobile connection)\b.{0,40}\b(?:deactivated|disconnected|blocked|suspended)\b|\btrai\b.{0,60}\b(?:disconnect|block|action|notice)\b|\b(?:port|mnp)\s+request\b""",
            ),
        ),
        Rule(
            id = "bank_alert",
            title = "Fake bank-alert follow-up",
            detail = "A transaction or login alert pushes you to call, click, or verify through the sender.",
            weight = 20,
            pattern = Regex(
                """(?i)\b(?:transaction|debit|withdrawal|transfer)\b.{0,50}\b(?:not you|not done by you|unauthori[sz]ed|unknown)\b|\b(?:account|card)\b.{0,40}\b(?:blocked|frozen|suspended)\b.{0,40}\b(?:call|click|verify|update|link)\b|\bunusual (?:login|activity)\b.{0,40}\b(?:verify|secure|click|call)\b""",
            ),
        ),
        Rule(
            id = "blackmail",
            title = "Blackmail or sextortion threat",
            detail = "The message threatens to share private photos or videos unless you pay.",
            weight = 30,
            pattern = Regex(
                """(?i)\b(?:your|this)\s+(?:video|photo|recording|webcam)\b.{0,60}\b(?:share|send|leak|post|friends|family)\b|\b(?:private|intimate|morphed)\s+(?:photos?|videos?|pictures?)\b.{0,60}\b(?:pay|money|share|leak)\b|\bsextortion\b""",
            ),
        ),
        Rule(
            id = "personal_info",
            title = "Sensitive-detail request",
            detail = "The message asks you to share Aadhaar, PAN, card, account, or identity details.",
            weight = 20,
            pattern = Regex(
                """(?i)\b(?:share|send|provide|enter|confirm|tell)\b.{0,24}\b(?:your\s+|the\s+)?(?:aadhaar|aadhar|pan|card number|debit card|credit card|date of birth|dob|account number|ifsc|net ?banking|internet banking|mother'?s maiden name)\b""",
            ),
        ),
        Rule(
            id = "callback",
            title = "Callback request",
            detail = "The message asks you to call a number. Verify it independently.",
            weight = 8,
            pattern = Regex(
                """(?i)\b(call (?:this|us at|me at|on)|contact (?:us|me) (?:at|on)|call back|call on this number|helpline number given below)\b""",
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
        Regex(
            """(?i)(?<!not )(?<!never )(?<!don't )(?<!do not )(?:enter|share|send|provide|confirm|forward|tell|type)\b.{0,40}\b(?:otp|one[- ]time password|verification code|pin|cvv)\b""",
        ),
    )

    /** Analyses [raw] and returns an explainable result. Never performs I/O. */
    fun analyze(raw: String): AnalysisResult {
        val normalized = normalize(raw)
        val text = normalized.lowercase(Locale.ROOT)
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

        val links = linkInspector.inspect(normalized)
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
            if (links.shortenedHosts.isNotEmpty()) {
                add(
                    RiskSignal(
                        id = "shortener",
                        title = "Hidden link destination",
                        detail = "The link uses ${links.shortenedHosts.joinToString(", ")}. A shortener hides the real website until you tap it.",
                        weight = 20,
                    ),
                )
            }
            if (links.suspiciousHosts.isNotEmpty()) {
                add(
                    RiskSignal(
                        id = "suspicious_link",
                        title = "Look-alike or unsafe link",
                        detail = "${links.suspiciousHosts.joinToString(", ")} — " +
                            links.reasons.firstOrNull().orEmpty(),
                        weight = 20,
                    ),
                )
            }
            if (links.hasLinks) {
                add(
                    RiskSignal(
                        id = "link",
                        title = "Link in the message",
                        detail = "The message points to " +
                            links.unknownHosts.take(3).joinToString(", ") +
                            ". Verify the domain before tapping.",
                        weight = 10,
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

    /**
     * Removes zero-width characters and undoes the most common ways scammers
     * disguise links ("hxxp", "[.]", "(dot)") before matching.
     */
    private fun normalize(raw: String): String {
        var value = raw
            .replace("\u200B", "")
            .replace("\u200C", "")
            .replace("\u200D", "")
            .replace("\uFEFF", "")
        value = value.replace(Regex("(?i)hxxps"), "https").replace(Regex("(?i)hxxp"), "http")
        value = value
            .replace("[.]", ".")
            .replace("(.)", ".")
            .replace("[dot]", ".")
            .replace("(dot)", ".")
            .replace(Regex("(?i)\\s+dot\\s+"), ".")
        return value.replace(Regex("\\s+"), " ").trim()
    }

    private fun headlineFor(level: RiskLevel, signals: List<RiskSignal>): String {
        if (level == RiskLevel.SAFE) return "No obvious scam signals"
        return when (signals.firstOrNull()?.id) {
            "digital_arrest" -> "Likely digital-arrest scam"
            "credentials" -> "Likely OTP or credential theft"
            "remote_access" -> "Remote-access trap"
            "blackmail" -> "Blackmail or sextortion threat"
            "payment" -> "Suspicious payment request"
            "lottery" -> "Prize or lottery lure"
            "job_investment", "investment" -> "Job or investment lure"
            "kyc_bank" -> "Likely KYC or bank scam"
            "courier_parcel" -> "Likely courier or parcel scam"
            "family_emergency" -> "Possible family-emergency scam"
            "secrecy" -> "Pressure to keep it secret"
            "utility_threat" -> "Power-disconnection scam"
            "refund_scheme" -> "Fake refund or scheme message"
            "sim_threat" -> "SIM-deactivation scam"
            "bank_alert" -> "Fake bank-alert message"
            "suspicious_link" -> "Dangerous link in this message"
            "shortener" -> "Hidden link destination"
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
            if ("link" in ids || "suspicious_link" in ids || "shortener" in ids) {
                add("Do not tap the link. Open the official app or website yourself.")
            }
            if ("remote_access" in ids) {
                add("Do not install remote-access apps or share your screen.")
            }
            if ("digital_arrest" in ids || "impersonation" in ids || "sim_threat" in ids) {
                add("Hang up and verify using the organisation's official number.")
            }
            if ("kyc_bank" in ids || "bank_alert" in ids) {
                add("Do not use the link. Open your bank's official app to check your account.")
            }
            if ("courier_parcel" in ids) {
                add("Track the parcel only in the official courier app or website.")
            }
            if ("family_emergency" in ids) {
                add("Call your relative on their known number before sending anything.")
            }
            if ("secrecy" in ids) {
                add("Hang up. Real organisations never ask you to keep a call secret.")
            }
            if ("blackmail" in ids) {
                add("Do not pay. Save the evidence and report it at cybercrime.gov.in.")
            }
            if ("job_investment" in ids || "investment" in ids || "loan_offer" in ids) {
                add("Do not pay a fee for a job, loan, or investment. Check the company independently.")
            }
            if ("utility_threat" in ids || "refund_scheme" in ids) {
                add("Open the official utility, tax, or scheme website yourself — never through this link.")
            }
            when (level) {
                RiskLevel.HIGH -> add("Report now: call 1930 or file a complaint at cybercrime.gov.in.")
                RiskLevel.CAUTION -> add("Verify the sender through an official app or a number you find yourself.")
                RiskLevel.SAFE -> add("If the request is unexpected, verify it through a known channel before acting.")
            }
        }
            .distinct()
            .take(7)
    }

    private companion object {
        const val HIGH_RISK_THRESHOLD = 55
        const val CAUTION_THRESHOLD = 20
    }
}

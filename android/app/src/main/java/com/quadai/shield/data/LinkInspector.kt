package com.quadai.shield.data

/**
 * Examines every link in a message without opening it.
 *
 * Scam messages usually have to carry a link somewhere. Instead of treating
 * every URL as equally dangerous, this inspector separates official domains
 * from look-alikes, shorteners, raw IP addresses, and throwaway TLDs. The
 * result is explainable: the UI can name the exact host that worried us.
 */
internal class LinkInspector {

    data class Finding(
        /** Hosts that are not official, or an empty list when every link is known. */
        val unknownHosts: List<String>,
        /** Shortened links hide their destination until tapped. */
        val shortenedHosts: List<String>,
        /** Domain-level red flags that go beyond simply being unknown. */
        val suspiciousHosts: List<String>,
        /** Human-readable reasons, already deduplicated. */
        val reasons: List<String>,
    ) {
        val hasLinks: Boolean get() = unknownHosts.isNotEmpty() || shortenedHosts.isNotEmpty() ||
            suspiciousHosts.isNotEmpty()

        val looksSuspicious: Boolean get() = suspiciousHosts.isNotEmpty()
    }

    fun inspect(message: String): Finding {
        val urls = extractUrls(message)
        if (urls.isEmpty()) {
            return Finding(emptyList(), emptyList(), emptyList(), emptyList())
        }

        val unknown = linkedSetOf<String>()
        val shortened = linkedSetOf<String>()
        val suspicious = linkedSetOf<String>()
        val reasons = linkedSetOf<String>()

        urls.forEach { url ->
            val host = hostOf(url) ?: return@forEach
            if (isOfficial(host)) return@forEach

            unknown += host
            if (isShortener(host)) {
                shortened += host
                reasons += "The link uses a shortener, so its real destination is hidden."
                return@forEach
            }

            val hostFlags = mutableListOf<String>()
            val tld = tldOf(host)
            if (tld in THROWAWAY_TLDS) {
                hostFlags += "The domain ends in .$tld, which is cheap to create and common in phishing."
            }
            if (host.count { it == '-' } >= 2) {
                hostFlags += "The domain stacks extra words and hyphens to look official."
            }
            if (url.startsWith("http://")) {
                hostFlags += "The link is not encrypted with HTTPS."
            }
            if (IPV4.matches(host)) {
                hostFlags += "The link points to a raw IP address instead of a real domain."
            }
            if (host.contains("xn--")) {
                hostFlags += "The domain uses encoded characters that can imitate a familiar name."
            }
            if (url.substringBefore(host).contains("@")) {
                hostFlags += "The link hides its real destination before an @ sign."
            }
            val brand = BRAND_TOKENS.firstOrNull { token ->
                host.replace("-", "").replace(".", "").contains(token)
            }
            if (brand != null && !isOfficial(host)) {
                hostFlags += "The domain borrows the name \"$brand\" but is not its official website."
            }
            if (looksLikePhishingPath(url)) {
                hostFlags += "The link asks you to verify account details on a page that is not the official app."
            }

            if (hostFlags.isNotEmpty()) {
                suspicious += host
                reasons += hostFlags
            } else {
                reasons += "The link is not a recognised official domain. Check the address before you tap."
            }
        }

        return Finding(
            unknownHosts = unknown.toList(),
            shortenedHosts = shortened.toList(),
            suspiciousHosts = suspicious.toList(),
            reasons = reasons.toList(),
        )
    }

    /** Extracts http(s), www, and bare-domain links, trimming punctuation. */
    private fun extractUrls(message: String): List<String> {
        val found = linkedSetOf<String>()
        URL_WITH_SCHEME.findAll(message).forEach { match ->
            found += match.value.trimEnd('.', ',', ';', ')', ']', '}', '!', '?', '\'', '"')
        }
        BARE_DOMAIN.findAll(message).forEach { match ->
            val candidate = match.value.trimEnd('.', ',', ';', ')', ']', '}', '!', '?', '\'', '"')
            // Ignore the domain part of e-mail addresses.
            val at = match.range.first
            if (at > 0 && message[at - 1] == '@') return@forEach
            found += candidate
        }
        return found.toList()
    }

    private fun hostOf(url: String): String? {
        var value = url.trim()
        value = value.substringAfter("://", value)
        value = value.substringBefore('/').substringBefore('?').substringBefore('#')
        value = value.substringAfter('@', value)
        value = value.substringBefore(':')
        value = value.trim().lowercase()
        if (value.isBlank() || '.' !in value) return null
        return value.removePrefix("www.")
    }

    private fun tldOf(host: String): String {
        val parts = host.split('.')
        if (parts.size >= 2 && parts.last().length == 2 && parts[parts.size - 2].length <= 3) {
            // Handle second-level public suffixes used by India (.co.in, .gov.in).
            return parts.takeLast(2).joinToString(".")
        }
        return parts.lastOrNull().orEmpty()
    }

    private fun isOfficial(host: String): Boolean =
        OFFICIAL_HOSTS.any { official -> host == official || host.endsWith(".$official") } ||
            host.endsWith(".gov.in") || host.endsWith(".nic.in") || host == "gov.in" || host == "nic.in"

    private fun isShortener(host: String): Boolean =
        SHORTENERS.any { short -> host == short || host.endsWith(".$short") }

    private fun looksLikePhishingPath(url: String): Boolean {
        val path = url.lowercase()
        val sensitive = listOf("kyc", "otp", "verify", "login", "update", "secure", "account", "refund", "claim")
        return sensitive.any { path.contains(it) }
    }

    private companion object {
        val URL_WITH_SCHEME = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"']+""")
        val BARE_DOMAIN = Regex(
            """(?i)\b(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+(?:com|in|net|org|co|xyz|top|site|online|shop|store|app|info|biz|live|link|club|icu|vip|pro|fun|life|world|today|support|help|service|center|digital|finance|bank|loan|win|bid|trade|click|work|rest|buzz|fit|cam|cfd|tk|ml|ga|cf|gq)\b""",
        )
        val IPV4 = Regex("""^\d{1,3}(?:\.\d{1,3}){3}$""")

        val THROWAWAY_TLDS = setOf(
            "xyz", "top", "tk", "ml", "ga", "cf", "gq", "icu", "click", "work", "rest",
            "buzz", "fit", "cam", "cfd", "loan", "men", "date", "review", "country",
            "stream", "download", "racing", "win", "bid", "trade", "party", "gdn",
            "mom", "lol", "autos", "skin", "beauty", "quest", "sbs", "cyou", "vip",
        )

        val SHORTENERS = setOf(
            "bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "shorturl.at",
            "cutt.ly", "rebrand.ly", "ow.ly", "buff.ly", "s.id", "tiny.cc",
            "bit.do", "soo.gd", "shorte.st", "adf.ly", "goo.gl",
        )

        val BRAND_TOKENS = listOf(
            "sbi", "hdfc", "icici", "axis", "kotak", "paytm", "phonepe", "googlepay",
            "amazon", "flipkart", "indiapost", "uidai", "aadhaar", "irctc", "epfo",
            "incometax", "rbi", "npci", "netflix", "microsoft", "apple", "whatsapp",
            "facebook", "instagram", "dmart", "myntra", "swiggy", "zomato",
        )

        /**
         * Only domains an Indian user can independently verify. Keeping this
         * list tight is safer than guessing: everything else gets a warning.
         */
        val OFFICIAL_HOSTS = setOf(
            "sbi.co.in", "onlinesbi.sbi", "hdfcbank.com", "icicibank.com",
            "axisbank.com", "kotak.com", "yesbank.in", "indusind.com",
            "bankofbaroda.in", "pnb.co.in", "canarabank.com", "unionbankofindia.co.in",
            "idfcfirstbank.com", "federalbank.co.in", "rblbank.com", "aubank.in",
            "paytm.com", "phonepe.com", "googlepay.com", "npci.org.in", "bhimupi.org.in",
            "amazon.in", "amazon.com", "flipkart.com", "myntra.com", "swiggy.in",
            "zomato.com", "dmart.in", "jiomart.com", "indiapost.gov.in",
            "bluedart.com", "dtdc.in", "delhivery.com", "ekartlogistics.com",
            "uidai.gov.in", "incometax.gov.in", "epfindia.gov.in", "rbi.org.in",
            "cybercrime.gov.in", "irctc.co.in", "indianrail.gov.in",
            "google.com", "accounts.google.com", "microsoft.com", "apple.com",
            "whatsapp.com", "facebook.com", "instagram.com", "netflix.com",
            "bescom.co.in", "tnebnet.org", "mahadiscom.in", "torrentpower.com",
            "adanielectricity.com", "tatapower.com", "licindia.in",
        )
    }
}

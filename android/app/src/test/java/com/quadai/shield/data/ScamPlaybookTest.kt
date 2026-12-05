package com.quadai.shield.data

import java.time.LocalDateTime
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamPlaybookTest {

    private val analyzer = ScamAnalyzer()

    @Test
    fun `digital arrest script warns about the call then the money`() {
        val result = analyzer.analyze(
            "This is Inspector Sharma from the CBI. A money-laundering case has been filed. " +
                "Stay on this video call and transfer ₹1,50,000 now. Do not tell anyone.",
        )
        val script = scamScript(result)

        assertTrue(script.size >= 3)
        assertTrue(script.first().title.contains("line", ignoreCase = true))
        assertTrue(script.any { it.line.contains("transfer", ignoreCase = true) })
    }

    @Test
    fun `kyc script names the OTP step`() {
        val result = analyzer.analyze(
            "Your SBI account will be blocked today. Update KYC at " +
                "http://sbi-kyc-verify.xyz and enter your card number and OTP.",
        )
        val script = scamScript(result)

        assertTrue(script.any { it.line.contains("OTP", ignoreCase = true) })
    }

    @Test
    fun `safe message has no script`() {
        val result = analyzer.analyze("Hi, are we still meeting at 5 pm?")

        assertTrue(scamScript(result).isEmpty())
    }

    @Test
    fun `report pack contains the message, risk, and helpline`() {
        val message = "Your SBI account will be blocked today. Update KYC at " +
            "http://sbi-kyc-verify.xyz and share the OTP now."
        val result = analyzer.analyze(message)
        val pack = buildReportPack(
            result = result,
            message = message,
            checkedAt = LocalDateTime.of(2026, 12, 5, 13, 30),
        )

        assertTrue(pack.contains("05 Dec 2026"))
        assertTrue(pack.contains("High risk"))
        assertTrue(pack.contains("share the OTP"))
        assertTrue(pack.contains("1930"))
        assertFalse(pack.isBlank())
    }
}

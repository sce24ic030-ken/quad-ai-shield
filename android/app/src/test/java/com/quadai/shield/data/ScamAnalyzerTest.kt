package com.quadai.shield.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamAnalyzerTest {

    private val analyzer = ScamAnalyzer()

    @Test
    fun `digital arrest message is high risk`() {
        val result = analyzer.analyze(
            "This is CBI. A digital arrest warrant has been issued against your Aadhaar. " +
                "Transfer Rs 1,50,000 to the government account immediately or face legal action.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.score >= 55)
        assertTrue(result.signals.any { it.id == "digital_arrest" })
        assertTrue(result.actions.any { it.contains("1930") })
    }

    @Test
    fun `explicit otp request is flagged`() {
        val result = analyzer.analyze(
            "Please share the OTP you received to verify your account.",
        )

        assertEquals(RiskLevel.CAUTION, result.level)
        assertTrue(result.signals.any { it.id == "credentials" })
    }

    @Test
    fun `legitimate otp alert stays safe`() {
        val result = analyzer.analyze(
            "Your OTP is 482913 for a transaction of Rs 500. Do not share it with anyone.",
        )

        assertEquals(RiskLevel.SAFE, result.level)
        assertEquals(0, result.score)
        assertTrue(result.signals.isEmpty())
    }

    @Test
    fun `legitimate bank otp alert stays below caution`() {
        val result = analyzer.analyze(
            "HDFC Bank: OTP 482913 for your transaction. Do not share it with anyone.",
        )

        assertEquals(RiskLevel.SAFE, result.level)
    }

    @Test
    fun `shortened link alone is suspicious`() {
        val result = analyzer.analyze("Track your parcel here: http://bit.ly/parcel")

        assertEquals(RiskLevel.CAUTION, result.level)
        assertTrue(result.signals.any { it.id == "shortener" })
    }

    @Test
    fun `courier scam is high risk`() {
        val result = analyzer.analyze(
            "India Post: Your parcel is held at customs. Pay Rs 25 clearance fee at " +
                "http://bit.ly/parcel-clear or a case will be filed.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "courier_parcel" })
        assertTrue(result.signals.any { it.id == "payment" })
        assertTrue(result.signals.any { it.id == "shortener" })
    }

    @Test
    fun `kyc scam is flagged`() {
        val result = analyzer.analyze(
            "Dear SBI customer, your KYC has expired and your account will be blocked today. " +
                "Update immediately at http://sbi-kyc-verify.xyz and enter your debit card number, CVV and OTP.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "kyc_bank" })
        assertTrue(result.signals.any { it.id == "link" })
    }

    @Test
    fun `family emergency scam is high risk`() {
        val result = analyzer.analyze(
            "Mom, this is my new number. I had an accident and I'm in hospital. " +
                "Please transfer Rs 18,000 to this account and don't tell Dad.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "family_emergency" })
        assertTrue(result.signals.any { it.id == "secrecy" })
    }

    @Test
    fun `secrecy pressure alone is suspicious`() {
        val result = analyzer.analyze("Keep this call secret and stay on the line.")

        assertEquals(RiskLevel.CAUTION, result.level)
        assertTrue(result.signals.any { it.id == "secrecy" })
    }

    @Test
    fun `legitimate delivery update stays safe`() {
        val result = analyzer.analyze("Your Amazon order is out for delivery today.")

        assertEquals(RiskLevel.SAFE, result.level)
    }

    @Test
    fun `hinglish otp request is flagged`() {
        val result = analyzer.analyze("Aapka account band ho jayega. OTP batao turant.")

        assertEquals(RiskLevel.CAUTION, result.level)
        assertTrue(result.signals.any { it.id == "credentials" })
    }

    @Test
    fun `blank input returns a safe empty result`() {
        val result = analyzer.analyze("   ")

        assertEquals(0, result.score)
        assertEquals(RiskLevel.SAFE, result.level)
        assertTrue(result.signals.isEmpty())
        assertTrue(result.actions.isEmpty())
    }

    @Test
    fun `score is capped at one hundred`() {
        val result = analyzer.analyze(
            "URGENT digital arrest by CBI. Share the OTP and PIN. Transfer Rs 50,000 now. " +
                "Scan this QR code. Download this APK. You have won a lottery. " +
                "http://bit.ly/x http://tinyurl.com/y",
        )

        assertTrue(result.score <= 100)
        assertEquals(RiskLevel.HIGH, result.level)
    }

    @Test
    fun `safe message still gives verification advice`() {
        val result = analyzer.analyze("Hi, are we still meeting at 5 pm?")

        assertEquals(RiskLevel.SAFE, result.level)
        assertTrue(result.actions.isNotEmpty())
        assertTrue(result.actions.any { it.contains("verify", ignoreCase = true) })
    }
}

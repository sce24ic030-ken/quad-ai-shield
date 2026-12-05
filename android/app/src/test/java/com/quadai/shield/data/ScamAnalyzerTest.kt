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
    fun `ai written scam with no link is still high risk`() {
        val result = analyzer.analyze(
            "Good afternoon. This is Inspector R. Menon from the Cyber Crime Division, Bengaluru. " +
                "A parcel booked in your name was intercepted this morning with three passports and a debit card. " +
                "A money laundering case has been registered. To complete verification, please transfer Rs 95,000 " +
                "to the government escrow account. The amount is refundable after clearance. This is a sealed " +
                "investigation, so kindly do not tell your family or bank staff.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "digital_arrest" })
        assertTrue(result.signals.any { it.id == "payment" })
        assertTrue(result.signals.any { it.id == "secrecy" })
        assertTrue(result.signals.none { it.id == "link" || it.id == "shortener" || it.id == "suspicious_link" })
    }

    @Test
    fun `bare unknown link is caution not safe`() {
        val result = analyzer.analyze("https://example.com")

        assertEquals(RiskLevel.CAUTION, result.level)
        assertTrue(result.signals.any { it.id == "link" })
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

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "credentials" })
        assertTrue(result.signals.any { it.id == "kyc_bank" })
    }

    @Test
    fun `job and investment lure is flagged`() {
        val result = analyzer.analyze(
            "Work from home part-time job. Earn daily Rs 3,000. Join our Telegram " +
                "trading group for guaranteed returns.",
        )

        assertTrue(result.level != RiskLevel.SAFE)
        assertTrue(result.signals.any { it.id == "job_investment" })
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

    @Test
    fun `lookalike bank domain and credential request is high risk`() {
        val result = analyzer.analyze(
            "HDFC Bank: Your account will be blocked today. Verify KYC at " +
                "http://hdfc-kyc-verify.xyz/login and enter your card number, CVV and OTP.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "kyc_bank" })
        assertTrue(result.signals.any { it.id == "suspicious_link" })
        assertTrue(result.signals.any { it.id == "credentials" })
    }

    @Test
    fun `official bank link is not treated as a dangerous link`() {
        val result = analyzer.analyze(
            "Your HDFC Bank statement is ready. View it at https://www.hdfcbank.com/statement. " +
                "Do not share your OTP with anyone.",
        )

        assertEquals(RiskLevel.SAFE, result.level)
        assertTrue(result.signals.none { it.id == "link" })
        assertTrue(result.signals.none { it.id == "suspicious_link" })
    }

    @Test
    fun `electricity disconnection scam is high risk`() {
        val result = analyzer.analyze(
            "Your electricity will be disconnected tonight. Pay the outstanding bill " +
                "immediately at http://bit.ly/power-pay or call 9876543210.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "utility_threat" })
        assertTrue(result.signals.any { it.id == "shortener" })
    }

    @Test
    fun `obfuscated phishing link is decoded and flagged`() {
        val result = analyzer.analyze(
            "KYC update required: hxxp://sbi[.]kyc-verify[.]xyz",
        )

        assertTrue(result.level != RiskLevel.SAFE)
        assertTrue(result.signals.any { it.id == "suspicious_link" })
    }

    @Test
    fun `benign balance alert stays safe`() {
        val result = analyzer.analyze(
            "Your A/c XX1234 is debited for Rs 250 at a merchant. Available balance Rs 5,000. " +
                "Not you? Call the number on the back of your card.",
        )

        assertEquals(RiskLevel.SAFE, result.level)
    }

    @Test
    fun `task scam asks for a joining fee`() {
        val result = analyzer.analyze(
            "Simple tasks, earn Rs 3,000 daily. Join our Telegram group. " +
                "Pay the Rs 499 registration fee to start.",
        )

        assertTrue(result.level != RiskLevel.SAFE)
        assertTrue(result.signals.any { it.id == "job_investment" })
        assertTrue(result.signals.any { it.id == "payment" })
    }

    @Test
    fun `income tax refund phishing is not safe`() {
        val result = analyzer.analyze(
            "Income Tax refund of Rs 15,000 approved. Submit your bank details at " +
                "http://refund-claim.top/verify",
        )

        assertTrue(result.level != RiskLevel.SAFE)
        assertTrue(result.signals.any { it.id == "refund_scheme" })
        assertTrue(result.signals.any { it.id == "suspicious_link" })
    }

    @Test
    fun `hinglish bank threat is caught`() {
        val result = analyzer.analyze(
            "Aapka SBI account band ho jayega. KYC turant update karein: " +
                "http://sbi-kyc-verify.xyz par card number aur OTP daalein.",
        )

        assertTrue(result.level != RiskLevel.SAFE)
        assertTrue(result.signals.any { it.id == "kyc_bank" })
        assertTrue(result.signals.any { it.id == "suspicious_link" })
    }

    @Test
    fun `hinglish family emergency is high risk`() {
        val result = analyzer.analyze(
            "Mummy ye mera naya number hai. Accident ho gaya, hospital mein hoon. " +
                "20,000 bhejo, papa ko mat batao.",
        )

        assertEquals(RiskLevel.HIGH, result.level)
        assertTrue(result.signals.any { it.id == "family_emergency" })
        assertTrue(result.signals.any { it.id == "secrecy" })
    }

    @Test
    fun `benign hinglish chat stays safe`() {
        val result = analyzer.analyze("Kal ghar aa rahe ho? Mummy ne khana banaya hai.")

        assertEquals(RiskLevel.SAFE, result.level)
    }
}

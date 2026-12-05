package com.quadai.shield.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkInspectorTest {

    private val inspector = LinkInspector()

    @Test
    fun `official bank host is trusted`() {
        val finding = inspector.inspect("Open https://www.hdfcbank.com/statement to view it.")

        assertFalse(finding.hasLinks)
        assertFalse(finding.looksSuspicious)
    }

    @Test
    fun `government host is trusted`() {
        val finding = inspector.inspect("Report at https://cybercrime.gov.in or https://uidai.gov.in.")

        assertFalse(finding.hasLinks)
    }

    @Test
    fun `shortener is reported even without a brand name`() {
        val finding = inspector.inspect("Track it at http://bit.ly/parcel")

        assertTrue(finding.hasLinks)
        assertTrue(finding.shortenedHosts.contains("bit.ly"))
    }

    @Test
    fun `brand lookalike with a throwaway tld is suspicious`() {
        val finding = inspector.inspect("Update at http://sbi-kyc-verify.xyz/login")

        assertTrue(finding.looksSuspicious)
        assertTrue(finding.suspiciousHosts.contains("sbi-kyc-verify.xyz"))
        assertTrue(finding.reasons.any { it.contains("not its official website") })
    }

    @Test
    fun `raw ip address is suspicious`() {
        val finding = inspector.inspect("Pay here: http://192.168.10.4/pay")

        assertTrue(finding.looksSuspicious)
        assertTrue(finding.reasons.any { it.contains("IP address") })
    }

    @Test
    fun `an email address is not mistaken for a link`() {
        val finding = inspector.inspect("Write to help@random-shop.xyz for support.")

        assertFalse(finding.hasLinks)
    }
}

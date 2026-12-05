package com.quadai.shield.data

/**
 * One line in the script a scammer is likely to run after the message that was
 * checked. The point is not to predict the future perfectly; it is to show the
 * victim the next move before it happens, so they can step out of the script.
 */
data class ScamMove(
    val title: String,
    val line: String,
)

/**
 * Maps detected signals to the three moves this scam family usually makes next.
 *
 * This is the product's differentiator: most checkers stop at "suspicious".
 * Quad AI Shield shows the manipulation script and where it is heading.
 */
fun scamScript(result: AnalysisResult): List<ScamMove> {
    if (result.level == RiskLevel.SAFE) return emptyList()

    val ids = result.signals.mapTo(mutableSetOf()) { it.id }
    return when {
        "digital_arrest" in ids -> listOf(
            ScamMove(
                title = "Keep you on the line",
                line = "Do not disconnect. This is a confidential CBI investigation — tell no one.",
            ),
            ScamMove(
                title = "Move your money",
                line = "Transfer the funds to this RBI verification account. It will be returned after the audit.",
            ),
            ScamMove(
                title = "Demand a second payment",
                line = "The audit found more violations. Pay the penalty now or a warrant will be issued.",
            ),
        )

        "family_emergency" in ids -> listOf(
            ScamMove(
                title = "Raise the stakes",
                line = "I am in hospital. Please send more — I will explain everything later.",
            ),
            ScamMove(
                title = "Block verification",
                line = "Do not call my old number, it is switched off. And do not tell Dad.",
            ),
            ScamMove(
                title = "Keep asking",
                line = "Every time you pay, a new emergency appears.",
            ),
        )

        "kyc_bank" in ids || "bank_alert" in ids -> listOf(
            ScamMove(
                title = "Send a look-alike link",
                line = "Update your KYC here before your account is blocked today.",
            ),
            ScamMove(
                title = "Ask for the card and OTP",
                line = "Enter your card number, CVV, and the OTP you just received.",
            ),
            ScamMove(
                title = "Empty the account",
                line = "The verification is really a payment. The OTP authorises it and the money leaves.",
            ),
        )

        "courier_parcel" in ids -> listOf(
            ScamMove(
                title = "Invent a seizure",
                line = "Your parcel contains illegal items. A case has been filed against you.",
            ),
            ScamMove(
                title = "Charge a small fee",
                line = "Pay just ₹25 for clearance and the parcel will be released.",
            ),
            ScamMove(
                title = "Escalate the demand",
                line = "The customs officer now wants your ID, bank details, and a bigger deposit.",
            ),
        )

        "utility_threat" in ids -> listOf(
            ScamMove(
                title = "Threaten disconnection",
                line = "Your power will be cut tonight unless the bill is paid now.",
            ),
            ScamMove(
                title = "Send a payment link",
                line = "Pay through this link and send me the screenshot.",
            ),
            ScamMove(
                title = "Take the card details",
                line = "The bill-payment page asks for your card number and OTP.",
            ),
        )

        "refund_scheme" in ids -> listOf(
            ScamMove(
                title = "Announce a refund",
                line = "Your tax refund of ₹15,000 is approved. Claim it today.",
            ),
            ScamMove(
                title = "Send a fake form",
                line = "Enter your bank account, IFSC, and card details to receive the refund.",
            ),
            ScamMove(
                title = "Take the OTP",
                line = "The refund is a collect request. The OTP approves a debit, not a credit.",
            ),
        )

        "job_investment" in ids || "investment" in ids || "loan_offer" in ids -> listOf(
            ScamMove(
                title = "Pay a small commission",
                line = "Complete these tasks and we will credit ₹3,000 today.",
            ),
            ScamMove(
                title = "Ask for a deposit",
                line = "Invest ₹5,000 to unlock a bigger task and guaranteed returns.",
            ),
            ScamMove(
                title = "Close the group",
                line = "The Telegram group disappears once the deposits stop.",
            ),
        )

        "blackmail" in ids -> listOf(
            ScamMove(
                title = "Demand payment",
                line = "Pay ₹20,000 or your private video goes to your contacts.",
            ),
            ScamMove(
                title = "Escalate the threat",
                line = "The amount doubles. They send a screenshot as proof.",
            ),
            ScamMove(
                title = "Keep the cycle going",
                line = "Paying proves you will pay. They come back for more.",
            ),
        )

        "payment" in ids -> listOf(
            ScamMove(
                title = "Send a collect request",
                line = "Approve this request to receive your refund.",
            ),
            ScamMove(
                title = "Turn the refund into a debit",
                line = "The request you approve takes money out, not in.",
            ),
            ScamMove(
                title = "Disappear with the transfer",
                line = "The account is a mule. The money is gone in seconds.",
            ),
        )

        "credentials" in ids || "personal_info" in ids -> listOf(
            ScamMove(
                title = "Create urgency",
                line = "Act now or your account will be blocked.",
            ),
            ScamMove(
                title = "Ask for the code",
                line = "Read out the OTP you just received — it is only for verification.",
            ),
            ScamMove(
                title = "Use it against you",
                line = "The code authorises a transfer or login. It is never a refund.",
            ),
        )

        else -> listOf(
            ScamMove(
                title = "Create urgency",
                line = "You must act now or lose access, money, or the offer.",
            ),
            ScamMove(
                title = "Move you to a private channel",
                line = "Continue on WhatsApp or Telegram, not through the official app.",
            ),
            ScamMove(
                title = "Ask for money or a code",
                line = "Pay a fee or share the OTP. Both are the trap.",
            ),
        )
    }
}

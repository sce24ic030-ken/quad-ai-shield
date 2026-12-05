package com.quadai.shield.data

import androidx.annotation.StringRes
import com.quadai.shield.R

/** Demo messages shown as chips so a judge can test the app in one tap. */
enum class Sample(
    @param:StringRes val labelRes: Int,
    @param:StringRes val chipLabelRes: Int,
    val text: String,
) {
    DIGITAL_ARREST(
        labelRes = R.string.sample_digital_arrest,
        chipLabelRes = R.string.chip_digital_arrest,
        text = "This is Inspector Sharma from the CBI digital arrest unit. A money-laundering case has been filed against your Aadhaar. Stay on this video call and transfer ₹1,50,000 to the government verification account immediately, or a warrant will be issued. Do not tell anyone.",
    ),
    UPI_REFUND(
        labelRes = R.string.sample_upi_refund,
        chipLabelRes = R.string.chip_upi_refund,
        text = "Dear customer, your ₹2,499 UPI payment failed. To get a refund, approve the collect request from 98765 43210 or scan this QR code within 10 minutes. — Paytm Support",
    ),
    COURIER(
        labelRes = R.string.sample_courier,
        chipLabelRes = R.string.chip_courier,
        text = "India Post: Your parcel is held at customs because it contains illegal items. Pay ₹25 clearance fee at http://bit.ly/parcel-clear or your parcel will be destroyed and a case filed.",
    ),
    KYC(
        labelRes = R.string.sample_kyc,
        chipLabelRes = R.string.chip_kyc,
        text = "Dear SBI customer, your KYC has expired and your account will be blocked today. Update immediately at http://sbi-kyc-verify.xyz and enter your debit card number, CVV and OTP to reactivate. — SBI KYC Team",
    ),
    FAMILY(
        labelRes = R.string.sample_family,
        chipLabelRes = R.string.chip_family,
        text = "Mom, this is my new number. I had an accident and I'm in hospital. Please transfer ₹18,000 to this account and don't tell Dad, I'll explain later.",
    ),
    JOB(
        labelRes = R.string.sample_job,
        chipLabelRes = R.string.chip_job,
        text = "Congratulations! You are selected for a work-from-home data entry job. Earn ₹3,000 daily. Pay the ₹499 registration fee at http://bit.ly/job-fee and join our Telegram group for guaranteed returns. Limited slots today!",
    ),
}

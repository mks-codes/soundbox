package com.example.data.model

data class PaymentAppConfig(
    val id: String,
    val appName: String,
    val packageName: String,
    val isEnabled: Boolean = true,
    val category: String = "UPI / Wallet"
) {
    companion object {
        val DEFAULT_APPS = listOf(
            PaymentAppConfig("phonepe", "PhonePe", "com.phonepe.app", true, "UPI"),
            PaymentAppConfig("phonepe_biz", "PhonePe Business", "com.phonepe.merchant", true, "Merchant"),
            PaymentAppConfig("gpay", "Google Pay", "com.google.android.apps.nbu.paisa.user", true, "UPI"),
            PaymentAppConfig("gpay_biz", "Google Pay Business", "com.google.android.apps.nbu.paisa.merchant", true, "Merchant"),
            PaymentAppConfig("paytm", "Paytm", "net.one97.paytm", true, "UPI / Wallet"),
            PaymentAppConfig("paytm_biz", "Paytm Business", "com.paytm.business", true, "Merchant"),
            PaymentAppConfig("bhim", "BHIM UPI", "in.org.npci.upiapp", true, "UPI"),
            PaymentAppConfig("amazonpay", "Amazon Pay", "com.amazon.mShop.android.shopping", true, "UPI / Shopping"),
            PaymentAppConfig("cred", "CRED Pay", "com.dreamplug.credpay", true, "UPI / Credit"),
            PaymentAppConfig("whatsapp", "WhatsApp Pay", "com.whatsapp", true, "UPI Chat"),
            PaymentAppConfig("whatsapp_biz", "WhatsApp Business", "com.whatsapp.w4b", true, "UPI Chat"),
            PaymentAppConfig("mobikwik", "MobiKwik", "com.mobikwik_new", true, "Wallet / UPI"),
            PaymentAppConfig("airtel", "Airtel Thanks / Payments", "com.myairtelapp", true, "Bank / Wallet"),
            PaymentAppConfig("freecharge", "Freecharge", "com.freecharge.android", true, "UPI / Wallet"),
            PaymentAppConfig("google_messages", "Google Messages (Bank SMS)", "com.google.android.apps.messaging", true, "Bank SMS"),
            PaymentAppConfig("samsung_messages", "Samsung Messages (Bank SMS)", "com.samsung.android.messaging", true, "Bank SMS"),
            PaymentAppConfig("android_sms", "Android SMS", "com.android.mms", true, "Bank SMS"),
            PaymentAppConfig("hdfc_bank", "HDFC Bank", "com.snapwork.hdfc", true, "Bank"),
            PaymentAppConfig("icici_bank", "ICICI iMobile", "com.csam.icici.bank.imobile", true, "Bank"),
            PaymentAppConfig("sbi_bank", "SBI YONO / Bank", "com.sbi.lotusintouch", true, "Bank"),
            PaymentAppConfig("axis_bank", "Axis Mobile", "com.axis.mobile", true, "Bank"),
            PaymentAppConfig("kotak_bank", "Kotak Bank", "com.kotak.mobile.banking", true, "Bank")
        )
    }
}


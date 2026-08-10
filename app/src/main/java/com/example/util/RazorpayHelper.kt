package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.razorpay.Checkout
import org.json.JSONObject
import java.util.Locale

object RazorpayHelper {

    fun openPaymentLink(context: Context, linkUrl: String, amountInRupees: Double = 69.00) {
        val cleanUrl = linkUrl.trim()
        
        // Prevent opening non-existent placeholder URLs that result in 404 error
        if (cleanUrl.isBlank() || cleanUrl.contains("@soundbox") || cleanUrl.contains("@shaikh8963") || cleanUrl.contains("@voicepay")) {
            Toast.makeText(
                context,
                "Launching UPI Payment for ₹${amountInRupees.toInt()}...",
                Toast.LENGTH_SHORT
            ).show()
            launchUpiPayment(context, amountInRupees = amountInRupees)
            return
        }

        val formattedUrl = if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            "https://$cleanUrl"
        } else {
            cleanUrl
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Opening UPI Payment...",
                Toast.LENGTH_SHORT
            ).show()
            launchUpiPayment(context, amountInRupees = amountInRupees)
        }
    }

    fun launchUpiPayment(
        context: Context,
        upiId: String = "soundbox@paytm",
        amountInRupees: Double = 69.00,
        merchantName: String = "VoicePay Soundbox",
        appPackage: String? = null
    ) {
        val amountFormatted = String.format(Locale.US, "%.2f", amountInRupees) // "69.00"
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", merchantName)
            .appendQueryParameter("mc", "")
            .appendQueryParameter("tr", "SBX" + System.currentTimeMillis())
            .appendQueryParameter("tn", "Monthly Soundbox Subscription")
            .appendQueryParameter("am", amountFormatted)
            .appendQueryParameter("cu", "INR")
            .build()

        if (!appPackage.isNullOrBlank()) {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(appPackage)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
                return
            } catch (e: Exception) {
                // If specific app not installed, fall through to general chooser or SDK checkout
            }
        }

        val genericIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            val chooserIntent = Intent.createChooser(genericIntent, "Pay ₹${amountInRupees.toInt()} via UPI").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No UPI App found. Please use Razorpay Gateway.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun startSubscriptionPayment(
        activity: Activity,
        keyId: String = "rzp_test_SoundboxSub69",
        amountInRupees: Double = 69.00,
        merchantName: String = "VoicePay Soundbox",
        description: String = "Monthly Soundbox Subscription",
        customerEmail: String = "subscriber@voicepay.com",
        customerContact: String = "9876543210",
        paymentLinkFallback: String = ""
    ) {
        val activeKey = keyId.trim().ifBlank { "rzp_test_SoundboxSub69" }

        try {
            // Launch Razorpay native Checkout SDK directly
            val checkout = Checkout()
            checkout.setKeyID(activeKey)

            val options = JSONObject().apply {
                put("name", merchantName)
                put("description", description)
                put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.jpg")
                put("theme.color", "#1E88E5")
                put("currency", "INR")
                put("amount", (amountInRupees * 100).toLong()) // 6900 = ₹69.00

                val prefill = JSONObject().apply {
                    put("email", customerEmail)
                    put("contact", customerContact)
                }
                put("prefill", prefill)

                val retryObj = JSONObject().apply {
                    put("enabled", true)
                    put("max_count", 2)
                }
                put("retry", retryObj)
            }

            checkout.open(activity, options)
        } catch (t: Throwable) {
            val cleanLink = paymentLinkFallback.trim()
            if (cleanLink.isNotBlank() && !cleanLink.contains("@soundbox") && !cleanLink.contains("@shaikh8963")) {
                openPaymentLink(activity, cleanLink, amountInRupees)
            } else {
                Toast.makeText(
                    activity,
                    "Opening Instant UPI Payment...",
                    Toast.LENGTH_SHORT
                ).show()
                launchUpiPayment(activity, amountInRupees = amountInRupees)
            }
        }
    }
}



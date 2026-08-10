package com.example.parser

import com.example.data.model.PaymentAppConfig
import java.util.Locale
import java.util.regex.Pattern

data class NotificationPayload(
    val packageName: String,
    val title: String?,
    val text: String?,
    val bigText: String? = null,
    val subText: String? = null,
    val postTime: Long = System.currentTimeMillis()
)

enum class DetectionStatus {
    NOT_PAYMENT_APP,
    NOT_INCOMING_PAYMENT,
    AMBIGUOUS,
    INCOMING_PAYMENT
}

data class PaymentDetectionResult(
    val status: DetectionStatus,
    val isPaymentApp: Boolean,
    val isIncomingPayment: Boolean,
    val amount: Double?,
    val currency: String = "INR",
    val senderName: String? = null,
    val rawText: String,
    val confidence: Double,
    val appName: String,
    val reason: String
)

object PaymentNotificationAnalyzer {

    private val INCOMING_KEYWORDS = listOf(
        "received", "credited", "credited with", "credited by", "credited to", "credited in",
        "credit received", "received payment", "payment received", "money received",
        "amount credited", "added to your account", "added to account", "received from",
        "has credited", "was credited", "is credited", "sent you", "sent to you", "deposit",
        "deposited", "gpay received", "phonepe received", "received rs", "received inr",
        "received ₹", "credited thru upi", "credited via upi", "credited for", "cash credited",
        "successful payment received", "payment of"
    )

    private val OUTGOING_KEYWORDS = listOf(
        "paid to", "sent to ", "you sent", "debit card", "debited from", "debited for",
        "transferred to ", "withdrawn", "payment made to", "you paid", "paying to",
        "transfer to", "spent", "debit of"
    )

    private val REJECTION_KEYWORDS = listOf(
        "failed", "unsuccessful", "declined", "cancelled", "canceled",
        "request", "requested", "pay now", "send ₹", "send rs", "send money",
        "reminder", "due date", "bill generated", "autopay scheduled",
        "will be debited", "payment link", "expire"
    )

    private val BALANCE_CONTEXT_KEYWORDS = listOf(
        "balance", "available balance", "avail bal", "a/c bal", "curr bal",
        "account balance", "wallet balance", "updated balance", "total balance",
        "bal", "utr", "txn", "txn id", "ref", "reference", "order id", "cashback"
    )

    // Regexes for Indian amount patterns (e.g., ₹500, Rs. 500, 500.00 INR, Rs 1,000.50)
    private val AMOUNT_PREFIX_REGEX = Pattern.compile(
        "(?i)(?:₹|Rs\\.?|INR|Rupees)\\s*([1-9]\\d{0,2}(?:,\\d{2,3})*(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    private val AMOUNT_SUFFIX_REGEX = Pattern.compile(
        "(?i)\\b([1-9]\\d{0,2}(?:,\\d{2,3})*(?:\\.\\d{1,2})?|\\d+(?:\\.\\d{1,2})?)\\s*(?:rupees|rs\\.?|inr|₹)\\b",
        Pattern.CASE_INSENSITIVE
    )

    private val SENDER_REGEX = Pattern.compile(
        "(?i)(?:received|credited|from|sent\\s+you)\\s+(?:from|by|vpa)?\\s*([A-Za-z\\s]{2,25})(?:\\s+via|\\s+on|\\s+for|\\s+\\.|\\,|\\d|\$)",
        Pattern.CASE_INSENSITIVE
    )

    fun analyze(
        payload: NotificationPayload,
        enabledPackages: Set<String>,
        customApps: List<PaymentAppConfig> = emptyList()
    ): PaymentDetectionResult {
        val pkg = payload.packageName.lowercase(Locale.ROOT)

        // Find matching app config from defaults or custom apps
        val appConfig = PaymentAppConfig.DEFAULT_APPS.find { it.packageName.equals(pkg, ignoreCase = true) }
            ?: customApps.find { it.packageName.equals(pkg, ignoreCase = true) }

        val appName = appConfig?.appName ?: resolveKnownAppName(pkg)
        val isWhitelisted = enabledPackages.contains(pkg) || enabledPackages.any { it.equals(pkg, ignoreCase = true) }

        val rawText = combineNotificationText(payload)
        val lowerText = rawText.lowercase(Locale.ROOT)

        if (!isWhitelisted) {
            return PaymentDetectionResult(
                status = DetectionStatus.NOT_PAYMENT_APP,
                isPaymentApp = false,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.0,
                appName = appName,
                reason = "Package $pkg is not in enabled payment app whitelist"
            )
        }

        // Step 1: Rejection signal check (failed, declined, payment requests)
        val containsRejection = REJECTION_KEYWORDS.any { lowerText.contains(it) }
        if (containsRejection) {
            return PaymentDetectionResult(
                status = DetectionStatus.NOT_INCOMING_PAYMENT,
                isPaymentApp = true,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.0,
                appName = appName,
                reason = "Contains payment rejection/request/failed keyword"
            )
        }

        // Step 2: Outgoing vs Incoming check
        val containsOutgoing = OUTGOING_KEYWORDS.any { lowerText.contains(it) }
        val containsIncoming = INCOMING_KEYWORDS.any { lowerText.contains(it) }

        if (containsOutgoing && !containsIncoming) {
            return PaymentDetectionResult(
                status = DetectionStatus.NOT_INCOMING_PAYMENT,
                isPaymentApp = true,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.0,
                appName = appName,
                reason = "Contains outgoing payment signal (paid to/sent to/debited)"
            )
        }

        if (!containsIncoming) {
            return PaymentDetectionResult(
                status = DetectionStatus.NOT_INCOMING_PAYMENT,
                isPaymentApp = true,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.0,
                appName = appName,
                reason = "No incoming payment keywords found in notification"
            )
        }

        // Step 3: Candidate extraction
        val extractedAmounts = extractCandidateAmountsWithPositions(rawText)
        if (extractedAmounts.isEmpty()) {
            return PaymentDetectionResult(
                status = DetectionStatus.AMBIGUOUS,
                isPaymentApp = true,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.3,
                appName = appName,
                reason = "Incoming keywords present but no valid monetary amount detected"
            )
        }

        val selectedAmount = selectIncomingAmount(rawText, lowerText, extractedAmounts)
            ?: extractedAmounts.firstOrNull()?.value

        if (selectedAmount == null || selectedAmount <= 0.0) {
            return PaymentDetectionResult(
                status = DetectionStatus.AMBIGUOUS,
                isPaymentApp = true,
                isIncomingPayment = false,
                amount = null,
                rawText = rawText,
                confidence = 0.2,
                appName = appName,
                reason = "Could not resolve valid incoming amount"
            )
        }

        val senderName = extractSenderName(rawText)

        // Calculate confidence
        var confidence = 0.90
        if (containsOutgoing) confidence -= 0.3
        if (senderName != null) confidence += 0.08

        return PaymentDetectionResult(
            status = DetectionStatus.INCOMING_PAYMENT,
            isPaymentApp = true,
            isIncomingPayment = true,
            amount = selectedAmount,
            currency = "INR",
            senderName = senderName,
            rawText = rawText,
            confidence = confidence.coerceIn(0.0, 1.0),
            appName = appName,
            reason = "Valid incoming payment detected: ₹$selectedAmount"
        )
    }

    private fun combineNotificationText(payload: NotificationPayload): String {
        val parts = listOfNotNull(payload.title, payload.text, payload.bigText, payload.subText)
            .filter { it.isNotBlank() }
        return parts.joinToString(". ")
    }

    data class AmountCandidate(
        val value: Double,
        val startIndex: Int,
        val endIndex: Int,
        val matchedString: String
    )

    private fun extractCandidateAmountsWithPositions(text: String): List<AmountCandidate> {
        val candidates = mutableListOf<AmountCandidate>()

        fun tryAdd(matchedStr: String, amountStr: String, start: Int, end: Int) {
            val cleanStr = amountStr.replace(",", "").trim()
            val valDouble = cleanStr.toDoubleOrNull()
            if (valDouble != null && valDouble > 0.0 && valDouble < 100000000.0) {
                // Reject if this looks like a 10+ digit account/UTR/phone number without currency symbol
                if (valDouble >= 1000000000.0 && !matchedStr.contains("₹") && !matchedStr.lowercase().contains("rs")) {
                    return
                }
                candidates.add(AmountCandidate(valDouble, start, end, matchedStr))
            }
        }

        val matcher1 = AMOUNT_PREFIX_REGEX.matcher(text)
        while (matcher1.find()) {
            val fullMatch = matcher1.group(0) ?: ""
            val amtMatch = matcher1.group(1) ?: ""
            tryAdd(fullMatch, amtMatch, matcher1.start(), matcher1.end())
        }

        val matcher2 = AMOUNT_SUFFIX_REGEX.matcher(text)
        while (matcher2.find()) {
            val fullMatch = matcher2.group(0) ?: ""
            val amtMatch = matcher2.group(1) ?: ""
            tryAdd(fullMatch, amtMatch, matcher2.start(), matcher2.end())
        }

        return candidates.distinctBy { Pair(it.value, it.startIndex) }
    }

    private fun selectIncomingAmount(
        originalText: String,
        lowerText: String,
        candidates: List<AmountCandidate>
    ): Double? {
        if (candidates.size == 1) {
            val cand = candidates[0]
            if (isAssociatedWithBalanceOrRef(lowerText, cand.startIndex)) {
                return null
            }
            return cand.value
        }

        var bestCandidate: AmountCandidate? = null
        var highestScore = -999.0

        for (cand in candidates) {
            var score = 0.0

            if (isAssociatedWithBalanceOrRef(lowerText, cand.startIndex)) {
                score -= 100.0
            }

            var minIncomingDistance = Int.MAX_VALUE
            for (kw in INCOMING_KEYWORDS) {
                var kwIndex = lowerText.indexOf(kw)
                while (kwIndex != -1) {
                    val dist = Math.abs(cand.startIndex - kwIndex)
                    if (dist < minIncomingDistance) {
                        minIncomingDistance = dist
                    }
                    kwIndex = lowerText.indexOf(kw, kwIndex + 1)
                }
            }

            if (minIncomingDistance != Int.MAX_VALUE) {
                score += (200.0 - minIncomingDistance)
            }

            if (cand.matchedString.contains("₹") || cand.matchedString.lowercase().contains("rs")) {
                score += 30.0
            }

            if (score > highestScore) {
                highestScore = score
                bestCandidate = cand
            }
        }

        return if (highestScore > -50.0) bestCandidate?.value else null
    }

    private fun isAssociatedWithBalanceOrRef(lowerText: String, charIndex: Int): Boolean {
        val start = (charIndex - 35).coerceAtLeast(0)
        val end = (charIndex + 30).coerceAtMost(lowerText.length)
        val snippet = lowerText.substring(start, end)
        return BALANCE_CONTEXT_KEYWORDS.any { snippet.contains(it) }
    }

    private fun extractSenderName(text: String): String? {
        val matcher = SENDER_REGEX.matcher(text)
        if (matcher.find()) {
            val name = matcher.group(1)?.trim()
            if (!name.isNullOrBlank() && name.length in 3..25) {
                val cleanName = name.replace(Regex("(?i)(?:via|upi|ref|utr|a/c|account|bank|balance|rs|inr)"), "").trim()
                if (cleanName.length >= 2) return cleanName.capitalizeWords()
            }
        }
        return null
    }

    private fun String.capitalizeWords(): String {
        return this.split(" ").joinToString(" ") { word ->
            word.lowercase(Locale.ROOT).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
        }
    }

    private fun resolveKnownAppName(pkg: String): String {
        return when {
            pkg.contains("phonepe") -> "PhonePe"
            pkg.contains("paisa") || pkg.contains("gpay") -> "Google Pay"
            pkg.contains("paytm") -> "Paytm"
            pkg.contains("upiapp") || pkg.contains("bhim") -> "BHIM UPI"
            pkg.contains("amazon") -> "Amazon Pay"
            pkg.contains("cred") -> "CRED Pay"
            pkg.contains("whatsapp") -> "WhatsApp Pay"
            pkg.contains("messaging") || pkg.contains("mms") -> "Bank SMS"
            else -> pkg.split(".").lastOrNull()?.replaceFirstChar { it.uppercase() } ?: "Payment App"
        }
    }
}


package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.db.PaymentDao
import com.example.data.model.PaymentAppConfig
import com.example.data.model.PaymentRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class PaymentRepository(
    private val paymentDao: PaymentDao,
    context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("soundbox_prefs", Context.MODE_PRIVATE)

    private val _isSoundboxActive = MutableStateFlow(prefs.getBoolean("soundbox_active", true))
    val isSoundboxActive: StateFlow<Boolean> = _isSoundboxActive.asStateFlow()

    private val _enabledAppPackages = MutableStateFlow<Set<String>>(loadEnabledPackages())
    val enabledAppPackages: StateFlow<Set<String>> = _enabledAppPackages.asStateFlow()


    private val _voiceEnabled = MutableStateFlow(prefs.getBoolean("voice_enabled", true))
    val voiceEnabled: StateFlow<Boolean> = _voiceEnabled.asStateFlow()

    private val _chimeEnabled = MutableStateFlow(prefs.getBoolean("chime_enabled", true))
    val chimeEnabled: StateFlow<Boolean> = _chimeEnabled.asStateFlow()

    private val _speechRate = MutableStateFlow(prefs.getFloat("speech_rate", 1.0f))
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _speechVolume = MutableStateFlow(prefs.getFloat("speech_volume", 1.0f))
    val speechVolume: StateFlow<Float> = _speechVolume.asStateFlow()

    private val _soundLanguage = MutableStateFlow(prefs.getString("sound_language", "hi") ?: "hi")
    val soundLanguage: StateFlow<String> = _soundLanguage.asStateFlow()

    private val _announcedCount = MutableStateFlow(prefs.getInt("announced_count", 0))
    val announcedCount: StateFlow<Int> = _announcedCount.asStateFlow()

    private val _isSubscribed = MutableStateFlow(prefs.getBoolean("is_subscribed", false))
    val isSubscribed: StateFlow<Boolean> = _isSubscribed.asStateFlow()

    private val _subscriptionExpiry = MutableStateFlow(prefs.getLong("subscription_expiry", 0L))
    val subscriptionExpiry: StateFlow<Long> = _subscriptionExpiry.asStateFlow()

    private val _razorpayKeyId = MutableStateFlow(prefs.getString("razorpay_key_id", "rzp_test_SoundboxSub69") ?: "rzp_test_SoundboxSub69")
    val razorpayKeyId: StateFlow<String> = _razorpayKeyId.asStateFlow()

    private val storedPaymentLink = prefs.getString("razorpay_payment_link", "https://razorpay.me/@soundbox") ?: "https://razorpay.me/@soundbox"
    private val initialPaymentLink = if (storedPaymentLink.contains("shaikh8963") || storedPaymentLink.contains("voicepay") || storedPaymentLink.isBlank()) "https://razorpay.me/@soundbox" else storedPaymentLink

    private val _razorpayPaymentLink = MutableStateFlow(initialPaymentLink)
    val razorpayPaymentLink: StateFlow<String> = _razorpayPaymentLink.asStateFlow()

    private val _customApps = MutableStateFlow<List<PaymentAppConfig>>(loadCustomApps())
    val customApps: StateFlow<List<PaymentAppConfig>> = _customApps.asStateFlow()

    val allPayments: Flow<List<PaymentRecord>> = paymentDao.getAllPayments()

    fun getTodayPayments(): Flow<List<PaymentRecord>> {
        return paymentDao.getTodayPayments(getStartOfDayTimestamp())
    }

    fun getTodayCount(): Flow<Int> {
        return paymentDao.getTodayCount(getStartOfDayTimestamp())
    }

    fun getTodayTotal(): Flow<Double?> {
        return paymentDao.getTodayTotal(getStartOfDayTimestamp())
    }

    fun getLatestPayment(): Flow<PaymentRecord?> {
        return paymentDao.getLatestPayment()
    }

    suspend fun recordPayment(record: PaymentRecord): Long {
        return paymentDao.insertPayment(record)
    }

    suspend fun clearHistory() {
        paymentDao.clearAllHistory()
    }

    suspend fun deletePayment(id: Long) {
        paymentDao.deletePaymentById(id)
    }

    fun setSoundboxActive(active: Boolean) {
        _isSoundboxActive.value = active
        prefs.edit().putBoolean("soundbox_active", active).apply()
    }

    fun isAppEnabled(packageName: String): Boolean {

        return enabledAppPackages.value.contains(packageName)
    }

    fun setAppEnabled(packageName: String, enabled: Boolean) {
        val current = _enabledAppPackages.value.toMutableSet()
        if (enabled) {
            current.add(packageName)
        } else {
            current.remove(packageName)
        }
        _enabledAppPackages.value = current
        saveEnabledPackages(current)
    }

    fun setVoiceEnabled(enabled: Boolean) {
        _voiceEnabled.value = enabled
        prefs.edit().putBoolean("voice_enabled", enabled).apply()
    }

    fun setChimeEnabled(enabled: Boolean) {
        _chimeEnabled.value = enabled
        prefs.edit().putBoolean("chime_enabled", enabled).apply()
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate
        prefs.edit().putFloat("speech_rate", rate).apply()
    }

    fun setSpeechVolume(volume: Float) {
        _speechVolume.value = volume
        prefs.edit().putFloat("speech_volume", volume).apply()
    }

    fun setSoundLanguage(languageCode: String) {
        val lang = languageCode.lowercase().trim()
        _soundLanguage.value = lang
        prefs.edit().putString("sound_language", lang).apply()
    }

    fun isSubscriptionActive(): Boolean {
        if (!_isSubscribed.value) return false
        val expiry = _subscriptionExpiry.value
        return expiry == 0L || expiry > System.currentTimeMillis()
    }

    fun canAnnouncePaymentSound(): Boolean {
        return isSubscriptionActive() || _announcedCount.value < 1
    }

    fun incrementAnnouncedCount() {
        val newCount = _announcedCount.value + 1
        _announcedCount.value = newCount
        prefs.edit().putInt("announced_count", newCount).apply()
    }

    fun activateSubscription(months: Int = 1) {
        val expiry = System.currentTimeMillis() + (months * 30L * 24 * 60 * 60 * 1000)
        _isSubscribed.value = true
        _subscriptionExpiry.value = expiry
        prefs.edit()
            .putBoolean("is_subscribed", true)
            .putLong("subscription_expiry", expiry)
            .apply()
    }

    fun cancelSubscription() {
        _isSubscribed.value = false
        _subscriptionExpiry.value = 0L
        prefs.edit()
            .putBoolean("is_subscribed", false)
            .putLong("subscription_expiry", 0L)
            .apply()
    }

    fun setRazorpayKeyId(keyId: String) {
        val clean = keyId.trim()
        _razorpayKeyId.value = clean
        prefs.edit().putString("razorpay_key_id", clean).apply()
    }

    fun setRazorpayPaymentLink(link: String) {
        val clean = link.trim()
        _razorpayPaymentLink.value = clean
        prefs.edit().putString("razorpay_payment_link", clean).apply()
    }

    fun addCustomApp(appName: String, packageName: String) {
        if (packageName.isBlank() || appName.isBlank()) return
        val newApp = PaymentAppConfig(
            id = "custom_${System.currentTimeMillis()}",
            appName = appName.trim(),
            packageName = packageName.trim(),
            isEnabled = true,
            category = "Custom App"
        )
        val updated = _customApps.value + newApp
        _customApps.value = updated
        saveCustomApps(updated)
        setAppEnabled(packageName.trim(), true)
    }

    private fun loadEnabledPackages(): Set<String> {
        val saved = prefs.getStringSet("enabled_packages", null)
        if (saved != null) return saved
        // Default: enable all default payment apps
        return PaymentAppConfig.DEFAULT_APPS.map { it.packageName }.toSet()
    }

    private fun saveEnabledPackages(packages: Set<String>) {
        prefs.edit().putStringSet("enabled_packages", packages).apply()
    }

    private fun loadCustomApps(): List<PaymentAppConfig> {
        val customStr = prefs.getString("custom_apps_csv", "") ?: ""
        if (customStr.isBlank()) return emptyList()
        return customStr.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 2) {
                PaymentAppConfig(
                    id = "custom_${parts[1].hashCode()}",
                    appName = parts[0],
                    packageName = parts[1],
                    isEnabled = true,
                    category = "Custom App"
                )
            } else null
        }
    }

    private fun saveCustomApps(apps: List<PaymentAppConfig>) {
        val csv = apps.joinToString(";") { "${it.appName}|${it.packageName}" }
        prefs.edit().putString("custom_apps_csv", csv).apply()
    }

    private fun getStartOfDayTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

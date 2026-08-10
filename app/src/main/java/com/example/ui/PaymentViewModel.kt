package com.example.ui

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.PaymentAppConfig
import com.example.data.model.PaymentRecord
import com.example.data.repository.PaymentRepository
import com.example.parser.DetectionStatus
import com.example.parser.NotificationPayload
import com.example.parser.PaymentNotificationAnalyzer
import com.example.service.PaymentEventBus
import com.example.service.SoundboxNotificationListener
import com.example.sound.SoundBoxSpeaker
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val repository: PaymentRepository,
    private val context: Context
) : ViewModel() {

    private val speaker = SoundBoxSpeaker(context)

    private val _isPermissionGranted = MutableStateFlow(checkNotificationPermission(context))
    val isPermissionGranted: StateFlow<Boolean> = _isPermissionGranted.asStateFlow()

    val isSoundboxActive: StateFlow<Boolean> = repository.isSoundboxActive
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)


    private val _currentPaymentOverlay = MutableStateFlow<PaymentRecord?>(null)
    val currentPaymentOverlay: StateFlow<PaymentRecord?> = _currentPaymentOverlay.asStateFlow()

    private val _simulationMessage = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val simulationMessage: SharedFlow<String> = _simulationMessage.asSharedFlow()

    val todayCount: StateFlow<Int> = repository.getTodayCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayTotal: StateFlow<Double?> = repository.getTodayTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val latestPayment: StateFlow<PaymentRecord?> = repository.getLatestPayment()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allPayments: StateFlow<List<PaymentRecord>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enabledPackages: StateFlow<Set<String>> = repository.enabledAppPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val customApps: StateFlow<List<PaymentAppConfig>> = repository.customApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceEnabled: StateFlow<Boolean> = repository.voiceEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val chimeEnabled: StateFlow<Boolean> = repository.chimeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val speechRate: StateFlow<Float> = repository.speechRate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val speechVolume: StateFlow<Float> = repository.speechVolume
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val soundLanguage: StateFlow<String> = repository.soundLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "hi")

    val isSubscribed: StateFlow<Boolean> = repository.isSubscribed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val announcedCount: StateFlow<Int> = repository.announcedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val subscriptionExpiry: StateFlow<Long> = repository.subscriptionExpiry
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val razorpayKeyId: StateFlow<String> = repository.razorpayKeyId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "rzp_test_SoundboxSub69")

    val razorpayPaymentLink: StateFlow<String> = repository.razorpayPaymentLink
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "https://razorpay.me/@soundbox")

    init {
        // Collect real-time payment events from listener service
        viewModelScope.launch {
            PaymentEventBus.paymentEvents.collect { record ->
                if (isSoundboxActive.value) {
                    _currentPaymentOverlay.value = record
                }
            }
        }

    }

    fun refreshPermissionState() {
        _isPermissionGranted.value = checkNotificationPermission(context)
    }

    fun setSoundboxActive(active: Boolean) {
        repository.setSoundboxActive(active)
    }


    fun toggleAppEnabled(packageName: String, enabled: Boolean) {
        repository.setAppEnabled(packageName, enabled)
    }

    fun setVoiceEnabled(enabled: Boolean) {
        repository.setVoiceEnabled(enabled)
    }

    fun setChimeEnabled(enabled: Boolean) {
        repository.setChimeEnabled(enabled)
    }

    fun setSpeechRate(rate: Float) {
        repository.setSpeechRate(rate)
    }

    fun setSpeechVolume(volume: Float) {
        repository.setSpeechVolume(volume)
    }

    fun setSoundLanguage(languageCode: String) {
        repository.setSoundLanguage(languageCode)
    }

    fun activateSubscription() {
        repository.activateSubscription(months = 1)
        _simulationMessage.tryEmit("🎉 Subscription activated! Monthly plan active @ ₹69/month.")
    }

    fun cancelSubscription() {
        repository.cancelSubscription()
        _simulationMessage.tryEmit("Subscription cancelled.")
    }

    fun setRazorpayKeyId(keyId: String) {
        repository.setRazorpayKeyId(keyId)
        _simulationMessage.tryEmit("Razorpay Key ID updated: $keyId")
    }

    fun setRazorpayPaymentLink(link: String) {
        repository.setRazorpayPaymentLink(link)
        _simulationMessage.tryEmit("Razorpay Personal Link updated: $link")
    }

    fun canAnnouncePayment(): Boolean {
        return repository.canAnnouncePaymentSound()
    }

    fun addCustomApp(appName: String, packageName: String) {
        repository.addCustomApp(appName, packageName)
    }

    fun playTestSound() {
        speaker.playPaymentChimeAndAnnounce(
            amount = 500.0,
            playChime = chimeEnabled.value,
            playVoice = voiceEnabled.value,
            languageCode = soundLanguage.value,
            speechRate = speechRate.value,
            speechVolume = speechVolume.value
        )
    }


    fun showTestOverlay() {
        playTestSound()
        _currentPaymentOverlay.value = PaymentRecord(
            id = -1,
            amount = 500.0,
            currency = "INR",
            appName = "Test Sound",
            packageName = "com.test.soundbox",
            senderName = "Test Customer",
            rawText = "₹500 received from Test Customer",
            timestamp = System.currentTimeMillis()
        )
    }

    fun simulateNotification(appName: String, packageName: String, text: String) {
        viewModelScope.launch {
            val enabledPkgs = enabledPackages.value + packageName
            val custom = customApps.value

            val payload = NotificationPayload(
                packageName = packageName,
                title = appName,
                text = text
            )

            val result = PaymentNotificationAnalyzer.analyze(payload, enabledPkgs, custom)

            if (result.status == DetectionStatus.INCOMING_PAYMENT && result.amount != null) {
                val record = PaymentRecord(
                    amount = result.amount,
                    currency = result.currency,
                    appName = result.appName,
                    packageName = packageName,
                    senderName = result.senderName,
                    rawText = text,
                    timestamp = System.currentTimeMillis()
                )

                val id = repository.recordPayment(record)
                val savedRecord = record.copy(id = id)

                speaker.playPaymentChimeAndAnnounce(
                    amount = result.amount,
                    playChime = chimeEnabled.value,
                    playVoice = voiceEnabled.value,
                    languageCode = soundLanguage.value,
                    speechRate = speechRate.value,
                    speechVolume = speechVolume.value
                )

                _currentPaymentOverlay.value = savedRecord
                _simulationMessage.emit("SUCCESS: Incoming payment of ₹${result.amount} detected and announced!")
            } else {
                _simulationMessage.emit("IGNORED: ${result.reason}")
            }
        }
    }

    fun dismissOverlay() {
        _currentPaymentOverlay.value = null
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun deletePayment(id: Long) {
        viewModelScope.launch {
            repository.deletePayment(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        speaker.shutdown()
    }

    companion object {
        fun checkNotificationPermission(context: Context): Boolean {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            val myComponent = ComponentName(context, SoundboxNotificationListener::class.java).flattenToString()
            return flat != null && flat.contains(myComponent)
        }
    }
}

class PaymentViewModelFactory(
    private val repository: PaymentRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaymentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PaymentViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

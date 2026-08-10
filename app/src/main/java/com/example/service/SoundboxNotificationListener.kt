package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.data.db.AppDatabase
import com.example.data.model.PaymentRecord
import com.example.data.repository.PaymentRepository
import com.example.parser.DetectionStatus
import com.example.parser.NotificationPayload
import com.example.parser.PaymentNotificationAnalyzer
import com.example.sound.SoundBoxSpeaker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SoundboxNotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var repository: PaymentRepository? = null
    private var speaker: SoundBoxSpeaker? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("SoundboxListener", "SoundboxNotificationListener created")
        initDependencies(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.i("SoundboxListener", "NotificationListenerConnected successfully! Live payment listening active.")
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        Log.w("SoundboxListener", "NotificationListenerDisconnected! Attempting auto-rebind...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                requestRebind(ComponentName(this, SoundboxNotificationListener::class.java))
            } catch (e: Exception) {
                Log.e("SoundboxListener", "Failed to request rebind: ${e.message}")
            }
        }
    }

    private fun initDependencies(context: Context) {
        if (repository == null) {
            val db = AppDatabase.getDatabase(context)
            repository = PaymentRepository(db.paymentDao(), context)
        }
        if (speaker == null) {
            speaker = SoundBoxSpeaker(context)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        val pkgName = sbn.packageName ?: return
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

        val payload = NotificationPayload(
            packageName = pkgName,
            title = title,
            text = text,
            bigText = bigText,
            subText = subText,
            postTime = sbn.postTime
        )

        initDependencies(this)
        val repo = repository ?: return

        serviceScope.launch {
            try {
                // Check if global active switch is on
                val isActive = repo.isSoundboxActive.first()
                if (!isActive) {
                    Log.d("SoundboxListener", "Soundbox is currently turned off by user. Skipping notification.")
                    return@launch
                }

                val enabledPackages = repo.enabledAppPackages.first()
                val customApps = repo.customApps.first()

                val result = PaymentNotificationAnalyzer.analyze(
                    payload = payload,
                    enabledPackages = enabledPackages,
                    customApps = customApps
                )

                Log.d("SoundboxListener", "Analyzed notification from $pkgName: status=${result.status}, amount=${result.amount}, appName=${result.appName}")

                if (result.status == DetectionStatus.INCOMING_PAYMENT && result.amount != null) {
                    val amount = result.amount

                    val isDup = DuplicateProtection.isDuplicate(
                        packageName = pkgName,
                        amount = amount,
                        notificationKey = sbn.key,
                        rawText = result.rawText
                    )

                    if (!isDup) {
                        Log.i("SoundboxListener", "REAL INCOMING PAYMENT DETECTED: ₹$amount from ${result.appName} (Sender: ${result.senderName})")

                        val record = PaymentRecord(
                            amount = amount,
                            currency = result.currency,
                            appName = result.appName,
                            packageName = pkgName,
                            senderName = result.senderName,
                            rawText = result.rawText,
                            timestamp = System.currentTimeMillis()
                        )

                        val savedId = repo.recordPayment(record)
                        val savedRecord = record.copy(id = savedId)

                        // Emit to UI event bus for real-time overlay & list updates
                        PaymentEventBus.emitPayment(savedRecord)

                        // Sound & TTS
                        val voiceOn = repo.voiceEnabled.first()
                        val chimeOn = repo.chimeEnabled.first()
                        val rate = repo.speechRate.first()
                        val volume = repo.speechVolume.first()
                        val lang = repo.soundLanguage.first()

                        val canAnnounce = repo.canAnnouncePaymentSound()

                        if (canAnnounce) {
                            repo.incrementAnnouncedCount()
                            speaker?.playPaymentChimeAndAnnounce(
                                amount = amount,
                                playChime = chimeOn,
                                playVoice = voiceOn,
                                languageCode = lang,
                                speechRate = rate,
                                speechVolume = volume
                            )
                        } else {
                            Log.w("SoundboxListener", "Payment sound blocked! 1 free announcement used. ₹69/month subscription required.")
                            // Play subscription warning speech so user knows sound is locked
                            if (voiceOn) {
                                val lockNotice = when (lang.lowercase()) {
                                    "mr" -> "पेमेंट मिळाले. आवाज चालू ठेवण्यासाठी ₹69 चे सबस्क्रिप्शन घ्या."
                                    "en" -> "Payment received. Subscribe for 69 rupees per month to unlock sound."
                                    else -> "पेमेंट प्राप्त हुआ. साउंड चालू रखने के लिए ₹69 का सब्सक्रिप्शन लें."
                                }
                                speaker?.playPaymentChimeAndAnnounce(
                                    amount = amount,
                                    playChime = chimeOn,
                                    playVoice = true,
                                    languageCode = lang,
                                    speechRate = rate,
                                    speechVolume = volume
                                )
                            }
                        }
                    } else {
                        Log.d("SoundboxListener", "Ignored duplicate payment notification for ₹$amount")
                    }
                }
            } catch (e: Exception) {
                Log.e("SoundboxListener", "Error processing notification: ${e.message}", e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speaker?.shutdown()
    }
}


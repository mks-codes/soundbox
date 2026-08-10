package com.example.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.parser.NumberToWords
import java.util.Locale

class SoundBoxSpeaker(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error initializing TTS: ${e.message}")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // Default to Hindi
            val result = tts?.setLanguage(Locale("hi", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("en", "IN"))
            }

            // Set TTS audio attributes for accessibility/speech usage so it plays loudly over music
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            tts?.setAudioAttributes(audioAttributes)
            isTtsInitialized = true
            Log.d("SoundBoxSpeaker", "TTS initialized successfully with default Hindi/Indian locale")
        } else {
            Log.e("SoundBoxSpeaker", "TTS initialization failed with status: $status")
        }
    }

    private fun requestAudioFocus(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val playbackAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()

                focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(playbackAttributes)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener { }
                    .build()

                focusRequest?.let { audioManager?.requestAudioFocus(it) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED } ?: false
            } else {
                @Suppress("DEPRECATION")
                audioManager?.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error requesting audio focus: ${e.message}")
            false
        }
    }

    private fun abandonAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager?.abandonAudioFocus(null)
            }
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error abandoning audio focus: ${e.message}")
        }
    }

    fun playPaymentChimeAndAnnounce(
        amount: Double,
        playChime: Boolean = true,
        playVoice: Boolean = true,
        languageCode: String = "hi",
        speechRate: Float = 1.0f,
        speechVolume: Float = 1.0f,
        onComplete: (() -> Unit)? = null
    ) {
        requestAudioFocus()

        if (playChime) {
            playMerchantChime()
        }

        val chimeDelayMs = if (playChime) 550L else 0L

        mainHandler.postDelayed({
            if (playVoice) {
                speakAmount(amount, languageCode, speechRate, speechVolume)
            } else {
                abandonAudioFocus()
            }
            onComplete?.invoke()
        }, chimeDelayMs)
    }

    fun playMerchantChime() {
        try {
            val toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 200)
            mainHandler.postDelayed({
                try {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP2, 250)
                    mainHandler.postDelayed({
                        toneGenerator.release()
                    }, 300)
                } catch (e: Exception) {
                    Log.e("SoundBoxSpeaker", "Error in chime step 2: ${e.message}")
                }
            }, 220)
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error playing chime: ${e.message}")
        }
    }

    fun speakAmount(
        amount: Double,
        languageCode: String = "hi",
        speechRate: Float = 1.0f,
        speechVolume: Float = 1.0f
    ) {
        if (!isTtsInitialized || tts == null) {
            Log.w("SoundBoxSpeaker", "TTS not initialized yet")
            abandonAudioFocus()
            return
        }

        val targetLocale = when (languageCode.lowercase().trim()) {
            "mr" -> Locale("mr", "IN")
            "en" -> Locale("en", "IN")
            else -> Locale("hi", "IN")
        }

        try {
            val result = tts?.setLanguage(targetLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to Hindi or English if specific locale voice is missing
                tts?.setLanguage(Locale("hi", "IN"))
            }
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error setting TTS language $languageCode: ${e.message}")
        }

        val speechText = NumberToWords.convertToSpeechText(amount, languageCode)

        val params = android.os.Bundle()
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, speechVolume.coerceIn(0.1f, 1.0f))

        tts?.apply {
            setSpeechRate(speechRate.coerceIn(0.5f, 2.0f))
            speak(
                speechText,
                TextToSpeech.QUEUE_FLUSH,
                params,
                "PAYMENT_ANNOUNCE_${System.currentTimeMillis()}"
            )
        }

        // Release focus after reasonable speech delay
        val speechDurationEstimateMs = (speechText.length * 80L) + 1200L
        mainHandler.postDelayed({
            abandonAudioFocus()
        }, speechDurationEstimateMs)
    }

    fun speakTestSound(languageCode: String = "hi", speechRate: Float = 1.0f) {
        playPaymentChimeAndAnnounce(
            amount = 500.0,
            playChime = true,
            playVoice = true,
            languageCode = languageCode,
            speechRate = speechRate
        )
    }


    fun shutdown() {
        try {
            abandonAudioFocus()
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e("SoundBoxSpeaker", "Error shutting down TTS: ${e.message}")
        }
    }
}


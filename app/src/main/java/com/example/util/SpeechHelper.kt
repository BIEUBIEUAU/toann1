package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Converts numbers (0..999) and math symbols into natural Vietnamese spoken text
 * so TextToSpeech pronounces numbers properly (e.g., 35 -> "ba mươi lăm", 21 -> "hai mươi mốt").
 */
object VietnameseSpeechFormatter {
    private val digits = arrayOf(
        "không", "một", "hai", "ba", "bốn",
        "năm", "sáu", "bảy", "tám", "chín",
    )

    fun numberToVietnamese(n: Int): String {
        if (n < 0) return "âm ${numberToVietnamese(-n)}"
        if (n < 10) return digits[n]
        if (n < 20) {
            return when (n) {
                10 -> "mười"
                15 -> "mười lăm"
                else -> "mười ${digits[n % 10]}"
            }
        }
        if (n < 100) {
            val tens = n / 10
            val units = n % 10
            val tensWord = "${digits[tens]} mươi"
            return when (units) {
                0 -> tensWord
                1 -> "$tensWord mốt"
                4 -> "$tensWord tư"
                5 -> "$tensWord lăm"
                else -> "$tensWord ${digits[units]}"
            }
        }
        if (n < 1000) {
            val hundreds = n / 100
            val rem = n % 100
            val head = "${digits[hundreds]} trăm"
            return when {
                rem == 0 -> head
                rem < 10 -> "$head linh ${digits[rem]}"
                else -> "$head ${numberToVietnamese(rem)}"
            }
        }
        return n.toString()
    }

    fun formatForSpeech(raw: String): String {
        var text = raw
            .replace(Regex("""[💎💡🎉✨🔥🪙🎁🔒🚀🛠️⚡⭐✅❌❤️🧡💛💚💙💜🍅🍎🍓🍌🥕🐟🐧🎲⏰📅📏]"""), " ")
            .replace("·", ", ")
            .replace("→", " đến ")
            .replace("≥", " lớn hơn hoặc bằng ")
            .replace("≤", " bé hơn hoặc bằng ")
            .replace("+", " cộng ")
            .replace("−", " trừ ")
            .replace("=", " bằng ")
            .replace(">", " lớn hơn ")
            .replace("<", " bé hơn ")
            .replace("×", " nhân ")
            .replace("÷", " chia ")
            .replace(Regex("""(?<=\s|\d)-(?=\s|\d)"""), " trừ ")
            .replace(Regex("""\bcm\b""", RegexOption.IGNORE_CASE), " xăng ti mét ")
            .replace(Regex("""(?<=[\s+−=<>'"(])\?(?=[\s+−=<>'").,]|$)"""), " mấy ")
            .replace("...", " mấy ")

        text = Regex("""\b(\d{1,3})\b""").replace(text) { match ->
            val value = match.groupValues[1].toIntOrNull()
            if (value != null && value in 0..999) numberToVietnamese(value) else match.value
        }

        return text.replace(Regex("""\s+"""), " ").trim()
    }
}

private data class PendingSpeech(
    val text: String,
    val queueMode: Int,
    val onComplete: (() -> Unit)?,
)

class SpeechHelper(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsInitialized = false
    private var ttsReady = false
    private var pendingSpeech: PendingSpeech? = null
    private val completionCallbacks = ConcurrentHashMap<String, () -> Unit>()

    private val _hasVietnameseVoice = MutableStateFlow(true)
    val hasVietnameseVoice: StateFlow<Boolean> = _hasVietnameseVoice.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val toneGen: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 48)
    }.getOrNull()

    init {
        initTts()
    }

    private fun initTts() {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                ttsInitialized = true
                if (status != TextToSpeech.SUCCESS) {
                    ttsReady = false
                    _hasVietnameseVoice.value = false
                    Log.w("SpeechHelper", "TextToSpeech init failed with status=$status")
                    flushPendingAsFailed()
                    return@TextToSpeech
                }
                val engine = tts ?: return@TextToSpeech
                runCatching {
                    engine.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build(),
                    )
                }

                // Try Vietnamese locales robustly before falling back to system default
                val viSelected = selectVietnameseVoice(engine)
                _hasVietnameseVoice.value = viSelected
                if (!viSelected) {
                    runCatching { engine.language = Locale.getDefault() }
                }

                engine.setSpeechRate(0.92f)
                engine.setPitch(1.06f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        utteranceId?.let { id -> completionCallbacks.remove(id)?.invoke() }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        utteranceId?.let { id -> completionCallbacks.remove(id)?.invoke() }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                        Log.w("SpeechHelper", "TTS utterance error code=$errorCode")
                        utteranceId?.let { id -> completionCallbacks.remove(id)?.invoke() }
                    }
                })

                ttsReady = true
                val pending = pendingSpeech
                pendingSpeech = null
                if (pending != null) {
                    speak(pending.text, true, pending.queueMode, pending.onComplete)
                }
            }
        }.onFailure { err ->
            ttsInitialized = true
            ttsReady = false
            _hasVietnameseVoice.value = false
            Log.e("SpeechHelper", "Failed to create TextToSpeech", err)
            flushPendingAsFailed()
        }
    }

    private fun selectVietnameseVoice(engine: TextToSpeech): Boolean {
        val candidates = listOf(
            Locale.forLanguageTag("vi-VN"),
            Locale.Builder().setLanguage("vi").setRegion("VN").build(),
            Locale.Builder().setLanguage("vi").build(),
        )
        for (loc in candidates) {
            val res = runCatching { engine.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res >= TextToSpeech.LANG_AVAILABLE) return true
        }
        val availableVi = runCatching {
            engine.availableLanguages?.firstOrNull { it.language.equals("vi", ignoreCase = true) }
        }.getOrNull()
        if (availableVi != null) {
            val res = runCatching { engine.setLanguage(availableVi) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res >= TextToSpeech.LANG_AVAILABLE) return true
        }
        val viVoice = runCatching {
            engine.voices?.firstOrNull { it.locale?.language.equals("vi", ignoreCase = true) }
        }.getOrNull()
        if (viVoice != null) {
            val res = runCatching { engine.setVoice(viVoice) }.getOrDefault(TextToSpeech.ERROR)
            if (res == TextToSpeech.SUCCESS) return true
        }
        return false
    }

    private fun flushPendingAsFailed() {
        val pending = pendingSpeech
        pendingSpeech = null
        pending?.onComplete?.invoke()
    }

    /**
     * Speaks [text] aloud after formatting numbers/math operators into Vietnamese words.
     * Queues the latest request if TTS is still initializing on startup.
     */
    fun speak(
        text: String,
        enabled: Boolean,
        queueMode: Int = TextToSpeech.QUEUE_FLUSH,
        onComplete: (() -> Unit)? = null,
    ): Boolean {
        val cleanDisplay = text.trim()
        if (!enabled || cleanDisplay.isEmpty()) {
            onComplete?.invoke()
            return false
        }
        if (!ttsInitialized) {
            pendingSpeech = PendingSpeech(cleanDisplay, queueMode, onComplete)
            return true
        }
        if (!ttsReady) {
            onComplete?.invoke()
            return false
        }
        val spoken = VietnameseSpeechFormatter.formatForSpeech(cleanDisplay)
        val utteranceId = "toan1_${System.nanoTime()}"
        if (queueMode == TextToSpeech.QUEUE_FLUSH) {
            completionCallbacks.clear()
        }
        if (onComplete != null) {
            completionCallbacks[utteranceId] = onComplete
        }
        _isSpeaking.value = true
        val res = runCatching {
            tts?.speak(spoken, queueMode, null, utteranceId) ?: TextToSpeech.ERROR
        }.getOrDefault(TextToSpeech.ERROR)
        if (res != TextToSpeech.SUCCESS) {
            completionCallbacks.remove(utteranceId)
            _isSpeaking.value = false
            onComplete?.invoke()
            return false
        }
        return true
    }

    fun stopSpeaking() {
        pendingSpeech = null
        completionCallbacks.clear()
        _isSpeaking.value = false
        runCatching { tts?.stop() }
    }

    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 130) }
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_NACK, 150) }
    }

    fun playDiamond(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180) }
    }

    fun playCheckoutBeep(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 110) }
    }

    fun release() {
        pendingSpeech = null
        completionCallbacks.clear()
        _isSpeaking.value = false
        runCatching {
            tts?.stop()
            tts?.shutdown()
            toneGen?.release()
        }
    }
}

package com.example.ml

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.domain.model.SupportedLanguage
import com.example.domain.model.TtsAvailability
import com.example.domain.model.TtsLanguageStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Manages Android's on-device TextToSpeech engine for Telugu (te-IN),
 * Hindi (hi-IN), and English (en-IN) playback with adjustable clarity speed
 * and real voice-pack availability detection.
 */
class TextToSpeechManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _engineReady = MutableStateFlow(false)
    val engineReady: StateFlow<Boolean> = _engineReady.asStateFlow()

    private val _languageStatuses = MutableStateFlow(
        SupportedLanguage.entries.map { TtsLanguageStatus(it, TtsAvailability.CHECKING) }
    )
    val languageStatuses: StateFlow<List<TtsLanguageStatus>> = _languageStatuses.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            _engineReady.value = false
            _languageStatuses.value = SupportedLanguage.entries.map {
                TtsLanguageStatus(it, TtsAvailability.ENGINE_ERROR)
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            _engineReady.value = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
            refreshLanguageAvailability()
        } else {
            isInitialized = false
            _engineReady.value = false
            _languageStatuses.value = SupportedLanguage.entries.map {
                TtsLanguageStatus(it, TtsAvailability.ENGINE_ERROR)
            }
        }
    }

    fun refreshLanguageAvailability() {
        val engine = tts
        if (!isInitialized || engine == null) return

        val updated = SupportedLanguage.entries.map { language ->
            val result = try {
                engine.isLanguageAvailable(language.ttsLocale)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            val availability = when (result) {
                TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE,
                TextToSpeech.LANG_COUNTRY_AVAILABLE,
                TextToSpeech.LANG_AVAILABLE -> TtsAvailability.AVAILABLE
                TextToSpeech.LANG_MISSING_DATA -> TtsAvailability.MISSING_VOICE_DATA
                else -> TtsAvailability.NOT_SUPPORTED
            }
            TtsLanguageStatus(language, availability)
        }
        _languageStatuses.value = updated
    }

    fun speak(
        text: String,
        language: SupportedLanguage,
        speechRate: Float = 0.78f,
        onVoiceMissing: (() -> Unit)? = null,
    ): Boolean {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return false

        val engine = tts ?: return false
        if (!isInitialized) return false

        stop()

        val result = engine.setLanguage(language.ttsLocale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            _languageStatuses.update { list ->
                list.map {
                    if (it.language == language) {
                        it.copy(
                            availability = if (result == TextToSpeech.LANG_MISSING_DATA) {
                                TtsAvailability.MISSING_VOICE_DATA
                            } else {
                                TtsAvailability.NOT_SUPPORTED
                            }
                        )
                    } else {
                        it
                    }
                }
            }
            onVoiceMissing?.invoke()
            return false
        }

        engine.setSpeechRate(speechRate.coerceIn(0.55f, 1.35f))
        engine.setPitch(1.0f)

        // Chunk very long labels safely under Android TTS max utterance length (~3500 chars)
        val chunks = cleaned.chunked(2400)
        chunks.forEachIndexed { index, chunk ->
            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = UUID.randomUUID().toString()
            engine.speak(chunk, queueMode, null, utteranceId)
        }
        _isSpeaking.value = true
        return true
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun createInstallVoiceDataIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

    fun createTtsSettingsIntent(): Intent =
        Intent("com.android.settings.TTS_SETTINGS").apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

    fun openVoiceInstaller() {
        val installIntent = createInstallVoiceDataIntent()
        try {
            context.startActivity(installIntent)
        } catch (_: Exception) {
            runCatching { context.startActivity(createTtsSettingsIntent()) }
        }
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        isInitialized = false
        _engineReady.value = false
    }
}

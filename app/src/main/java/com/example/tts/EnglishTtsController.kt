package com.example.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isUnavailable: Boolean = false,
    val activeUtteranceId: String? = null
)

class EnglishTtsController(context: Context) {
    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var pendingText: String? = null
    private var pendingRate: Float = 1.0f
    private var pendingId: String? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val result = engine.setLanguage(Locale.US)
                val available = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                if (available) {
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _state.value = _state.value.copy(activeUtteranceId = utteranceId)
                        }

                        override fun onDone(utteranceId: String?) {
                            if (_state.value.activeUtteranceId == utteranceId) {
                                _state.value = _state.value.copy(activeUtteranceId = null)
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (_state.value.activeUtteranceId == utteranceId) {
                                _state.value = _state.value.copy(activeUtteranceId = null)
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (_state.value.activeUtteranceId == utteranceId) {
                                _state.value = _state.value.copy(activeUtteranceId = null)
                            }
                        }
                    })
                    _state.value = _state.value.copy(isReady = true, isUnavailable = false)
                    val queued = pendingText
                    val queuedId = pendingId
                    if (queued != null && queuedId != null) {
                        speakInternal(queued, pendingRate, queuedId)
                        pendingText = null
                        pendingId = null
                    }
                } else {
                    _state.value = _state.value.copy(isReady = false, isUnavailable = true)
                }
            } else {
                _state.value = _state.value.copy(isReady = false, isUnavailable = true)
            }
        }
    }

    /**
     * Speaks English text at normal (1.0f) or slow (0.72f) speed.
     * Returns false when TTS engine reported English voice data unavailable.
     */
    fun speak(text: String, slow: Boolean = false, utteranceId: String = text.hashCode().toString()): Boolean {
        val current = _state.value
        if (current.isUnavailable) return false
        val rate = if (slow) 0.72f else 1.0f
        if (!current.isReady) {
            pendingText = text
            pendingRate = rate
            pendingId = utteranceId
            return true
        }
        speakInternal(text, rate, utteranceId)
        return true
    }

    private fun speakInternal(text: String, rate: Float, utteranceId: String) {
        val engine = tts ?: return
        val clean = text.replace("\n", " ").trim()
        if (clean.isEmpty()) return
        if (_state.value.activeUtteranceId == utteranceId) {
            stop()
            return
        }
        engine.stop()
        engine.setSpeechRate(rate)
        _state.value = _state.value.copy(activeUtteranceId = utteranceId)
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(activeUtteranceId = null)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

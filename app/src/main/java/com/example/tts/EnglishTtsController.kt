package com.example.tts

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isInitializing: Boolean = false,
    val isUnavailable: Boolean = false,
    val activeUtteranceId: String? = null,
    val resolvedEngine: String? = null,
    val resolvedLanguage: String? = null
)

/**
 * Hardened Android TextToSpeech controller tailored for Android 11+ and OEM ROMs (OPPO ColorOS, MIUI, etc.).
 * - Supports multi-level English locale fallback (US -> UK -> ENGLISH -> installed English Voice).
 * - Cleans IPA phonetic annotations (/.../), arrows, and line breaks before speaking.
 * - Never permanently locks out on transient initialization failure; re-attempts cleanly on user tap.
 */
class EnglishTtsController(private val context: Context) {
    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var pendingText: String? = null
    private var pendingRate: Float = 1.0f
    private var pendingId: String? = null
    private var triedFallbackEngine = false
    private var onUnavailableCallback: (() -> Unit)? = null

    init {
        initEngine(preferredEnginePackage = null)
    }

    fun setOnUnavailableListener(listener: (() -> Unit)?) {
        onUnavailableCallback = listener
    }

    private fun initEngine(preferredEnginePackage: String?) {
        _state.value = _state.value.copy(isInitializing = true, isUnavailable = false)
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null

        val listener = TextToSpeech.OnInitListener { status ->
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val matchedLocale = resolveBestEnglishLocale(engine)
                attachUtteranceListener(engine)
                if (matchedLocale != null) {
                    _state.value = _state.value.copy(
                        isReady = true,
                        isInitializing = false,
                        isUnavailable = false,
                        resolvedEngine = engine.defaultEngine,
                        resolvedLanguage = matchedLocale
                    )
                    flushPendingSpeak()
                } else if (!triedFallbackEngine) {
                    // Some OEM default TTS engines (e.g. ColorOS/Chinese voices) don't report English;
                    // try any secondary installed TTS engine automatically (e.g. Google Speech Services).
                    val fallback = findAlternateEngine(engine)
                    if (fallback != null) {
                        triedFallbackEngine = true
                        initEngine(fallback)
                    } else {
                        // Last resort: proceed with engine default voice so user still hears output if supported
                        _state.value = _state.value.copy(
                            isReady = true,
                            isInitializing = false,
                            isUnavailable = false,
                            resolvedEngine = engine.defaultEngine,
                            resolvedLanguage = engine.voice?.locale?.toLanguageTag() ?: "default"
                        )
                        flushPendingSpeak()
                    }
                } else {
                    markUnavailableAndNotify()
                }
            } else if (!triedFallbackEngine) {
                triedFallbackEngine = true
                val candidate = findKnownEnglishEnginePackage()
                if (candidate != null && candidate != preferredEnginePackage) {
                    initEngine(candidate)
                } else {
                    markUnavailableAndNotify()
                }
            } else {
                markUnavailableAndNotify()
            }
        }

        tts = try {
            if (preferredEnginePackage != null) {
                TextToSpeech(appContext, listener, preferredEnginePackage)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (_: Exception) {
            markUnavailableAndNotify()
            null
        }
    }

    private fun resolveBestEnglishLocale(engine: TextToSpeech): String? {
        val candidates = listOf(
            Locale.US,
            Locale.UK,
            Locale.ENGLISH,
            Locale.CANADA,
            Locale("en", "AU")
        )
        for (locale in candidates) {
            val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res == TextToSpeech.LANG_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
            ) {
                // Also prefer a local English voice when available for instant playback
                runCatching {
                    val enVoice = engine.voices
                        ?.firstOrNull { it.locale.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired }
                        ?: engine.voices?.firstOrNull { it.locale.language.equals("en", ignoreCase = true) }
                    if (enVoice != null && res != TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE) {
                        engine.voice = enVoice
                    }
                }
                return locale.toLanguageTag()
            }
        }

        // Check voices list directly (some ColorOS/OPPO engines return LANG_NOT_SUPPORTED from setLanguage
        // even when a valid English Voice is present in engine.voices).
        val voice = runCatching {
            engine.voices
                ?.firstOrNull { it.locale.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired }
                ?: engine.voices?.firstOrNull { it.locale.language.equals("en", ignoreCase = true) }
        }.getOrNull()
        if (voice != null) {
            val applied = runCatching { engine.voice = voice; true }.getOrDefault(false)
            if (applied) {
                return voice.locale.toLanguageTag()
            }
        }
        return null
    }

    private fun findAlternateEngine(engine: TextToSpeech): String? {
        val current = engine.defaultEngine
        val engines = runCatching { engine.engines }.getOrNull().orEmpty()
        val preferredOrder = listOf(
            "com.google.android.tts",
            "com.samsung.SMT",
            "com.iflytek.speechsuite",
            "com.heytap.speechassist"
        )
        for (pkg in preferredOrder) {
            if (pkg != current && engines.any { it.name == pkg }) return pkg
        }
        return engines.firstOrNull { it.name != current }?.name
    }

    private fun findKnownEnglishEnginePackage(): String? {
        val pm = appContext.packageManager
        val known = listOf(
            "com.google.android.tts",
            "com.samsung.SMT",
            "com.iflytek.speechsuite"
        )
        return known.firstOrNull { pkg ->
            runCatching {
                pm.getPackageInfo(pkg, 0)
                true
            }.getOrDefault(false)
        }
    }

    private fun attachUtteranceListener(engine: TextToSpeech) {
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
    }

    private fun flushPendingSpeak() {
        val text = pendingText ?: return
        val id = pendingId ?: return
        val rate = pendingRate
        pendingText = null
        pendingId = null
        speakInternal(text, rate, id)
    }

    private fun markUnavailableAndNotify() {
        pendingText = null
        pendingId = null
        _state.value = _state.value.copy(
            isReady = false,
            isInitializing = false,
            isUnavailable = true,
            activeUtteranceId = null
        )
        onUnavailableCallback?.invoke()
    }

    /**
     * Speaks English text at normal (1.0f) or slow (0.72f) speed.
     * Returns true if queued/speaking, false only if immediate invocation failed.
     */
    fun speak(
        text: String,
        slow: Boolean = false,
        utteranceId: String = text.hashCode().toString()
    ): Boolean {
        val cleaned = cleanTextForSpeech(text)
        if (cleaned.isEmpty()) return true
        val rate = if (slow) 0.72f else 1.0f

        val current = _state.value
        if (current.isUnavailable) {
            // Always allow retrying cleanly instead of permanently locking out the user
            triedFallbackEngine = false
            pendingText = cleaned
            pendingRate = rate
            pendingId = utteranceId
            initEngine(null)
            return true
        }
        if (!current.isReady) {
            pendingText = cleaned
            pendingRate = rate
            pendingId = utteranceId
            return true
        }
        return speakInternal(cleaned, rate, utteranceId)
    }

    private fun speakInternal(cleaned: String, rate: Float, utteranceId: String): Boolean {
        val engine = tts ?: return false
        if (_state.value.activeUtteranceId == utteranceId) {
            stop()
            return true
        }
        engine.stop()
        engine.setSpeechRate(rate)
        _state.value = _state.value.copy(activeUtteranceId = utteranceId)
        val result = runCatching {
            engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)
        if (result == TextToSpeech.ERROR) {
            // Retry initialization once cleanly
            _state.value = _state.value.copy(activeUtteranceId = null)
            pendingText = cleaned
            pendingRate = rate
            pendingId = utteranceId
            initEngine(null)
            return true
        }
        return true
    }

    fun stop() {
        runCatching { tts?.stop() }
        _state.value = _state.value.copy(activeUtteranceId = null)
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        /**
         * Strips IPA phonetic transcriptions (/pɪkɪtʌp/), arrow symbols (→), and newlines
         * so TTS reads natural English sentences instead of pronunciation symbols.
         */
        fun cleanTextForSpeech(raw: String): String {
            return raw
                .substringBefore("→")
                .substringBefore("->")
                .replace(Regex("/[^/]+/"), " ")
                .replace(Regex("\\[[^\\]]*]"), " ")
                .replace("\n", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun openTtsSettings(context: Context) {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (!launched) {
                runCatching {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                }
            }
        }
    }
}

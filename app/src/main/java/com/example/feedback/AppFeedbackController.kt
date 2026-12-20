package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

internal data class ToneSegment(
    val frequencyHz: Double,
    val durationMs: Int,
    val gapAfterMs: Int = 0,
    val harmonicMix: Double = 0.22,
    val gain: Double = 0.58
)

enum class FeedbackCue(
    val vibrationTimings: LongArray,
    val vibrationAmplitudes: IntArray
) {
    /** Entering a course collection or unit lesson: crisp short snap + warm medium hold. */
    ENTER_COURSE(
        vibrationTimings = longArrayOf(0L, 26L, 38L, 76L),
        vibrationAmplitudes = intArrayOf(0, 170, 0, 230)
    ),

    /** Advancing to the next step/question: short double tactile tap. */
    NEXT_QUESTION(
        vibrationTimings = longArrayOf(0L, 20L, 28L, 36L),
        vibrationAmplitudes = intArrayOf(0, 155, 0, 200)
    ),

    /** Normal unit study completion: short-short-long rising celebration. */
    LESSON_COMPLETE(
        vibrationTimings = longArrayOf(0L, 32L, 36L, 48L, 42L, 165L),
        vibrationAmplitudes = intArrayOf(0, 180, 0, 215, 0, 255)
    ),

    /** Mid-lesson exit confirmation prompt: long hold + short trailing warning tap. */
    EXIT_PROMPT(
        vibrationTimings = longArrayOf(0L, 115L, 46L, 30L),
        vibrationAmplitudes = intArrayOf(0, 210, 0, 145)
    ),

    /** Review passed (error rate <= 40%): triumphant short-short-medium-long pulse. */
    REVIEW_PASS(
        vibrationTimings = longArrayOf(0L, 32L, 30L, 46L, 34L, 72L, 42L, 190L),
        vibrationAmplitudes = intArrayOf(0, 175, 0, 205, 0, 235, 0, 255)
    ),

    /** Review failed (error rate > 40%): heavy double-long rejection + short tail. */
    REVIEW_FAIL(
        vibrationTimings = longArrayOf(0L, 185L, 60L, 225L, 45L, 35L),
        vibrationAmplitudes = intArrayOf(0, 235, 0, 255, 0, 155)
    )
}

internal object FeedbackToneSynth {
    const val SAMPLE_RATE = 44_100

    fun segmentsFor(cue: FeedbackCue): List<ToneSegment> = when (cue) {
        FeedbackCue.ENTER_COURSE -> listOf(
            ToneSegment(frequencyHz = 523.25, durationMs = 68, gapAfterMs = 12, harmonicMix = 0.20, gain = 0.50),
            ToneSegment(frequencyHz = 783.99, durationMs = 135, gapAfterMs = 0, harmonicMix = 0.26, gain = 0.58)
        )

        FeedbackCue.NEXT_QUESTION -> listOf(
            ToneSegment(frequencyHz = 659.25, durationMs = 52, gapAfterMs = 10, harmonicMix = 0.22, gain = 0.45),
            ToneSegment(frequencyHz = 880.00, durationMs = 66, gapAfterMs = 0, harmonicMix = 0.18, gain = 0.48)
        )

        FeedbackCue.LESSON_COMPLETE -> listOf(
            ToneSegment(frequencyHz = 523.25, durationMs = 75, gapAfterMs = 10, harmonicMix = 0.24, gain = 0.50),
            ToneSegment(frequencyHz = 659.25, durationMs = 75, gapAfterMs = 10, harmonicMix = 0.24, gain = 0.54),
            ToneSegment(frequencyHz = 783.99, durationMs = 85, gapAfterMs = 10, harmonicMix = 0.26, gain = 0.58),
            ToneSegment(frequencyHz = 1046.50, durationMs = 210, gapAfterMs = 0, harmonicMix = 0.30, gain = 0.62)
        )

        FeedbackCue.EXIT_PROMPT -> listOf(
            ToneSegment(frequencyHz = 440.00, durationMs = 85, gapAfterMs = 18, harmonicMix = 0.18, gain = 0.46),
            ToneSegment(frequencyHz = 329.63, durationMs = 145, gapAfterMs = 0, harmonicMix = 0.15, gain = 0.50)
        )

        FeedbackCue.REVIEW_PASS -> listOf(
            ToneSegment(frequencyHz = 587.33, durationMs = 72, gapAfterMs = 10, harmonicMix = 0.24, gain = 0.50),
            ToneSegment(frequencyHz = 739.99, durationMs = 72, gapAfterMs = 10, harmonicMix = 0.25, gain = 0.54),
            ToneSegment(frequencyHz = 880.00, durationMs = 85, gapAfterMs = 12, harmonicMix = 0.28, gain = 0.58),
            ToneSegment(frequencyHz = 1174.66, durationMs = 240, gapAfterMs = 0, harmonicMix = 0.32, gain = 0.64)
        )

        FeedbackCue.REVIEW_FAIL -> listOf(
            ToneSegment(frequencyHz = 349.23, durationMs = 115, gapAfterMs = 22, harmonicMix = 0.28, gain = 0.55),
            ToneSegment(frequencyHz = 293.66, durationMs = 125, gapAfterMs = 22, harmonicMix = 0.30, gain = 0.58),
            ToneSegment(frequencyHz = 220.00, durationMs = 220, gapAfterMs = 0, harmonicMix = 0.34, gain = 0.62)
        )
    }

    fun synthesizePcm(cue: FeedbackCue): ShortArray {
        val segments = segmentsFor(cue)
        val totalMs = segments.sumOf { it.durationMs + it.gapAfterMs }.coerceAtLeast(20)
        val totalSamples = (SAMPLE_RATE * totalMs) / 1000
        val out = ShortArray(totalSamples)
        var cursor = 0

        for (seg in segments) {
            val toneSamples = (SAMPLE_RATE * seg.durationMs) / 1000
            val gapSamples = (SAMPLE_RATE * seg.gapAfterMs) / 1000
            val attackSamples = min((SAMPLE_RATE * 6) / 1000, toneSamples / 4).coerceAtLeast(1)

            for (i in 0 until toneSamples) {
                if (cursor + i >= out.size) break
                val t = i.toDouble() / SAMPLE_RATE.toDouble()
                val progress = i.toDouble() / toneSamples.toDouble()
                val attack = if (i < attackSamples) i.toDouble() / attackSamples.toDouble() else 1.0
                val decay = exp(-3.4 * progress)
                val envelope = attack * decay

                val fundamental = sin(2.0 * PI * seg.frequencyHz * t)
                val harmonic2 = sin(2.0 * PI * (seg.frequencyHz * 2.0) * t) * seg.harmonicMix
                val harmonic3 = sin(2.0 * PI * (seg.frequencyHz * 3.0) * t) * (seg.harmonicMix * 0.28)
                val mixed = (fundamental + harmonic2 + harmonic3) / (1.0 + seg.harmonicMix * 1.28)

                val sampleVal = (mixed * envelope * seg.gain * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                out[cursor + i] = sampleVal.toShort()
            }
            cursor += toneSamples + gapSamples
        }
        return out
    }
}

class AppFeedbackController(context: Context) {
    private val appContext = context.applicationContext
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val pcmCache = ConcurrentHashMap<FeedbackCue, ShortArray>()

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var released = false

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun play(cue: FeedbackCue) {
        if (released) return
        triggerVibration(cue)
        triggerSound(cue)
    }

    private fun triggerVibration(cue: FeedbackCue) {
        runCatching {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitudes = if (vib.hasAmplitudeControl()) {
                    cue.vibrationAmplitudes
                } else {
                    cue.vibrationAmplitudes.map { if (it == 0) 0 else VibrationEffect.DEFAULT_AMPLITUDE }.toIntArray()
                }
                vib.vibrate(VibrationEffect.createWaveform(cue.vibrationTimings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(cue.vibrationTimings, -1)
            }
        }
    }

    private fun triggerSound(cue: FeedbackCue) {
        if (released || executor.isShutdown) return
        executor.execute {
            runCatching {
                val samples = pcmCache.getOrPut(cue) { FeedbackToneSynth.synthesizePcm(cue) }
                if (samples.isEmpty()) return@runCatching

                val byteBufferSize = samples.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(FeedbackToneSynth.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteBufferSize)
                    .build()

                activeTrack?.let { prev ->
                    runCatching {
                        if (prev.playState == AudioTrack.PLAYSTATE_PLAYING) prev.stop()
                        prev.release()
                    }
                }
                activeTrack = track

                track.write(samples, 0, samples.size)
                track.play()

                val durationMs = (samples.size * 1000L) / FeedbackToneSynth.SAMPLE_RATE
                Thread.sleep(durationMs + 45L)
                if (activeTrack === track) {
                    activeTrack = null
                }
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        released = true
        runCatching {
            activeTrack?.let { track ->
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                track.release()
            }
            activeTrack = null
            executor.shutdownNow()
        }
    }
}

val LocalAppFeedback = staticCompositionLocalOf<AppFeedbackController?> { null }

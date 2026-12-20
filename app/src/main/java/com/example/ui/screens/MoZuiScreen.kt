package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.OpenAiSpeechClient
import com.example.ai.OpenAiSttResult
import com.example.ai.SmartRecognitionConfig
import com.example.ai.VoiceAudioRecorder
import com.example.data.CourseOverview
import com.example.data.UnitItem
import com.example.quiz.AnswerEvaluator
import com.example.tts.TtsUiState
import com.example.ui.components.HyperOsAmbientBackground
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.CardSubtleSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.parseAccentColor
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.launch

private data class MoZuiPromptItem(
    val unitTitle: String,
    val en: String,
    val zh: String,
    val accentHex: String
)

/**
 * 「磨嘴」oral listening & speaking practice screen.
 * Integrates TTS playback (OpenAI TTS or local TTS) and STT speech recognition
 * (OpenAI Audio Transcriptions or on-device SpeechRecognizer fallback).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoZuiScreen(
    activeCourse: CourseOverview?,
    units: List<UnitItem>,
    ttsState: TtsUiState,
    smartConfig: SmartRecognitionConfig,
    speechClient: OpenAiSpeechClient,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onOpenCourseLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowErrorBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prompts = remember(units) {
        val unlockedOrDone = units.filterIndexed { idx, _ ->
            idx == 0 || units.getOrNull(idx - 1)?.isCompleted == true
        }.ifEmpty { units }
        unlockedOrDone.flatMap { unit ->
            unit.sentences.map { sent ->
                MoZuiPromptItem(
                    unitTitle = unit.title,
                    en = sent.en,
                    zh = sent.zh,
                    accentHex = unit.accentHex
                )
            }
        }
    }

    var cursor by remember(activeCourse?.entity?.id, prompts.size) { mutableIntStateOf(0) }
    val safeIndex = if (prompts.isEmpty()) 0 else cursor.coerceIn(0, prompts.lastIndex)
    val current = prompts.getOrNull(safeIndex)

    val monetPrimary = MaterialTheme.colorScheme.primary
    val monetPrimarySoft = MaterialTheme.colorScheme.primaryContainer
    val rawAccent = remember(current?.accentHex, monetPrimary) {
        if (!current?.accentHex.isNullOrBlank()) parseAccentColor(current!!.accentHex) else monetPrimary
    }
    val accent by animateColorAsState(
        targetValue = rawAccent,
        animationSpec = tween(360),
        label = "mozui_accent"
    )

    var isRecording by remember { mutableStateOf(false) }
    var isTranscribing by remember { mutableStateOf(false) }
    var recognizedText by remember(safeIndex, activeCourse?.entity?.id) { mutableStateOf<String?>(null) }

    val audioRecorder = remember(context) { VoiceAudioRecorder(context) }
    var androidRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            audioRecorder.stopRecording(discard = true)
            runCatching { androidRecognizer?.destroy() }
            androidRecognizer = null
        }
    }

    fun startAndroidSpeechFallback() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onShowErrorBanner("请在设置中启用 OpenAI STT 或系统语音识别")
            return
        }
        runCatching { androidRecognizer?.destroy() }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        androidRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isRecording = true
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isRecording = false
            }
            override fun onError(error: Int) {
                isRecording = false
                onShowErrorBanner("未识别到清晰语音")
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                recognizedText = matches?.firstOrNull()?.trim()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        isRecording = true
        recognizer.startListening(intent)
    }

    fun toggleMicCapture() {
        if (isTranscribing) return
        if (isRecording) {
            if (smartConfig.isSttConfigured) {
                isRecording = false
                val file = audioRecorder.stopRecording(discard = false)
                if (file == null) {
                    onShowErrorBanner("录音失败")
                    return
                }
                isTranscribing = true
                scope.launch {
                    val res = speechClient.transcribeAudio(smartConfig, file, language = "en")
                    runCatching { file.delete() }
                    isTranscribing = false
                    when (res) {
                        is OpenAiSttResult.Success -> recognizedText = res.text
                        is OpenAiSttResult.Error -> onShowErrorBanner(res.message)
                    }
                }
            } else {
                isRecording = false
                runCatching { androidRecognizer?.stopListening() }
            }
            return
        }

        if (smartConfig.isSttConfigured) {
            val started = audioRecorder.startRecording()
            if (started != null) {
                recognizedText = null
                isRecording = true
            } else {
                onShowErrorBanner("无法启动麦克风录音")
            }
        } else {
            recognizedText = null
            startAndroidSpeechFallback()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            toggleMicCapture()
        } else {
            onShowErrorBanner("需要麦克风权限")
        }
    }

    val onMicTap: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            toggleMicCapture()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val layerBackdrop = rememberLayerBackdrop()

    Box(modifier = modifier.fillMaxSize()) {
        HyperOsAmbientBackground(
            accentColor = accent,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(layerBackdrop)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FloatingCircleButton(
                        onClick = onOpenCourseLibrary,
                        contentDescription = "课程库",
                        testTag = "mozui_library_button",
                        backdrop = layerBackdrop
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.LibraryBooks,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Text(
                        text = "磨嘴",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (prompts.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardWhite,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = "${safeIndex + 1} / ${prompts.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            if (current == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(38.dp),
                        color = CardWhite,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(monetPrimarySoft)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = monetPrimary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = "暂无可练习句型",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                            Button(
                                onClick = onOpenCourseLibrary,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = monetPrimary),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("选择课程", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(38.dp),
                        color = CardWhite,
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accent.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = current.unitTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = current.en,
                                fontFamily = EditorialSerifFamily,
                                fontSize = 27.sp,
                                lineHeight = 38.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )

                            if (current.zh.isNotBlank()) {
                                Text(
                                    text = current.zh,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkSecondary
                                )
                            }

                            HorizontalDivider(color = HairlineDivider)

                            val normalId = "mozui_n_$safeIndex"
                            val slowId = "mozui_s_$safeIndex"
                            val speakingNormal = ttsState.activeUtteranceId == normalId
                            val speakingSlow = ttsState.activeUtteranceId == slowId

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { onSpeak(current.en, false, normalId) },
                                    shape = RoundedCornerShape(50),
                                    color = if (speakingNormal) accent else accent.copy(alpha = 0.12f),
                                    modifier = Modifier.height(48.dp).testTag("mozui_speak_normal")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (speakingNormal) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "朗读",
                                            tint = if (speakingNormal) Color.White else accent,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = if (speakingNormal) "停止" else "朗读",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (speakingNormal) Color.White else accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { onSpeak(current.en, true, slowId) },
                                    shape = RoundedCornerShape(50),
                                    color = if (speakingSlow) accent else accent.copy(alpha = 0.12f),
                                    modifier = Modifier.height(48.dp).testTag("mozui_speak_slow")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (speakingSlow) Icons.Rounded.Stop else Icons.Rounded.SlowMotionVideo,
                                            contentDescription = "慢速",
                                            tint = if (speakingSlow) Color.White else accent,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = if (speakingSlow) "停止" else "0.7×",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (speakingSlow) Color.White else accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Speech recognition result card
                    if (recognizedText != null) {
                        val targetTokens = remember(current.en) {
                            AnswerEvaluator.normalizeAnswer(current.en)
                                .split(' ')
                                .filter { it.isNotEmpty() }
                        }
                        val spokenSet = remember(recognizedText) {
                            AnswerEvaluator.normalizeAnswer(recognizedText.orEmpty())
                                .split(' ')
                                .filter { it.isNotEmpty() }
                                .toSet()
                        }
                        val hitCount = targetTokens.count { it in spokenSet }
                        val allMatched = targetTokens.isNotEmpty() && hitCount == targetTokens.size

                        Surface(
                            shape = RoundedCornerShape(32.dp),
                            color = if (allMatched) SuccessGreenSoft else CardWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (allMatched) SuccessGreen else accent.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mozui_stt_result")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = recognizedText.orEmpty(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$hitCount/${targetTokens.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (allMatched) SuccessGreen else accent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    targetTokens.forEach { word ->
                                        val ok = word in spokenSet
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (ok) SuccessGreenSoft else ErrorRedSoft)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (ok) SuccessGreen else ErrorRed,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bottom control row: Prev | Mic | Next
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FloatingCircleButton(
                            onClick = {
                                if (safeIndex > 0) cursor = safeIndex - 1
                            },
                            contentDescription = "上一句",
                            testTag = "mozui_prev_button",
                            backdrop = layerBackdrop
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = if (safeIndex > 0) InkPrimary else InkTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Surface(
                            onClick = onMicTap,
                            shape = RoundedCornerShape(50),
                            color = if (isRecording) ErrorRed else accent,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .height(64.dp)
                                .widthIn(min = 148.dp)
                                .testTag("mozui_mic_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 26.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                if (isTranscribing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = "跟读识别",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        isTranscribing -> "识别中"
                                        isRecording -> "停止"
                                        else -> "跟读"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        FloatingCircleButton(
                            onClick = {
                                if (safeIndex < prompts.lastIndex) cursor = safeIndex + 1
                            },
                            contentDescription = "下一句",
                            testTag = "mozui_next_button",
                            backdrop = layerBackdrop
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (safeIndex < prompts.lastIndex) InkPrimary else InkTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (!smartConfig.isSttConfigured) {
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(50),
                            color = CardSubtleSurface,
                            border = BorderStroke(1.dp, HairlineDivider),
                            modifier = Modifier.testTag("mozui_stt_settings_pill")
                        ) {
                            Text(
                                text = "智能识别",
                                style = MaterialTheme.typography.labelLarge,
                                color = monetPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

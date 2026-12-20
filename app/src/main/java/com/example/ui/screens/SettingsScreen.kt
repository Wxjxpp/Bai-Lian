package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SettingsVoice
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ai.SmartRecognitionConfig
import com.example.ui.components.SolidLiquidSurface
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.CardSubtleSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.GeminiIndigo
import com.example.ui.theme.GeminiVioletSoft
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

/**
 * Full-page Settings screen integrating unified OpenAI-format Smart Recognition
 * (AI Judge, STT Speech-to-Text, TTS Text-to-Speech), system TTS, and course library access.
 */
@Composable
fun SettingsScreen(
    initialConfig: SmartRecognitionConfig,
    isTestingAi: Boolean,
    aiTestFeedback: Pair<Boolean, String>?,
    onBack: () -> Unit,
    onSaveSmartConfig: (SmartRecognitionConfig) -> Unit,
    onTestAiConnection: (SmartRecognitionConfig) -> Unit,
    onTestTts: (SmartRecognitionConfig) -> Unit,
    onOpenSystemTtsSettings: () -> Unit,
    onOpenCourseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var baseUrl by remember(initialConfig) { mutableStateOf(initialConfig.baseUrl) }
    var apiKey by remember(initialConfig) { mutableStateOf(initialConfig.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    var judgeEnabled by remember(initialConfig) { mutableStateOf(initialConfig.judgeEnabled) }
    var judgeModel by remember(initialConfig) { mutableStateOf(initialConfig.judgeModel) }
    var judgeBaseUrl by remember(initialConfig) { mutableStateOf(initialConfig.judgeBaseUrl) }
    var judgeApiKey by remember(initialConfig) { mutableStateOf(initialConfig.judgeApiKey) }

    var sttEnabled by remember(initialConfig) { mutableStateOf(initialConfig.sttEnabled) }
    var sttModel by remember(initialConfig) { mutableStateOf(initialConfig.sttModel) }
    var sttBaseUrl by remember(initialConfig) { mutableStateOf(initialConfig.sttBaseUrl) }
    var sttApiKey by remember(initialConfig) { mutableStateOf(initialConfig.sttApiKey) }

    var ttsEnabled by remember(initialConfig) { mutableStateOf(initialConfig.ttsEnabled) }
    var ttsModel by remember(initialConfig) { mutableStateOf(initialConfig.ttsModel) }
    var ttsVoice by remember(initialConfig) { mutableStateOf(initialConfig.ttsVoice) }
    var ttsBaseUrl by remember(initialConfig) { mutableStateOf(initialConfig.ttsBaseUrl) }
    var ttsApiKey by remember(initialConfig) { mutableStateOf(initialConfig.ttsApiKey) }

    var showOverridesJudge by remember { mutableStateOf(initialConfig.judgeBaseUrl.isNotBlank() || initialConfig.judgeApiKey.isNotBlank()) }
    var showOverridesStt by remember { mutableStateOf(initialConfig.sttBaseUrl.isNotBlank() || initialConfig.sttApiKey.isNotBlank()) }
    var showOverridesTts by remember { mutableStateOf(initialConfig.ttsBaseUrl.isNotBlank() || initialConfig.ttsApiKey.isNotBlank()) }

    val draft = SmartRecognitionConfig(
        baseUrl = baseUrl.trim(),
        apiKey = apiKey.trim(),
        judgeEnabled = judgeEnabled,
        judgeModel = judgeModel.trim(),
        judgeBaseUrl = judgeBaseUrl.trim(),
        judgeApiKey = judgeApiKey.trim(),
        sttEnabled = sttEnabled,
        sttModel = sttModel.trim(),
        sttBaseUrl = sttBaseUrl.trim(),
        sttApiKey = sttApiKey.trim(),
        ttsEnabled = ttsEnabled,
        ttsModel = ttsModel.trim(),
        ttsVoice = ttsVoice.trim(),
        ttsBaseUrl = ttsBaseUrl.trim(),
        ttsApiKey = ttsApiKey.trim()
    )

    val monetPrimary = MaterialTheme.colorScheme.primary
    val monetPrimarySoft = MaterialTheme.colorScheme.primaryContainer
    val monetBackground = MaterialTheme.colorScheme.background

    Surface(
        color = monetBackground,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                FloatingCircleButton(
                    onClick = onBack,
                    contentDescription = "返回",
                    testTag = "settings_back_button",
                    surfaceColor = CardWhite
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "设置",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp)
                )
                Button(
                    onClick = { onSaveSmartConfig(draft) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = monetPrimary),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_save_smart_button")
                ) {
                    Text("保存", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Unified Smart Recognition module (OpenAI format)
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "智能识别",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(monetPrimarySoft)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "OpenAI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = monetPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Shared Base URL & API Key
                        SettingsField(
                            value = baseUrl,
                            onValueChange = { baseUrl = it },
                            label = "Base URL",
                            placeholder = "https://api.openai.com/v1",
                            testTag = "smart_base_url_input"
                        )
                        SettingsField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = "API Key",
                            placeholder = "sk-...",
                            isSecret = true,
                            showSecret = showApiKey,
                            onToggleSecret = { showApiKey = !showApiKey },
                            testTag = "smart_api_key_input"
                        )

                        HorizontalDivider(color = HairlineDivider)

                        // 1. AI Judge
                        SmartCapabilityBlock(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "AI 判题",
                            checked = judgeEnabled,
                            onCheckedChange = { judgeEnabled = it },
                            switchTag = "smart_judge_switch",
                            modelValue = judgeModel,
                            onModelChange = { judgeModel = it },
                            modelPlaceholder = "gpt-4o-mini",
                            modelTag = "smart_judge_model_input",
                            showOverrides = showOverridesJudge,
                            onToggleOverrides = { showOverridesJudge = !showOverridesJudge },
                            overrideBaseUrl = judgeBaseUrl,
                            onOverrideBaseUrlChange = { judgeBaseUrl = it },
                            overrideApiKey = judgeApiKey,
                            onOverrideApiKeyChange = { judgeApiKey = it }
                        )

                        HorizontalDivider(color = HairlineDivider)

                        // 2. STT Speech-to-Text
                        SmartCapabilityBlock(
                            icon = Icons.Rounded.GraphicEq,
                            title = "STT 语音识别",
                            checked = sttEnabled,
                            onCheckedChange = { sttEnabled = it },
                            switchTag = "smart_stt_switch",
                            modelValue = sttModel,
                            onModelChange = { sttModel = it },
                            modelPlaceholder = "whisper-1",
                            modelTag = "smart_stt_model_input",
                            showOverrides = showOverridesStt,
                            onToggleOverrides = { showOverridesStt = !showOverridesStt },
                            overrideBaseUrl = sttBaseUrl,
                            onOverrideBaseUrlChange = { sttBaseUrl = it },
                            overrideApiKey = sttApiKey,
                            onOverrideApiKeyChange = { sttApiKey = it }
                        )

                        HorizontalDivider(color = HairlineDivider)

                        // 3. TTS Text-to-Speech
                        SmartCapabilityBlock(
                            icon = Icons.Rounded.RecordVoiceOver,
                            title = "TTS 语音合成",
                            checked = ttsEnabled,
                            onCheckedChange = { ttsEnabled = it },
                            switchTag = "smart_tts_switch",
                            modelValue = ttsModel,
                            onModelChange = { ttsModel = it },
                            modelPlaceholder = "tts-1",
                            modelTag = "smart_tts_model_input",
                            showOverrides = showOverridesTts,
                            onToggleOverrides = { showOverridesTts = !showOverridesTts },
                            overrideBaseUrl = ttsBaseUrl,
                            onOverrideBaseUrlChange = { ttsBaseUrl = it },
                            overrideApiKey = ttsApiKey,
                            onOverrideApiKeyChange = { ttsApiKey = it },
                            extraContent = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SmartRecognitionConfig.AVAILABLE_VOICES.forEach { voice ->
                                        val selected = ttsVoice == voice
                                        Surface(
                                            onClick = { ttsVoice = voice },
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) monetPrimary else CardSubtleSurface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) monetPrimary else HairlineDivider
                                            )
                                        ) {
                                            Text(
                                                text = voice,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) Color.White else InkSecondary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        )

                        if (aiTestFeedback != null) {
                            val (ok, msg) = aiTestFeedback
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (ok) SuccessGreenSoft else ErrorRedSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ok) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onTestAiConnection(draft) },
                                enabled = !isTestingAi,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, HairlineDivider),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("smart_test_connection_button")
                            ) {
                                if (isTestingAi) {
                                    CircularProgressIndicator(
                                        color = monetPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text("测试判题", color = InkPrimary)
                                }
                            }
                            OutlinedButton(
                                onClick = { onTestTts(draft) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, HairlineDivider),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("smart_test_tts_button")
                            ) {
                                Text("试听 TTS", color = InkPrimary)
                            }
                        }
                    }
                }

                // System Speech & Library
                SettingsLinkCard(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "本地英语朗读测试",
                    onClick = { onTestTts(draft.copy(ttsEnabled = false)) },
                    testTag = "settings_test_local_tts"
                )
                SettingsLinkCard(
                    icon = Icons.Rounded.SettingsVoice,
                    title = "系统 TTS 设置",
                    onClick = onOpenSystemTtsSettings,
                    testTag = "settings_system_tts"
                )
                SettingsLinkCard(
                    icon = Icons.AutoMirrored.Rounded.LibraryBooks,
                    title = "课程库",
                    onClick = onOpenCourseLibrary,
                    testTag = "settings_course_library"
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SmartCapabilityBlock(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String,
    modelValue: String,
    onModelChange: (String) -> Unit,
    modelPlaceholder: String,
    modelTag: String,
    showOverrides: Boolean,
    onToggleOverrides: () -> Unit,
    overrideBaseUrl: String,
    onOverrideBaseUrlChange: (String) -> Unit,
    overrideApiKey: String,
    onOverrideApiKeyChange: (String) -> Unit,
    extraContent: (@Composable () -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary else InkTertiary,
                modifier = Modifier.size(21.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onToggleOverrides) {
                Icon(
                    imageVector = if (showOverrides) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = "独立接口",
                    tint = InkSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag(switchTag)
            )
        }

        AnimatedVisibility(visible = checked || showOverrides) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsField(
                    value = modelValue,
                    onValueChange = onModelChange,
                    label = "Model",
                    placeholder = modelPlaceholder,
                    testTag = modelTag
                )
                extraContent?.invoke()
                if (showOverrides) {
                    SettingsField(
                        value = overrideBaseUrl,
                        onValueChange = onOverrideBaseUrlChange,
                        label = "独立 Base URL",
                        placeholder = "留空则复用上方配置",
                        testTag = "${modelTag}_override_url"
                    )
                    SettingsField(
                        value = overrideApiKey,
                        onValueChange = onOverrideApiKeyChange,
                        label = "独立 API Key",
                        placeholder = "留空则复用上方配置",
                        isSecret = true,
                        showSecret = false,
                        onToggleSecret = null,
                        testTag = "${modelTag}_override_key"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    testTag: String,
    isSecret: Boolean = false,
    showSecret: Boolean = true,
    onToggleSecret: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        visualTransformation = if (isSecret && !showSecret) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (isSecret && onToggleSecret != null) {
            {
                IconButton(onClick = onToggleSecret) {
                    Icon(
                        imageVector = if (showSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = InkSecondary
                    )
                }
            }
        } else {
            null
        },
        shape = RoundedCornerShape(22.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = HairlineDivider,
            focusedContainerColor = CardSubtleSurface,
            unfocusedContainerColor = CardSubtleSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun SettingsLinkCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String
) {
    SolidLiquidSurface(
        shape = RoundedCornerShape(28.dp),
        surfaceColor = CardWhite,
        shadowElevation = 3.dp,
        onClick = onClick,
        testTag = testTag,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = InkTertiary
            )
        }
    }
}

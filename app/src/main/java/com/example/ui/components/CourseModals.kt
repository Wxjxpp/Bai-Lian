package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiJudgeConfig
import com.example.data.CatalogCourseEntry
import com.example.data.CourseOverview
import com.example.data.CourseSource
import com.example.data.CourseTemplateAndSeed
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.ActionBlueSoft
import com.example.ui.theme.CardSubtleSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    aiConfig: AiJudgeConfig,
    onImportLocalJson: () -> Unit,
    onOpenCatalogPicker: () -> Unit,
    onOpenTemplate: () -> Unit,
    onOpenCourseLibrary: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onTestTts: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF3F4F6),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "设置与课程管理",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = "课程与社区",
                style = MaterialTheme.typography.labelSmall,
                color = InkTertiary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SolidSettingsRowCard(
                    icon = Icons.Default.CloudDownload,
                    title = "选择下载在线课程",
                    subtitle = "先拉取轻量目录，按需勾选下载，不后台消耗流量",
                    onClick = onOpenCatalogPicker,
                    testTag = "settings_open_catalog_picker"
                )
                SolidSettingsRowCard(
                    icon = Icons.Default.FileOpen,
                    title = "从本地导入 JSON / ZIP 课程",
                    subtitle = "支持单文件或压缩包，自动保留已有学习进度",
                    onClick = onImportLocalJson,
                    testTag = "settings_import_local"
                )
                SolidSettingsRowCard(
                    icon = Icons.Default.Code,
                    title = "查看 / 复制 JSON 模板",
                    subtitle = "用于制作或投稿自定义课程",
                    onClick = onOpenTemplate,
                    testTag = "settings_open_template"
                )
                SolidSettingsRowCard(
                    icon = Icons.Default.FolderOpen,
                    title = "管理已导入课程",
                    subtitle = "切换单元集、查看完成度或移除课程",
                    onClick = onOpenCourseLibrary,
                    testTag = "settings_manage_courses"
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "智能判题（可选）",
                style = MaterialTheme.typography.labelSmall,
                color = InkTertiary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            SolidSettingsRowCard(
                icon = Icons.Default.AutoAwesome,
                title = "AI 语义判题（OpenAI 格式）",
                subtitle = when {
                    aiConfig.isConfigured -> "已启用（${aiConfig.model}）"
                    aiConfig.enabled -> "已开启，待完善 Base URL 与密钥"
                    else -> "关闭，可自定义 Base URL 与模型"
                },
                onClick = onOpenAiSettings,
                testTag = "settings_ai_judge"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "语音朗读",
                style = MaterialTheme.typography.labelSmall,
                color = InkTertiary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SolidSettingsRowCard(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    title = "测试英语朗读发音",
                    subtitle = "播报示例英文句子，检查设备语音引擎",
                    onClick = onTestTts,
                    testTag = "settings_test_tts"
                )
                SolidSettingsRowCard(
                    icon = Icons.Default.SettingsVoice,
                    title = "系统文字转语音设置",
                    subtitle = "切换默认语音引擎",
                    onClick = onOpenTtsSettings,
                    testTag = "settings_system_tts"
                )
            }
        }
    }
}

@Composable
private fun SolidSettingsRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkTertiary
        )
    }
) {
    SolidLiquidSurface(
        shape = RoundedCornerShape(18.dp),
        surfaceColor = CardWhite,
        shadowElevation = 2.dp,
        onClick = onClick,
        testTag = testTag,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(ActionBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ActionBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }
            trailing()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogDownloadSheet(
    entries: List<CatalogCourseEntry>,
    installedCourseIds: Set<String>,
    selectedPaths: Set<String>,
    isLoading: Boolean,
    isDownloading: Boolean,
    progressText: String?,
    errorMessage: String?,
    onToggleSelect: (String) -> Unit,
    onToggleSelectAll: () -> Unit,
    onRefresh: () -> Unit,
    onDownloadSelected: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "选择下载在线课程",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "仅拉取课程目录，勾选后再下载课程文件",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading && !isDownloading,
                    modifier = Modifier.testTag("catalog_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "刷新目录",
                        tint = InkSecondary
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = ActionBlue, strokeWidth = 2.5.dp)
                            Text(
                                text = "正在获取课程目录",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
                !errorMessage.isNullOrBlank() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ErrorBanner(errorMessage)
                        OutlinedButton(
                            onClick = onRefresh,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("重试")
                        }
                    }
                }
                entries.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无可下载课程",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "共 ${entries.size} 套在线课程",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                        val allSelected = selectedPaths.size == entries.size
                        Text(
                            text = if (allSelected) "取消全选" else "全选",
                            style = MaterialTheme.typography.labelLarge,
                            color = ActionBlue,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isDownloading) { onToggleSelectAll() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("catalog_select_all_button")
                        )
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        items(entries, key = { it.path }) { entry ->
                            val isInstalled = entry.courseIdGuess in installedCourseIds
                            val isSelected = entry.path in selectedPaths
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) ActionBlueSoft.copy(alpha = 0.45f) else CardSubtleSurface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.4.dp else 1.dp,
                                    color = if (isSelected) ActionBlue else HairlineDivider
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isDownloading) { onToggleSelect(entry.path) }
                                    .testTag("catalog_item_${entry.courseIdGuess}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { if (!isDownloading) onToggleSelect(entry.path) },
                                        enabled = !isDownloading,
                                        colors = CheckboxDefaults.colors(checkedColor = ActionBlue)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(ActionBlue.copy(alpha = 0.12f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = entry.language,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ActionBlue,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = entry.displayTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = InkPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                        }
                                        Text(
                                            text = entry.fileName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isInstalled) Color(0xFFE6F4EE) else Color(0xFFEDF0F3))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isInstalled) "已下载" else "未下载",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isInstalled) SuccessGreen else InkSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isDownloading && !progressText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ActionBlueSoft.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = ActionBlue,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ActionBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onDownloadSelected,
                        enabled = selectedPaths.isNotEmpty() && !isDownloading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("catalog_download_selected_button")
                    ) {
                        Text(
                            text = if (isDownloading) {
                                "正在下载"
                            } else {
                                "下载所选课程（${selectedPaths.size}）"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsSheet(
    initialConfig: AiJudgeConfig,
    isTesting: Boolean,
    testFeedback: Pair<Boolean, String>?,
    onSave: (AiJudgeConfig) -> Unit,
    onTestConnection: (AiJudgeConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var enabled by remember(initialConfig) { mutableStateOf(initialConfig.enabled) }
    var baseUrl by remember(initialConfig) { mutableStateOf(initialConfig.baseUrl) }
    var apiKey by remember(initialConfig) { mutableStateOf(initialConfig.apiKey) }
    var model by remember(initialConfig) { mutableStateOf(initialConfig.model) }
    var showKey by remember { mutableStateOf(false) }

    val draft = AiJudgeConfig(
        enabled = enabled,
        baseUrl = baseUrl.trim(),
        apiKey = apiKey.trim(),
        model = model.trim()
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "AI 语义判题设置",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "兼容任意 OpenAI Chat Completions 格式接口。当填空或翻译与标准答案（最多 3 个）不完全一致时，可选择调用 AI 进行宽容语义判定（忽略标点）。密钥仅保存在本机。",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSubtleSurface,
                border = BorderStroke(1.dp, HairlineDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "启用 AI 辅助判题",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Text(
                            text = "关闭时仅使用本地同义词与拼写容错",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ActionBlue
                        ),
                        modifier = Modifier.testTag("ai_enable_switch")
                    )
                }
            }

            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("Base URL") },
                placeholder = { Text("https://api.openai.com/v1") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionBlue,
                    unfocusedBorderColor = HairlineDivider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_base_url_input")
            )

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API Key") },
                placeholder = { Text("sk-...") },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showKey) "隐藏密钥" else "显示密钥",
                            tint = InkSecondary
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionBlue,
                    unfocusedBorderColor = HairlineDivider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_api_key_input")
            )

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model Name") },
                placeholder = { Text("gpt-4o-mini / deepseek-chat / qwen-plus") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionBlue,
                    unfocusedBorderColor = HairlineDivider
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_model_input")
            )

            if (testFeedback != null) {
                val (ok, msg) = testFeedback
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (ok) Color(0xFFE6F8F2) else ErrorRedSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (ok) SuccessGreen else ErrorRed,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onTestConnection(draft) },
                    enabled = !isTesting,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_test_connection_button")
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            color = ActionBlue,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text("测试连接")
                    }
                }
                Button(
                    onClick = { onSave(draft) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_save_settings_button")
                ) {
                    Text("保存设置", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = InkTertiary
        )
    }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ActionBlueSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ActionBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
        }
        trailing()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseLibrarySheet(
    courses: List<CourseOverview>,
    activeCourseId: String?,
    onSelectCourse: (String) -> Unit,
    onDeleteCourse: (CourseOverview) -> Unit,
    onRestoreBundled: () -> Unit,
    onOpenImport: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "课程库与进度",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onOpenImport,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("sheet_import_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("导入课程")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (courses.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("当前还没有课程", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = onRestoreBundled) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("恢复内置英文主课")
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 420.dp)
                ) {
                    items(courses, key = { it.entity.id }) { overview ->
                        val isActive = overview.entity.id == activeCourseId
                        val progress = if (overview.totalUnits > 0) {
                            overview.completedUnits.toFloat() / overview.totalUnits.toFloat()
                        } else {
                            0f
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isActive) ActionBlueSoft.copy(alpha = 0.55f) else CardSubtleSurface,
                            border = BorderStroke(
                                1.2.dp,
                                if (isActive) ActionBlue else HairlineDivider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectCourse(overview.entity.id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = overview.entity.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            SourceBadge(overview.source)
                                        }
                                        Text(
                                            text = "${overview.entity.author}  v${overview.entity.version}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkTertiary
                                        )
                                    }
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "当前课程",
                                            tint = ActionBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    if (overview.source != CourseSource.BUNDLED) {
                                        IconButton(onClick = { onDeleteCourse(overview) }) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "删除课程",
                                                tint = InkSecondary
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = if (progress >= 1f) SuccessGreen else ActionBlue,
                                        trackColor = HairlineDivider,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Text(
                                        text = "${overview.completedUnits}/${overview.totalUnits}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportAndTemplateSheet(
    selectedTab: Int,
    localImportError: String?,
    onSelectTab: (Int) -> Unit,
    onPickLocalFile: () -> Unit,
    onCopyTemplate: () -> Unit,
    onShareTemplate: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "社区课程导入与模板",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CardWhite,
                contentColor = ActionBlue,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ActionBlue
                    )
                },
                divider = { HorizontalDivider(color = HairlineDivider) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    text = { Text("导入 JSON / ZIP") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    text = { Text("JSON 格式模板") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSubtleSurface,
                        border = BorderStroke(1.dp, HairlineDivider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "从本地文件导入",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            Text(
                                text = "支持 UTF-8 单文件 `.json` 或包含多套课程的 `.zip` 压缩包（无需存储权限）。同 id 课程将自动保留你的原有进度和笔记。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                            Button(
                                onClick = onPickLocalFile,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pick_local_json_button")
                            ) {
                                Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("选择本地 JSON 或 ZIP 文件")
                            }
                            if (!localImportError.isNullOrBlank()) {
                                ErrorBanner(localImportError)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardSubtleSurface,
                        border = BorderStroke(1.dp, HairlineDivider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "按需下载社区课程",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            Text(
                                text = "可在设置中打开「选择下载在线课程」，手动勾选需要拉取的课程文件，避免后台自动下载消耗流量。",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "复制下方标准模板，编辑为 .json 文件即可在「百练」中导入或发布到 GitHub 分享给社区。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onCopyTemplate,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_template_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("复制模板", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = onShareTemplate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("分享模板")
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF141A22),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .horizontalScroll(rememberScrollState())
                                .padding(14.dp)
                        ) {
                            Text(
                                text = CourseTemplateAndSeed.TEMPLATE_JSON,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = Color(0xFFE5EDF5)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceBadge(source: CourseSource) {
    val bg = when (source) {
        CourseSource.BUNDLED -> ActionBlueSoft
        CourseSource.LOCAL -> Color(0xFFECFDF5)
        CourseSource.URL -> Color(0xFFFEF3C7)
    }
    val fg = when (source) {
        CourseSource.BUNDLED -> ActionBlue
        CourseSource.LOCAL -> SuccessGreen
        CourseSource.URL -> Color(0xFFB45309)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = source.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ErrorRedSoft,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = ErrorRed,
            modifier = Modifier.padding(12.dp)
        )
    }
}

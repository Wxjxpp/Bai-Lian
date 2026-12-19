package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GrammarPointJson
import com.example.data.PhraseJson
import com.example.data.QuizJson
import com.example.data.SentenceJson
import com.example.data.UnitItem
import com.example.tts.TtsUiState
import com.example.ui.components.AnnotatedSentenceText
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.BookmarkGold
import com.example.ui.theme.CardSubtleSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EditorialSerifFamily
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedSoft
import com.example.ui.theme.HairlineDivider
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.delay

@Composable
fun LessonDetailScreen(
    unit: UnitItem,
    ttsState: TtsUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleComplete: () -> Unit,
    onMarkCompleted: () -> Unit,
    onSaveNote: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onRecordQuizScore: (score: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    var selectedTab by remember(unit.courseId, unit.id) { mutableIntStateOf(0) }
    var selectedGrammarId by remember(unit.courseId, unit.id) {
        mutableStateOf(unit.grammarPoints.firstOrNull()?.id)
    }

    // Local note draft debounced to Room
    var noteDraft by remember(unit.courseId, unit.id) { mutableStateOf(unit.userNote) }
    LaunchedEffect(noteDraft) {
        if (noteDraft != unit.userNote) {
            delay(450)
            onSaveNote(noteDraft)
        }
    }

    Surface(
        color = CardWhite,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with accent unit badge, bookmark, and check-in toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (noteDraft != unit.userNote) onSaveNote(noteDraft)
                        onBack()
                    },
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_deck),
                        tint = InkPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${unit.badgeTop}${unit.badgeBottom}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = unit.courseTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (unit.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_toggle_bookmark),
                        tint = if (unit.isBookmarked) BookmarkGold else InkSecondary
                    )
                }

                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("detail_complete_button")
                ) {
                    Icon(
                        imageVector = if (unit.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = stringResource(R.string.cd_toggle_complete),
                        tint = if (unit.isCompleted) SuccessGreen else InkSecondary
                    )
                }
            }

            // Segmented Tabs
            val tabs = listOf(
                stringResource(R.string.tab_study),
                "${stringResource(R.string.tab_quiz)} (${unit.quizzes.size})",
                "${stringResource(R.string.tab_phrases)} (${unit.phrases.size})"
            )
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CardWhite,
                contentColor = accent,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = accent,
                            height = 3.dp
                        )
                    }
                },
                divider = { HorizontalDivider(color = HairlineDivider) },
                modifier = Modifier.widthIn(max = 720.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) accent else InkSecondary
                            )
                        },
                        modifier = Modifier.testTag("detail_tab_$idx")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(PaperBackground),
                contentAlignment = Alignment.TopCenter
            ) {
                when (selectedTab) {
                    0 -> StudyTabContent(
                        unit = unit,
                        accent = accent,
                        selectedGrammarId = selectedGrammarId,
                        noteDraft = noteDraft,
                        ttsState = ttsState,
                        onGrammarSelect = { selectedGrammarId = it },
                        onNoteChange = { noteDraft = it },
                        onSpeak = onSpeak,
                        onStartQuiz = { selectedTab = 1 },
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                    1 -> QuizTabContent(
                        unit = unit,
                        accent = accent,
                        onQuizSubmitted = { score, total ->
                            onRecordQuizScore(score, total)
                        },
                        onCompleteUnit = onMarkCompleted,
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                    else -> PhrasesTabContent(
                        phrases = unit.phrases,
                        accent = accent,
                        ttsState = ttsState,
                        onSpeak = onSpeak,
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudyTabContent(
    unit: UnitItem,
    accent: Color,
    selectedGrammarId: String?,
    noteDraft: String,
    ttsState: TtsUiState,
    onGrammarSelect: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGrammar = remember(selectedGrammarId, unit.grammarPoints) {
        unit.grammarPoints.firstOrNull { it.id == selectedGrammarId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (unit.summary.isNotBlank()) {
            item {
                Text(
                    text = unit.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Sentences with clickable underlined grammar & TTS buttons
        items(unit.sentences, key = { it.id }) { sentence ->
            SentenceStudyCard(
                sentence = sentence,
                accent = accent,
                selectedGrammarId = selectedGrammarId,
                ttsState = ttsState,
                onGrammarClick = onGrammarSelect,
                onSpeak = onSpeak
            )
        }

        if (unit.grammarPoints.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "语法精讲",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.hint_tap_grammar),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary
                        )
                    }

                    // Horizontally scrollable grammar pills so any number of points fits cleanly
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        unit.grammarPoints.forEach { gp ->
                            val isSelected = gp.id == selectedGrammarId
                            Surface(
                                onClick = { onGrammarSelect(gp.id) },
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) accent else CardWhite,
                                border = BorderStroke(1.dp, if (isSelected) accent else HairlineDivider)
                            ) {
                                Text(
                                    text = gp.tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White else InkPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = activeGrammar != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        activeGrammar?.let { gp ->
                            GrammarDetailCard(
                                grammar = gp,
                                accent = accent,
                                ttsState = ttsState,
                                onSpeak = onSpeak
                            )
                        }
                    }
                }
            }
        }

        // Personal Notes card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_my_notes),
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "自动保存",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary
                        )
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = onNoteChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.hint_note_input),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkTertiary
                            )
                        },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = HairlineDivider,
                            focusedContainerColor = CardSubtleSurface,
                            unfocusedContainerColor = CardSubtleSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unit_note_input")
                    )
                }
            }
        }

        if (unit.quizzes.isNotEmpty()) {
            item {
                Button(
                    onClick = onStartQuiz,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("go_to_quiz_button")
                ) {
                    Text(
                        text = "进入随堂测验（${unit.quizzes.size} 题）",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SentenceStudyCard(
    sentence: SentenceJson,
    accent: Color,
    selectedGrammarId: String?,
    ttsState: TtsUiState,
    onGrammarClick: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val normalId = "sent_${sentence.id}_n"
    val slowId = "sent_${sentence.id}_s"
    val isSpeakingNormal = ttsState.activeUtteranceId == normalId
    val isSpeakingSlow = ttsState.activeUtteranceId == slowId

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnnotatedSentenceText(
                segments = sentence.segments,
                accentColor = accent,
                selectedGrammarId = selectedGrammarId,
                fontSize = 24.sp,
                lineHeight = 35.sp,
                interactive = true,
                onGrammarClick = onGrammarClick
            )
            if (sentence.zh.isNotBlank()) {
                Text(
                    text = sentence.zh,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkSecondary
                )
            }
            HorizontalDivider(color = HairlineDivider)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TtsPillButton(
                    label = if (isSpeakingNormal) "停止" else "朗读",
                    icon = if (isSpeakingNormal) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    active = isSpeakingNormal,
                    accent = accent,
                    onClick = { onSpeak(sentence.en, false, normalId) },
                    testTag = "speak_normal_${sentence.id}"
                )
                TtsPillButton(
                    label = if (isSpeakingSlow) "停止" else "慢速 0.7×",
                    icon = if (isSpeakingSlow) Icons.Default.Stop else Icons.Default.SlowMotionVideo,
                    active = isSpeakingSlow,
                    accent = accent,
                    onClick = { onSpeak(sentence.en, true, slowId) },
                    testTag = "speak_slow_${sentence.id}"
                )
            }
        }
    }
}

@Composable
private fun GrammarDetailCard(
    grammar: GrammarPointJson,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val exId = "gram_${grammar.id}"
    val isSpeaking = ttsState.activeUtteranceId == exId

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = grammar.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = grammar.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary
                )
            }
            Text(
                text = grammar.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary
            )
            if (grammar.exampleEn.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CardSubtleSurface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = grammar.exampleEn,
                            fontFamily = EditorialSerifFamily,
                            fontSize = 15.sp,
                            color = InkPrimary
                        )
                        if (grammar.exampleZh.isNotBlank()) {
                            Text(
                                text = grammar.exampleZh,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }
                    IconButton(onClick = { onSpeak(grammar.exampleEn, false, exId) }) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_normal),
                            tint = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizTabContent(
    unit: UnitItem,
    accent: Color,
    onQuizSubmitted: (score: Int, total: Int) -> Unit,
    onCompleteUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (unit.quizzes.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "本单元暂无测验题目",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
        return
    }

    val choiceSelections = remember(unit.courseId, unit.id) { mutableStateMapOf<String, String>() }
    val fillInputs = remember(unit.courseId, unit.id) { mutableStateMapOf<String, String>() }
    var submitted by remember(unit.courseId, unit.id) { mutableStateOf(false) }

    fun isCorrect(q: QuizJson): Boolean {
        val userVal = if (q.type == "fill") {
            fillInputs[q.id].orEmpty().trim()
        } else {
            choiceSelections[q.id].orEmpty().trim()
        }
        return userVal.equals(q.answer.trim(), ignoreCase = true)
    }

    val score = unit.quizzes.count { isCorrect(it) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (unit.bestQuizScore != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "历史最高：${unit.bestQuizScore} / ${unit.quizzes.size} 题答对",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        items(unit.quizzes.withIndex().toList(), key = { it.value.id }) { (index, quiz) ->
            val correct = isCorrect(quiz)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (quiz.type == "fill") "填空 ${index + 1}" else "单选 ${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = quiz.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )

                    if (quiz.type == "fill") {
                        OutlinedTextField(
                            value = fillInputs[quiz.id].orEmpty(),
                            onValueChange = { if (!submitted) fillInputs[quiz.id] = it },
                            placeholder = { Text("输入英文单词或短语") },
                            singleLine = true,
                            enabled = !submitted,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = HairlineDivider,
                                disabledBorderColor = if (submitted) {
                                    if (correct) SuccessGreen else ErrorRed
                                } else {
                                    HairlineDivider
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_fill_${quiz.id}")
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quiz.options.forEach { option ->
                                val picked = choiceSelections[quiz.id] == option
                                val isAnswer = option.equals(quiz.answer, ignoreCase = true)
                                val bgColor = when {
                                    submitted && isAnswer -> SuccessGreenSoft
                                    submitted && picked && !correct -> ErrorRedSoft
                                    picked -> accent.copy(alpha = 0.1f)
                                    else -> CardSubtleSurface
                                }
                                val borderColor = when {
                                    submitted && isAnswer -> SuccessGreen
                                    submitted && picked && !correct -> ErrorRed
                                    picked -> accent
                                    else -> HairlineDivider
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !submitted) {
                                            choiceSelections[quiz.id] = option
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = InkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (submitted && isAnswer) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "正确答案",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else if (submitted && picked && !correct) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "回答错误",
                                                tint = ErrorRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (submitted) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (correct) SuccessGreenSoft else ErrorRedSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (correct) "回答正确！" else "参考答案：${quiz.answer}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (correct) SuccessGreen else ErrorRed
                                )
                                if (quiz.explanation.isNotBlank()) {
                                    Text(
                                        text = quiz.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            if (!submitted) {
                Button(
                    onClick = {
                        submitted = true
                        onQuizSubmitted(score, unit.quizzes.size)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_quiz_button")
                ) {
                    Text(
                        text = "提交查看解析",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "本轮成绩：$score / ${unit.quizzes.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (score == unit.quizzes.size) SuccessGreen else InkPrimary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    submitted = false
                                    choiceSelections.clear()
                                    fillInputs.clear()
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("重新练习")
                            }
                            Button(
                                onClick = onCompleteUnit,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (unit.isCompleted) SuccessGreen else ActionBlue
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("quiz_complete_unit_button")
                            ) {
                                Text(
                                    text = if (unit.isCompleted) "已完成打卡" else "完成本单元打卡",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhrasesTabContent(
    phrases: List<PhraseJson>,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (phrases.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "本单元暂无拓展表达",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(phrases, key = { it.id }) { phrase ->
            val speakId = "phrase_${phrase.id}"
            val isSpeaking = ttsState.activeUtteranceId == speakId
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = phrase.en,
                            fontFamily = EditorialSerifFamily,
                            fontSize = 18.sp,
                            color = InkPrimary
                        )
                        Text(
                            text = phrase.zh,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        if (phrase.note.isNotBlank()) {
                            Text(
                                text = phrase.note,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }
                    IconButton(onClick = { onSpeak(phrase.en, false, speakId) }) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_normal),
                            tint = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TtsPillButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) accent else accent.copy(alpha = 0.1f),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color.White else accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.White else accent
            )
        }
    }
}

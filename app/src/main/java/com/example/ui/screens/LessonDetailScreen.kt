package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.BookmarkGoldSoft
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

private sealed interface LessonPhase {
    data class Study(val sentenceIndex: Int) : LessonPhase
    data class Quiz(val quiz: QuizJson, val isRetry: Boolean) : LessonPhase
    data class RetryIntro(val wrongCount: Int) : LessonPhase
    data object Summary : LessonPhase
}

/**
 * Immutable feedback snapshot passed to AnimatedContent so an exiting green "Correct" panel
 * NEVER mutates into a red "Wrong" panel mid-animation.
 */
private sealed interface QuizFeedbackState {
    data object Unchecked : QuizFeedbackState
    data class Checked(
        val isCorrect: Boolean,
        val answer: String,
        val explanation: String
    ) : QuizFeedbackState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    unit: UnitItem,
    isReviewMode: Boolean,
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
    val accent = remember(unit.accentHex) { parseAccentColor(unit.accentHex) }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Note draft debounced to Room
    var noteDraft by remember(unit.courseId, unit.id) { mutableStateOf(unit.userNote) }
    LaunchedEffect(noteDraft) {
        if (noteDraft != unit.userNote) {
            delay(450)
            onSaveNote(noteDraft)
        }
    }

    val safeBack: () -> Unit = {
        if (noteDraft != unit.userNote) onSaveNote(noteDraft)
        onBack()
    }
    BackHandler(onBack = safeBack)

    var showNotesSheet by remember { mutableStateOf(false) }
    var showPhrasesSheet by remember { mutableStateOf(false) }

    // Sequential lesson state machine
    val totalSentences = if (isReviewMode) 0 else unit.sentences.size
    val totalQuizzes = unit.quizzes.size
    val totalCoreSteps = (totalSentences + totalQuizzes).coerceAtLeast(1)

    var studyCursor by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    val quizQueue = remember(unit.courseId, unit.id, isReviewMode) {
        mutableStateListOf<QuizJson>().apply { addAll(unit.quizzes) }
    }
    val retryQueue = remember(unit.courseId, unit.id, isReviewMode) { mutableStateListOf<QuizJson>() }
    val attemptedFirstRoundIds = remember(unit.courseId, unit.id, isReviewMode) { mutableStateSetOf<String>() }
    val firstRoundCorrectIds = remember(unit.courseId, unit.id, isReviewMode) { mutableStateSetOf<String>() }

    var inRetryRound by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }
    var showingRetryIntro by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }
    var totalRetryAttempts by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    var masteredCount by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
    var scoreRecorded by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }

    // Current quiz interaction state using immutable QuizFeedbackState
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var fillText by remember { mutableStateOf("") }
    var feedbackState by remember { mutableStateOf<QuizFeedbackState>(QuizFeedbackState.Unchecked) }
    var showGrammarHint by remember { mutableStateOf(false) }

    fun resetQuestionInput() {
        selectedOption = null
        fillText = ""
        feedbackState = QuizFeedbackState.Unchecked
        showGrammarHint = false
    }

    fun restartLesson() {
        studyCursor = 0
        quizQueue.clear()
        quizQueue.addAll(unit.quizzes)
        retryQueue.clear()
        attemptedFirstRoundIds.clear()
        firstRoundCorrectIds.clear()
        inRetryRound = false
        showingRetryIntro = false
        totalRetryAttempts = 0
        masteredCount = 0
        scoreRecorded = false
        resetQuestionInput()
    }

    val phase: LessonPhase = when {
        studyCursor < totalSentences -> LessonPhase.Study(studyCursor)
        showingRetryIntro -> LessonPhase.RetryIntro(retryQueue.size)
        quizQueue.isNotEmpty() -> LessonPhase.Quiz(quizQueue.first(), isRetry = inRetryRound)
        retryQueue.isNotEmpty() -> LessonPhase.RetryIntro(retryQueue.size)
        else -> LessonPhase.Summary
    }

    LaunchedEffect(phase) {
        if (phase is LessonPhase.Summary && !scoreRecorded && totalQuizzes > 0) {
            scoreRecorded = true
            onRecordQuizScore(firstRoundCorrectIds.size, totalQuizzes)
        }
    }

    val targetProgress = when (phase) {
        is LessonPhase.Study -> (studyCursor + 1).toFloat() / totalCoreSteps.toFloat()
        is LessonPhase.Quiz -> if (inRetryRound) {
            ((totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        } else {
            ((totalSentences + masteredCount + 0.35f).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        }
        is LessonPhase.RetryIntro -> ((totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0.15f, 0.96f)
        is LessonPhase.Summary -> 1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0.05f, 1f),
        animationSpec = spring(dampingRatio = 0.85f),
        label = "lesson_progress"
    )
    val barColor = if (inRetryRound && phase !is LessonPhase.Summary) BookmarkGold else accent

    Surface(
        color = PaperBackground,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal Top Bar with Progress Meter + Mode Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = safeBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_back_to_deck),
                        tint = InkSecondary
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = barColor,
                        trackColor = HairlineDivider,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${unit.badgeTop}${unit.badgeBottom} · ${unit.title}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isReviewMode) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFEDE9FE))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF6D28D9),
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "复习",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6D28D9),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        val counterText = when (phase) {
                            is LessonPhase.Study -> "精讲 ${studyCursor + 1}/$totalSentences"
                            is LessonPhase.Quiz -> if (inRetryRound) {
                                "重练·剩 ${quizQueue.size + retryQueue.size}"
                            } else {
                                "${if (isReviewMode) "复习" else "测验"} ${masteredCount + 1}/$totalQuizzes"
                            }
                            is LessonPhase.RetryIntro -> "错题待重练"
                            is LessonPhase.Summary -> "全部通关"
                        }
                        Text(
                            text = counterText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (inRetryRound && phase !is LessonPhase.Summary) Color(0xFFB45309) else barColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Hide phrase lookup sheet in Review Mode (no hints allowed during review)
                if (!isReviewMode && unit.phrases.isNotEmpty()) {
                    IconButton(
                        onClick = { showPhrasesSheet = true },
                        modifier = Modifier.testTag("open_phrases_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "拓展表达",
                            tint = InkSecondary
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showNotesSheet = true },
                        modifier = Modifier.testTag("open_notes_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = stringResource(R.string.label_my_notes),
                            tint = if (noteDraft.isNotBlank()) accent else InkSecondary
                        )
                    }
                    if (noteDraft.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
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
            }

            // Main Step Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        (slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn()) togetherWith
                            (slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut())
                    },
                    label = "lesson_step_content",
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()
                ) { currentPhase ->
                    when (currentPhase) {
                        is LessonPhase.Study -> {
                            val sentence = unit.sentences[currentPhase.sentenceIndex]
                            val linkedGrammar = remember(sentence, unit.grammarPoints) {
                                val ids = sentence.segments.mapNotNull { it.grammarId }.toSet()
                                unit.grammarPoints.filter { it.id in ids }.ifEmpty {
                                    if (currentPhase.sentenceIndex == 0) unit.grammarPoints else emptyList()
                                }
                            }
                            StudyStepView(
                                unit = unit,
                                sentence = sentence,
                                grammarPoints = linkedGrammar,
                                accent = accent,
                                ttsState = ttsState,
                                onSpeak = onSpeak,
                                isLastStudy = currentPhase.sentenceIndex == totalSentences - 1,
                                hasQuizAfter = totalQuizzes > 0,
                                onContinue = {
                                    studyCursor += 1
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.Quiz -> {
                            val quiz = currentPhase.quiz
                            val matchedGrammar = if (isReviewMode) {
                                null // Review mode strictly disables word/grammar annotations!
                            } else {
                                remember(quiz, unit.grammarPoints) {
                                    resolveGrammarForQuiz(quiz, unit.grammarPoints)
                                }
                            }
                            val canCheck = if (quiz.type == "fill") {
                                fillText.isNotBlank()
                            } else {
                                selectedOption != null
                            }

                            QuizStepView(
                                quiz = quiz,
                                isRetry = currentPhase.isRetry,
                                isReviewMode = isReviewMode,
                                matchedGrammar = matchedGrammar,
                                showGrammarHint = showGrammarHint && !isReviewMode,
                                selectedOption = selectedOption,
                                fillText = fillText,
                                feedbackState = feedbackState,
                                canCheck = canCheck,
                                accent = accent,
                                ttsState = ttsState,
                                onToggleGrammarHint = {
                                    if (!isReviewMode) showGrammarHint = !showGrammarHint
                                },
                                onSelectOption = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) selectedOption = it
                                },
                                onFillChange = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) fillText = it
                                },
                                onSpeak = onSpeak,
                                onCheck = {
                                    keyboardController?.hide()
                                    val userVal = if (quiz.type == "fill") {
                                        fillText.trim()
                                    } else {
                                        selectedOption.orEmpty().trim()
                                    }
                                    val correct = userVal.equals(quiz.answer.trim(), ignoreCase = true)
                                    feedbackState = QuizFeedbackState.Checked(
                                        isCorrect = correct,
                                        answer = quiz.answer,
                                        explanation = quiz.explanation
                                    )
                                    if (!inRetryRound && attemptedFirstRoundIds.add(quiz.id)) {
                                        if (correct) firstRoundCorrectIds.add(quiz.id)
                                    } else if (inRetryRound) {
                                        totalRetryAttempts += 1
                                    }
                                },
                                onNextAfterFeedback = {
                                    val checked = feedbackState as? QuizFeedbackState.Checked
                                    val wasCorrect = checked?.isCorrect == true
                                    if (quizQueue.isNotEmpty()) {
                                        val finished = quizQueue.removeAt(0)
                                        if (wasCorrect) {
                                            masteredCount += 1
                                        } else {
                                            retryQueue.add(finished)
                                        }
                                    }
                                    if (quizQueue.isEmpty() && retryQueue.isNotEmpty()) {
                                        showingRetryIntro = true
                                    }
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.RetryIntro -> {
                            RetryIntroView(
                                wrongCount = currentPhase.wrongCount,
                                onStartRetry = {
                                    quizQueue.addAll(retryQueue)
                                    retryQueue.clear()
                                    inRetryRound = true
                                    showingRetryIntro = false
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.Summary -> {
                            LessonSummaryView(
                                unit = unit,
                                isReviewMode = isReviewMode,
                                accent = accent,
                                firstRoundCorrect = firstRoundCorrectIds.size,
                                totalQuizzes = totalQuizzes,
                                retryAttempts = totalRetryAttempts,
                                onCompleteAndBack = {
                                    onMarkCompleted()
                                    safeBack()
                                },
                                onRestart = { restartLesson() },
                                onOpenNotes = { showNotesSheet = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_my_notes),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "自动保存",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                }
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text(stringResource(R.string.hint_note_input)) },
                    minLines = 4,
                    shape = RoundedCornerShape(16.dp),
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

    if (showPhrasesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhrasesSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                Text(
                    text = "本单元拓展表达",
                    style = MaterialTheme.typography.titleLarge
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 380.dp)
                ) {
                    items(unit.phrases, key = { it.id }) { phrase ->
                        PhraseRowCard(
                            phrase = phrase,
                            accent = accent,
                            ttsState = ttsState,
                            onSpeak = onSpeak
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyStepView(
    unit: UnitItem,
    sentence: SentenceJson,
    grammarPoints: List<GrammarPointJson>,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    isLastStudy: Boolean,
    hasQuizAfter: Boolean,
    onContinue: () -> Unit
) {
    var selectedGrammarId by remember(sentence.id) {
        mutableStateOf(grammarPoints.firstOrNull()?.id)
    }
    val activeGrammar = remember(selectedGrammarId, grammarPoints) {
        grammarPoints.firstOrNull { it.id == selectedGrammarId }
    }

    val normalId = "sent_${sentence.id}_n"
    val slowId = "sent_${sentence.id}_s"
    val isSpeakingNormal = ttsState.activeUtteranceId == normalId
    val isSpeakingSlow = ttsState.activeUtteranceId == slowId

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (unit.summary.isNotBlank()) {
                Text(
                    text = unit.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnnotatedSentenceText(
                        segments = sentence.segments,
                        accentColor = accent,
                        selectedGrammarId = selectedGrammarId,
                        fontSize = 26.sp,
                        lineHeight = 38.sp,
                        interactive = true,
                        onGrammarClick = { selectedGrammarId = it }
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

            if (grammarPoints.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "核心语法",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        Text(
                            text = stringResource(R.string.hint_tap_grammar),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        grammarPoints.forEach { gp ->
                            val isSelected = gp.id == selectedGrammarId
                            Surface(
                                onClick = { selectedGrammarId = gp.id },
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

        Surface(
            color = CardWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("study_continue_button")
                ) {
                    Text(
                        text = when {
                            !isLastStudy -> "继续下一句"
                            hasQuizAfter -> "开始闯关测验"
                            else -> "完成本单元学习"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizStepView(
    quiz: QuizJson,
    isRetry: Boolean,
    isReviewMode: Boolean,
    matchedGrammar: GrammarPointJson?,
    showGrammarHint: Boolean,
    selectedOption: String?,
    fillText: String,
    feedbackState: QuizFeedbackState,
    canCheck: Boolean,
    accent: Color,
    ttsState: TtsUiState,
    onToggleGrammarHint: () -> Unit,
    onSelectOption: (String) -> Unit,
    onFillChange: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onCheck: () -> Unit,
    onNextAfterFeedback: () -> Unit
) {
    val checkedSnapshot = feedbackState as? QuizFeedbackState.Checked
    val isChecked = checkedSnapshot != null
    val isCorrectNow = checkedSnapshot?.isCorrect == true

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isRetry) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BookmarkGoldSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "错题重练",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (quiz.type == "fill") "填空题" else "单选题",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Learning mode shows grammar hint chip; Review mode strictly hides all annotations
                if (!isReviewMode && matchedGrammar != null) {
                    Surface(
                        onClick = onToggleGrammarHint,
                        shape = RoundedCornerShape(50),
                        color = if (showGrammarHint) accent else CardWhite,
                        border = BorderStroke(1.dp, if (showGrammarHint) accent else HairlineDivider),
                        modifier = Modifier.testTag("quiz_grammar_hint_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = if (showGrammarHint) Color.White else accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "注释：${matchedGrammar.tag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (showGrammarHint) Color.White else accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else if (isReviewMode) {
                    Text(
                        text = "无注释挑战",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary
                    )
                }
            }

            AnimatedVisibility(
                visible = !isReviewMode && showGrammarHint && matchedGrammar != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                matchedGrammar?.let { gp ->
                    GrammarDetailCard(
                        grammar = gp,
                        accent = accent,
                        ttsState = ttsState,
                        onSpeak = onSpeak
                    )
                }
            }

            val (instructionLine, sentenceLine) = remember(quiz.prompt) {
                splitPromptIntoTwoLines(quiz.prompt)
            }

            if (quiz.type == "fill") {
                Text(
                    text = instructionLine,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSecondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                InlineFillBlankCard(
                    quizId = quiz.id,
                    sentenceTemplate = sentenceLine ?: "___",
                    zhTranslation = quiz.zh,
                    value = fillText,
                    answer = quiz.answer,
                    accent = accent,
                    isChecked = isChecked,
                    isCorrect = isCorrectNow,
                    ttsState = ttsState,
                    onValueChange = onFillChange,
                    onDone = { if (canCheck && !isChecked) onCheck() },
                    onSpeak = onSpeak
                )
            } else {
                if (sentenceLine != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = instructionLine,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkSecondary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = CardWhite,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = sentenceLine,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = EditorialSerifFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 34.sp
                                ),
                                color = InkPrimary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = quiz.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        lineHeight = 30.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    quiz.options.forEachIndexed { idx, option ->
                        val picked = selectedOption == option
                        val isCorrectOption = option.equals(quiz.answer.trim(), ignoreCase = true)
                        val bg = when {
                            isChecked && isCorrectOption -> SuccessGreenSoft
                            isChecked && picked && !isCorrectNow -> ErrorRedSoft
                            picked -> accent.copy(alpha = 0.1f)
                            else -> CardWhite
                        }
                        val border = when {
                            isChecked && isCorrectOption -> SuccessGreen
                            isChecked && picked && !isCorrectNow -> ErrorRed
                            picked -> accent
                            else -> HairlineDivider
                        }
                        val letter = ('A' + idx).toString()

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(
                                if (picked || (isChecked && isCorrectOption)) 2.dp else 1.2.dp,
                                border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !isChecked) { onSelectOption(option) }
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isChecked && isCorrectOption -> SuccessGreen
                                                isChecked && picked && !isCorrectNow -> ErrorRed
                                                picked -> accent
                                                else -> CardSubtleSurface
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (picked || (isChecked && isCorrectOption)) Color.White else InkSecondary
                                    )
                                }
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isChecked && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "正确答案",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (isChecked && picked && !isCorrectNow) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "选择错误",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animated using immutable QuizFeedbackState so exiting green panel NEVER flashes red!
        AnimatedContent(
            targetState = feedbackState,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 2 } + fadeOut())
            },
            label = "quiz_bottom_feedback"
        ) { snap ->
            when (snap) {
                is QuizFeedbackState.Unchecked -> {
                    Surface(
                        color = CardWhite,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Button(
                                onClick = onCheck,
                                enabled = canCheck,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    disabledContainerColor = HairlineDivider
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("quiz_check_button")
                            ) {
                                Text(
                                    text = "检查",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (canCheck) Color.White else InkTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                is QuizFeedbackState.Checked -> {
                    val panelBg = if (snap.isCorrect) SuccessGreenSoft else ErrorRedSoft
                    val statusColor = if (snap.isCorrect) SuccessGreen else ErrorRed
                    Surface(
                        color = panelBg,
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (snap.isCorrect) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = if (snap.isCorrect) {
                                        "太棒了，回答正确！"
                                    } else {
                                        "再想想 · 已记入错题重练"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            if (!snap.isCorrect) {
                                Text(
                                    text = "参考答案：${snap.answer}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkPrimary
                                )
                            }
                            if (snap.explanation.isNotBlank()) {
                                Text(
                                    text = snap.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = onNextAfterFeedback,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = statusColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (snap.isCorrect) "下一题" else "知道了，继续",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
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
private fun RetryIntroView(
    wrongCount: Int,
    onStartRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(BookmarkGoldSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Replay,
                contentDescription = null,
                tint = BookmarkGold,
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "来巩固刚才的错题！",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "刚才有 $wrongCount 道题答错了，再练一遍并全部答对即可通关本单元。",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(34.dp))
        Button(
            onClick = onStartRetry,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = BookmarkGold),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_retry_round_button")
        ) {
            Text(
                text = "开始错题重练（$wrongCount 题）",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LessonSummaryView(
    unit: UnitItem,
    isReviewMode: Boolean,
    accent: Color,
    firstRoundCorrect: Int,
    totalQuizzes: Int,
    retryAttempts: Int,
    onCompleteAndBack: () -> Unit,
    onRestart: () -> Unit,
    onOpenNotes: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = if (isReviewMode) "复习完成，记忆更牢固！" else "太棒了，本单元已通关！",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = unit.title,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )

        if (totalQuizzes > 0) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryStatCard(
                    label = "首次答对",
                    value = "$firstRoundCorrect / $totalQuizzes",
                    color = accent,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "错题重练",
                    value = if (retryAttempts == 0) "一次全对" else "$retryAttempts 次",
                    color = if (retryAttempts == 0) SuccessGreen else BookmarkGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        Button(
            onClick = onCompleteAndBack,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("summary_complete_button")
        ) {
            Text(
                text = if (unit.isCompleted || isReviewMode) "返回选课台" else "完成打卡并解锁下一单元",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("再练一遍")
            }
            TextButton(
                onClick = onOpenNotes,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("写学习笔记", color = accent)
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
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
private fun PhraseRowCard(
    phrase: PhraseJson,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val speakId = "phrase_${phrase.id}"
    val isSpeaking = ttsState.activeUtteranceId == speakId
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSubtleSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = phrase.en,
                    fontFamily = EditorialSerifFamily,
                    fontSize = 17.sp,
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

private fun splitPromptIntoTwoLines(prompt: String): Pair<String, String?> {
    val trimmed = prompt.trim()
    val cnIdx = trimmed.indexOf('：')
    if (cnIdx > 0 && cnIdx < trimmed.lastIndex) {
        val left = trimmed.substring(0, cnIdx).trim()
        val right = trimmed.substring(cnIdx + 1).trim()
        if (right.isNotEmpty() && (right.contains("___") || right.any { it in 'a'..'z' || it in 'A'..'Z' })) {
            return left to right
        }
    }
    val enIdx = trimmed.indexOf(':')
    if (enIdx > 0 && enIdx < trimmed.lastIndex) {
        val left = trimmed.substring(0, enIdx).trim()
        val right = trimmed.substring(enIdx + 1).trim()
        if (right.isNotEmpty() && right.contains("___")) {
            return left to right
        }
    }
    return trimmed to null
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineFillBlankCard(
    quizId: String,
    sentenceTemplate: String,
    zhTranslation: String?,
    value: String,
    answer: String,
    accent: Color,
    isChecked: Boolean,
    isCorrect: Boolean,
    ttsState: TtsUiState,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val focusRequester = remember(quizId) { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember(quizId) { mutableStateOf(false) }

    val blankIdx = sentenceTemplate.indexOf("___")
    val beforeRaw = if (blankIdx >= 0) sentenceTemplate.substring(0, blankIdx) else sentenceTemplate
    val afterRaw = if (blankIdx >= 0) sentenceTemplate.substring(blankIdx + 3) else ""

    // Keep immediate trailing punctuation glued closely to the blank underline
    val punctMatch = Regex("^([,.;:!?]+)(.*)$").find(afterRaw)
    val attachedPunct = punctMatch?.groupValues?.get(1).orEmpty()
    val afterWordsRaw = if (punctMatch != null) punctMatch.groupValues[2] else afterRaw

    val beforeTokens = remember(beforeRaw) {
        beforeRaw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
    val afterTokens = remember(afterWordsRaw) {
        afterWordsRaw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    val blankWidth = remember(value, answer) {
        val charCount = maxOf(value.length, answer.trim().length, 3)
        (charCount * 14 + 22).coerceIn(66, 224).dp
    }

    val underlineColor = when {
        isChecked && isCorrect -> SuccessGreen
        isChecked && !isCorrect -> ErrorRed
        isFocused -> accent
        else -> InkTertiary.copy(alpha = 0.75f)
    }
    val textColor = when {
        isChecked && isCorrect -> SuccessGreen
        isChecked && !isCorrect -> ErrorRed
        else -> accent
    }

    val completedSentence = remember(sentenceTemplate, answer) {
        if (sentenceTemplate.contains("___")) {
            sentenceTemplate.replace("___", answer.trim())
        } else {
            answer.trim()
        }
    }
    val speakId = "quiz_fill_ans_$quizId"
    val isSpeaking = ttsState.activeUtteranceId == speakId

    val sentenceTextStyle = TextStyle(
        fontFamily = EditorialSerifFamily,
        fontSize = 24.sp,
        lineHeight = 36.sp,
        color = InkPrimary,
        fontWeight = FontWeight.Normal
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            shadowElevation = if (isFocused && !isChecked) 5.dp else 2.dp,
            border = BorderStroke(
                width = if (isFocused && !isChecked) 1.5.dp else 1.dp,
                color = when {
                    isChecked && isCorrect -> SuccessGreen.copy(alpha = 0.55f)
                    isChecked && !isCorrect -> ErrorRed.copy(alpha = 0.55f)
                    isFocused -> accent.copy(alpha = 0.65f)
                    else -> HairlineDivider
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isChecked) {
                    focusRequester.requestFocus()
                    keyboardController?.show()
                }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    beforeTokens.forEach { token ->
                        Text(
                            text = token,
                            style = sentenceTextStyle,
                            modifier = Modifier.alignByBaseline()
                        )
                    }

                    // Align BasicTextField baseline directly with surrounding sentence words
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.alignByBaseline()
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            enabled = !isChecked,
                            singleLine = true,
                            cursorBrush = SolidColor(accent),
                            textStyle = sentenceTextStyle.copy(
                                color = textColor,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            ),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done,
                                capitalization = KeyboardCapitalization.None
                            ),
                            keyboardActions = KeyboardActions(onDone = { onDone() }),
                            decorationBox = { innerTextField ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawBehind {
                                            val strokePx = (if (isFocused || isChecked) 2.5.dp else 1.8.dp).toPx()
                                            val y = size.height - 2.dp.toPx()
                                            drawLine(
                                                color = underlineColor,
                                                start = Offset(0f, y),
                                                end = Offset(size.width, y),
                                                strokeWidth = strokePx
                                            )
                                        }
                                        .padding(horizontal = 4.dp)
                                ) {
                                    innerTextField()
                                }
                            },
                            modifier = Modifier
                                .width(blankWidth)
                                .alignByBaseline()
                                .focusRequester(focusRequester)
                                .onFocusChanged { isFocused = it.isFocused }
                                .testTag("quiz_fill_input")
                        )
                        if (attachedPunct.isNotEmpty()) {
                            Text(
                                text = attachedPunct,
                                style = sentenceTextStyle,
                                modifier = Modifier.alignByBaseline()
                            )
                        }
                    }

                    afterTokens.forEach { token ->
                        Text(
                            text = token,
                            style = sentenceTextStyle,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                }

                // Clear Chinese sentence translation right beneath the English blank sentence
                if (!zhTranslation.isNullOrBlank()) {
                    HorizontalDivider(color = HairlineDivider)
                    Text(
                        text = zhTranslation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSecondary
                    )
                }

                AnimatedVisibility(visible = isChecked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (!isCorrect) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SuccessGreenSoft
                            ) {
                                Text(
                                    text = "填入：${answer.trim()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        TtsPillButton(
                            label = if (isSpeaking) "停止" else "听整句",
                            icon = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            active = isSpeaking,
                            accent = accent,
                            onClick = { onSpeak(completedSentence, false, speakId) },
                            testTag = "speak_fill_completed_$quizId"
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = !isChecked && value.isEmpty()) {
            Text(
                text = "点击横线位置即可直接输入",
                style = MaterialTheme.typography.labelMedium,
                color = InkTertiary,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
        }
    }
}

private fun resolveGrammarForQuiz(
    quiz: QuizJson,
    grammarPoints: List<GrammarPointJson>
): GrammarPointJson? {
    if (grammarPoints.isEmpty()) return null
    val explicitId = quiz.grammarId
    if (!explicitId.isNullOrBlank()) {
        grammarPoints.firstOrNull { it.id == explicitId }?.let { return it }
    }
    val haystack = "${quiz.prompt} ${quiz.answer} ${quiz.explanation}".lowercase()
    return grammarPoints.maxByOrNull { gp ->
        var score = 0
        if (haystack.contains(gp.tag.lowercase())) score += 3
        gp.title.lowercase()
            .split(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"))
            .filter { it.length >= 2 }
            .forEach { token -> if (haystack.contains(token)) score += 2 }
        score
    }?.takeIf { gp ->
        haystack.contains(gp.tag.lowercase()) ||
            gp.title.lowercase()
                .split(Regex("[^a-z0-9\\u4e00-\\u9fa5]+"))
                .any { it.length >= 2 && haystack.contains(it) }
    } ?: grammarPoints.firstOrNull()
}

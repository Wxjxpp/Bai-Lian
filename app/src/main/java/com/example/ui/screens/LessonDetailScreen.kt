package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiJudgeConfig
import com.example.ai.AiJudgeResult
import com.example.ai.OpenAiJudgeClient
import com.example.data.GrammarPointJson
import com.example.data.PhraseJson
import com.example.data.QuizJson
import com.example.data.SentenceJson
import com.example.data.UnitItem
import com.example.data.WordJson
import com.example.feedback.FeedbackCue
import com.example.feedback.LocalAppFeedback
import com.example.quiz.AnswerEvaluator
import com.example.quiz.EvaluationResult
import com.example.quiz.ReviewPassEvaluator
import com.example.tts.TtsUiState
import com.example.ui.components.AnnotatedSentenceText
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.parseAccentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface LessonPhase {
    data class WordStudy(val wordIndex: Int) : LessonPhase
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
        val explanation: String,
        val typoIndices: Set<Int> = emptySet(),
        val missingCount: Int = 0,
        val aiNote: String? = null,
        val usedAi: Boolean = false
    ) : QuizFeedbackState
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun LessonDetailScreen(
    unit: UnitItem,
    isReviewMode: Boolean,
    ttsState: TtsUiState,
    aiConfig: AiJudgeConfig,
    aiJudgeClient: OpenAiJudgeClient,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleComplete: () -> Unit,
    onMarkCompleted: () -> Unit,
    onMarkReviewed: () -> Unit = {},
    onSaveNote: (String) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    onRecordQuizScore: (score: Int, total: Int) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    val feedback = LocalAppFeedback.current
    val monetPrimary = MaterialTheme.colorScheme.primary
    val monetBackground = MaterialTheme.colorScheme.background
    val accent = remember(unit.accentHex, monetPrimary) {
        if (unit.accentHex.isNotBlank()) parseAccentColor(unit.accentHex) else monetPrimary
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    // Note draft debounced to Room
    var noteDraft by remember(unit.courseId, unit.id) { mutableStateOf(unit.userNote) }
    LaunchedEffect(noteDraft) {
        if (noteDraft != unit.userNote) {
            delay(450)
            onSaveNote(noteDraft)
        }
    }

    var showNotesSheet by remember { mutableStateOf(false) }
    var showPhrasesSheet by remember { mutableStateOf(false) }
    var showExitConfirmSheet by remember { mutableStateOf(false) }

    LaunchedEffect(showExitConfirmSheet) {
        if (showExitConfirmSheet) {
            feedback?.play(FeedbackCue.EXIT_PROMPT)
        }
    }

    // Sequential lesson state machine: ALWAYS New Words -> Grammar/Sentences -> Quizzes
    val totalWords = if (isReviewMode) 0 else unit.words.size
    val totalSentences = if (isReviewMode) 0 else unit.sentences.size
    val totalQuizzes = unit.quizzes.size
    val totalCoreSteps = (totalWords + totalSentences + totalQuizzes).coerceAtLeast(1)

    var wordCursor by remember(unit.courseId, unit.id, isReviewMode) { mutableIntStateOf(0) }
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
    var completionCuePlayed by remember(unit.courseId, unit.id, isReviewMode) { mutableStateOf(false) }

    // Current quiz interaction state using immutable QuizFeedbackState
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var fillText by remember { mutableStateOf("") }
    var selectedOrderIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
    var feedbackState by remember { mutableStateOf<QuizFeedbackState>(QuizFeedbackState.Unchecked) }
    var isAiJudging by remember { mutableStateOf(false) }

    fun resetQuestionInput() {
        selectedOption = null
        fillText = ""
        selectedOrderIndices = emptyList()
        feedbackState = QuizFeedbackState.Unchecked
        isAiJudging = false
    }

    fun restartLesson() {
        wordCursor = 0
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
        completionCuePlayed = false
        resetQuestionInput()
    }

    val phase: LessonPhase = when {
        wordCursor < totalWords -> LessonPhase.WordStudy(wordCursor)
        studyCursor < totalSentences -> LessonPhase.Study(studyCursor)
        showingRetryIntro -> LessonPhase.RetryIntro(retryQueue.size)
        quizQueue.isNotEmpty() -> LessonPhase.Quiz(quizQueue.first(), isRetry = inRetryRound)
        retryQueue.isNotEmpty() -> LessonPhase.RetryIntro(retryQueue.size)
        else -> LessonPhase.Summary
    }

    val hasUnsavedLearningProgress = phase !is LessonPhase.Summary && (
        wordCursor > 0 ||
            studyCursor > 0 ||
            masteredCount > 0 ||
            attemptedFirstRoundIds.isNotEmpty() ||
            fillText.isNotBlank() ||
            selectedOption != null ||
            selectedOrderIndices.isNotEmpty()
        )

    val reviewPassed = ReviewPassEvaluator.isReviewPassed(firstRoundCorrectIds.size, totalQuizzes)

    val performExit: () -> Unit = {
        if (noteDraft != unit.userNote) onSaveNote(noteDraft)
        showExitConfirmSheet = false
        onBack()
    }

    val requestBack: () -> Unit = {
        if (hasUnsavedLearningProgress) {
            keyboardController?.hide()
            showExitConfirmSheet = true
        } else {
            if (phase is LessonPhase.Summary && isReviewMode && reviewPassed) {
                onMarkReviewed()
            } else if (phase is LessonPhase.Summary && !isReviewMode) {
                onMarkCompleted()
            }
            performExit()
        }
    }
    BackHandler(onBack = requestBack)

    LaunchedEffect(phase) {
        if (phase is LessonPhase.Summary) {
            if (!scoreRecorded && totalQuizzes > 0) {
                scoreRecorded = true
                onRecordQuizScore(firstRoundCorrectIds.size, totalQuizzes)
            }
            if (!completionCuePlayed) {
                completionCuePlayed = true
                val cue = when {
                    !isReviewMode -> FeedbackCue.LESSON_COMPLETE
                    reviewPassed -> FeedbackCue.REVIEW_PASS
                    else -> FeedbackCue.REVIEW_FAIL
                }
                feedback?.play(cue)
            }
        }
    }

    val targetProgress = when (phase) {
        is LessonPhase.WordStudy -> (wordCursor + 1).toFloat() / totalCoreSteps.toFloat()
        is LessonPhase.Study -> (totalWords + studyCursor + 1).toFloat() / totalCoreSteps.toFloat()
        is LessonPhase.Quiz -> if (inRetryRound) {
            ((totalWords + totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        } else {
            ((totalWords + totalSentences + masteredCount + 0.35f).toFloat() / totalCoreSteps.toFloat()).coerceIn(0f, 0.99f)
        }
        is LessonPhase.RetryIntro -> ((totalWords + totalSentences + masteredCount).toFloat() / totalCoreSteps.toFloat()).coerceIn(0.15f, 0.96f)
        is LessonPhase.Summary -> 1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress.coerceIn(0.05f, 1f),
        animationSpec = spring(dampingRatio = 0.85f),
        label = "lesson_progress"
    )
    val barColor = if (inRetryRound && phase !is LessonPhase.Summary) BookmarkGold else accent

    val containerModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            modifier
                .fillMaxSize()
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(
                        key = "unit_card_${unit.courseId}::${unit.id}"
                    ),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds
                )
        }
    } else {
        modifier.fillMaxSize()
    }

    Surface(
        color = monetBackground,
        modifier = containerModifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ultra-clean top bar: Close | Progress bar | Phrases | Notes | Bookmark (all micro-labels removed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = requestBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_back_to_deck),
                        tint = InkSecondary
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = barColor,
                    trackColor = HairlineDivider,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )

                // Hide phrase lookup sheet in Review Mode (no hints allowed during review)
                if (!isReviewMode && unit.phrases.isNotEmpty()) {
                    IconButton(
                        onClick = { showPhrasesSheet = true },
                        modifier = Modifier.testTag("open_phrases_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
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
                            imageVector = Icons.Rounded.EditNote,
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
                        imageVector = if (unit.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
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
                        is LessonPhase.WordStudy -> {
                            val wordItem = unit.words[currentPhase.wordIndex]
                            WordStudyStepView(
                                wordItem = wordItem,
                                index = currentPhase.wordIndex,
                                totalWords = totalWords,
                                accent = accent,
                                ttsState = ttsState,
                                onSpeak = onSpeak,
                                isLastWord = currentPhase.wordIndex == totalWords - 1,
                                hasSentencesAfter = totalSentences > 0,
                                hasQuizAfter = totalQuizzes > 0,
                                onContinue = {
                                    val transitionsDirectlyToSummary =
                                        currentPhase.wordIndex == totalWords - 1 &&
                                            totalSentences == 0 &&
                                            totalQuizzes == 0
                                    if (!transitionsDirectlyToSummary) {
                                        feedback?.play(FeedbackCue.NEXT_QUESTION)
                                    }
                                    wordCursor += 1
                                    resetQuestionInput()
                                }
                            )
                        }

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
                                    val transitionsDirectlyToSummary =
                                        currentPhase.sentenceIndex == totalSentences - 1 &&
                                            totalQuizzes == 0
                                    if (!transitionsDirectlyToSummary) {
                                        feedback?.play(FeedbackCue.NEXT_QUESTION)
                                    }
                                    studyCursor += 1
                                    resetQuestionInput()
                                }
                            )
                        }

                        is LessonPhase.Quiz -> {
                            val quiz = currentPhase.quiz
                            val resolvedBank = remember(quiz.id, quiz.wordBank, quiz.answer) {
                                if (quiz.wordBank.isNotEmpty()) {
                                    quiz.wordBank
                                } else {
                                    quiz.answer.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.shuffled()
                                }
                            }
                            val assembledOrderText = remember(selectedOrderIndices, resolvedBank) {
                                selectedOrderIndices.mapNotNull { resolvedBank.getOrNull(it) }.joinToString(" ")
                            }
                            val canCheck = when (quiz.type) {
                                "fill" -> fillText.isNotBlank()
                                "order" -> selectedOrderIndices.isNotEmpty()
                                else -> selectedOption != null
                            }

                            QuizStepView(
                                quiz = quiz,
                                selectedOption = selectedOption,
                                fillText = fillText,
                                wordBank = resolvedBank,
                                selectedOrderIndices = selectedOrderIndices,
                                feedbackState = feedbackState,
                                isAiJudging = isAiJudging,
                                canCheck = canCheck && !isAiJudging,
                                accent = accent,
                                ttsState = ttsState,
                                onSelectOption = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) selectedOption = it
                                },
                                onFillChange = {
                                    if (feedbackState is QuizFeedbackState.Unchecked) fillText = it
                                },
                                onAddOrderWord = { idx ->
                                    if (feedbackState is QuizFeedbackState.Unchecked && idx !in selectedOrderIndices) {
                                        selectedOrderIndices = selectedOrderIndices + idx
                                    }
                                },
                                onRemoveOrderWord = { pos ->
                                    if (feedbackState is QuizFeedbackState.Unchecked && pos in selectedOrderIndices.indices) {
                                        selectedOrderIndices = selectedOrderIndices.toMutableList().apply { removeAt(pos) }
                                    }
                                },
                                onSpeak = onSpeak,
                                onCheck = {
                                    if (isAiJudging) return@QuizStepView
                                    keyboardController?.hide()

                                    fun recordResult(checked: QuizFeedbackState.Checked) {
                                        feedbackState = checked
                                        if (!inRetryRound && attemptedFirstRoundIds.add(quiz.id)) {
                                            if (checked.isCorrect) firstRoundCorrectIds.add(quiz.id)
                                        } else if (inRetryRound) {
                                            totalRetryAttempts += 1
                                        }
                                        feedback?.play(
                                            if (checked.isCorrect) FeedbackCue.ANSWER_CORRECT
                                            else FeedbackCue.ANSWER_WRONG
                                        )
                                    }

                                    if (quiz.type == "choice") {
                                        val picked = selectedOption.orEmpty().trim()
                                        val accepted = AnswerEvaluator.acceptedAnswers(quiz)
                                        val correct = accepted.any {
                                            AnswerEvaluator.normalizeAnswer(it) == AnswerEvaluator.normalizeAnswer(picked)
                                        }
                                        recordResult(
                                            QuizFeedbackState.Checked(
                                                isCorrect = correct,
                                                answer = quiz.answer,
                                                explanation = quiz.explanation
                                            )
                                        )
                                        return@QuizStepView
                                    }

                                    val candidateInput = if (quiz.type == "order") assembledOrderText else fillText
                                    when (val eval = AnswerEvaluator.evaluate(candidateInput, quiz)) {
                                        is EvaluationResult.ExactMatch -> {
                                            recordResult(
                                                QuizFeedbackState.Checked(
                                                    isCorrect = true,
                                                    answer = eval.matchedAnswer,
                                                    explanation = quiz.explanation
                                                )
                                            )
                                        }
                                        is EvaluationResult.AcceptedWithTypos -> {
                                            recordResult(
                                                QuizFeedbackState.Checked(
                                                    isCorrect = true,
                                                    answer = eval.matchedAnswer,
                                                    explanation = quiz.explanation,
                                                    typoIndices = eval.typoIndices,
                                                    missingCount = eval.missingCount
                                                )
                                            )
                                        }
                                        is EvaluationResult.NeedsAiOrWrong -> {
                                            if (aiConfig.isConfigured) {
                                                isAiJudging = true
                                                coroutineScope.launch {
                                                    val verdict = aiJudgeClient.judgeAnswer(
                                                        config = aiConfig,
                                                        prompt = quiz.prompt,
                                                        zhTranslation = quiz.zh,
                                                        acceptedAnswers = eval.acceptedAnswers,
                                                        userAnswer = candidateInput.trim()
                                                    )
                                                    isAiJudging = false
                                                    when (verdict) {
                                                        is AiJudgeResult.Verdict -> recordResult(
                                                            QuizFeedbackState.Checked(
                                                                isCorrect = verdict.isCorrect,
                                                                answer = eval.acceptedAnswers.joinToString(" / "),
                                                                explanation = quiz.explanation,
                                                                aiNote = verdict.reason,
                                                                usedAi = true
                                                            )
                                                        )
                                                        is AiJudgeResult.Error -> recordResult(
                                                            QuizFeedbackState.Checked(
                                                                isCorrect = false,
                                                                answer = eval.acceptedAnswers.joinToString(" / "),
                                                                explanation = quiz.explanation,
                                                                aiNote = verdict.message,
                                                                usedAi = true
                                                            )
                                                        )
                                                    }
                                                }
                                            } else {
                                                recordResult(
                                                    QuizFeedbackState.Checked(
                                                        isCorrect = false,
                                                        answer = eval.acceptedAnswers.joinToString(" / "),
                                                        explanation = quiz.explanation
                                                    )
                                                )
                                            }
                                        }
                                    }
                                },
                                onNextAfterFeedback = {
                                    val checked = feedbackState as? QuizFeedbackState.Checked
                                    val wasCorrect = checked?.isCorrect == true
                                    val willEnterSummary = quizQueue.size <= 1 && retryQueue.isEmpty() && wasCorrect
                                    if (!willEnterSummary) {
                                        feedback?.play(FeedbackCue.NEXT_QUESTION)
                                    }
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
                                    feedback?.play(FeedbackCue.NEXT_QUESTION)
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
                                reviewPassed = reviewPassed,
                                accent = accent,
                                firstRoundCorrect = firstRoundCorrectIds.size,
                                totalQuizzes = totalQuizzes,
                                retryAttempts = totalRetryAttempts,
                                onCompleteAndBack = {
                                    if (isReviewMode) {
                                        if (reviewPassed) {
                                            onMarkReviewed()
                                        }
                                    } else {
                                        onMarkCompleted()
                                    }
                                    performExit()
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
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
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
                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.label_my_notes),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = { Text(stringResource(R.string.hint_note_input)) },
                    minLines = 4,
                    shape = RoundedCornerShape(22.dp),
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
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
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
                    text = "拓展表达",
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

    // Secondary exit confirmation BottomSheet when leaving mid-lesson
    if (showExitConfirmSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExitConfirmSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CardWhite,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(BookmarkGoldSoft)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = BookmarkGold,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "退出当前学习？",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { showExitConfirmSheet = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("exit_sheet_continue_button")
                ) {
                    Text(
                        text = "继续学习",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                OutlinedButton(
                    onClick = performExit,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, HairlineDivider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("exit_sheet_confirm_leave_button")
                ) {
                    Text(
                        text = "退出学习",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )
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
                shape = RoundedCornerShape(34.dp),
                color = CardWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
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
                            icon = if (isSpeakingNormal) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            active = isSpeakingNormal,
                            accent = accent,
                            onClick = { onSpeak(sentence.en, false, normalId) },
                            testTag = "speak_normal_${sentence.id}"
                        )
                        TtsPillButton(
                            label = if (isSpeakingSlow) "停止" else "慢速 0.7×",
                            icon = if (isSpeakingSlow) Icons.Rounded.Stop else Icons.Rounded.SlowMotionVideo,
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
                    Text(
                        text = "核心语法",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )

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
private fun WordStudyStepView(
    wordItem: WordJson,
    index: Int,
    totalWords: Int,
    accent: Color,
    ttsState: TtsUiState,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit,
    isLastWord: Boolean,
    hasSentencesAfter: Boolean,
    hasQuizAfter: Boolean,
    onContinue: () -> Unit
) {
    val speakWordId = "word_${wordItem.id}"
    val speakExId = "word_ex_${wordItem.id}"
    val isSpeakingWord = ttsState.activeUtteranceId == speakWordId
    val isSpeakingEx = ttsState.activeUtteranceId == speakExId

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "新单词",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${index + 1} / $totalWords",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkTertiary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Surface(
                shape = RoundedCornerShape(36.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, HairlineDivider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = wordItem.word,
                                fontFamily = EditorialSerifFamily,
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (wordItem.phonetic.isNotBlank()) {
                                    Text(
                                        text = wordItem.phonetic,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary
                                    )
                                }
                                if (wordItem.pos.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CardSubtleSurface)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = wordItem.pos,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = { onSpeak(wordItem.word, false, speakWordId) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.12f))
                                .testTag("speak_word_${wordItem.id}")
                        ) {
                            Icon(
                                imageVector = if (isSpeakingWord) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "朗读单词",
                                tint = accent
                            )
                        }
                    }

                    HorizontalDivider(color = HairlineDivider)

                    Text(
                        text = wordItem.meaning,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )

                    if (wordItem.exampleEn.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = CardSubtleSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = wordItem.exampleEn,
                                        fontFamily = EditorialSerifFamily,
                                        fontSize = 16.sp,
                                        lineHeight = 23.sp,
                                        color = InkPrimary
                                    )
                                    if (wordItem.exampleZh.isNotBlank()) {
                                        Text(
                                            text = wordItem.exampleZh,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                }
                                IconButton(onClick = { onSpeak(wordItem.exampleEn, false, speakExId) }) {
                                    Icon(
                                        imageVector = if (isSpeakingEx) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "朗读例句",
                                        tint = accent
                                    )
                                }
                            }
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
                        .testTag("word_study_continue_button")
                ) {
                    Text(
                        text = when {
                            !isLastWord -> "下一个单词"
                            hasSentencesAfter -> "进入句型与语法"
                            hasQuizAfter -> "开始闯关测验"
                            else -> "完成本单元"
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderWordBankCard(
    quizId: String,
    zhPrompt: String?,
    wordBank: List<String>,
    selectedIndices: List<Int>,
    accent: Color,
    isChecked: Boolean,
    isCorrect: Boolean,
    answer: String,
    ttsState: TtsUiState,
    onAddWord: (Int) -> Unit,
    onRemoveWord: (Int) -> Unit,
    onSpeak: (text: String, slow: Boolean, utteranceId: String) -> Unit
) {
    val speakId = "quiz_order_ans_$quizId"
    val isSpeaking = ttsState.activeUtteranceId == speakId
    val primaryAnswer = remember(answer) { answer.split(" / ").firstOrNull().orEmpty().trim() }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (!zhPrompt.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = CardWhite,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = zhPrompt,
                    fontSize = 19.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp)
                )
            }
        }

        // Answer assembly tray
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CardWhite,
            border = BorderStroke(
                width = if (isChecked) 1.8.dp else 1.2.dp,
                color = when {
                    isChecked && isCorrect -> SuccessGreen
                    isChecked && !isCorrect -> ErrorRed
                    selectedIndices.isNotEmpty() -> accent.copy(alpha = 0.65f)
                    else -> HairlineDivider
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp)
                .testTag("order_answer_tray")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedIndices.isEmpty()) {
                    Spacer(modifier = Modifier.height(48.dp))
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        selectedIndices.forEachIndexed { pos, bankIdx ->
                            val word = wordBank.getOrNull(bankIdx).orEmpty()
                            Surface(
                                onClick = { if (!isChecked) onRemoveWord(pos) },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isChecked && isCorrect -> SuccessGreenSoft
                                    isChecked && !isCorrect -> ErrorRedSoft
                                    else -> accent.copy(alpha = 0.14f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isChecked && isCorrect -> SuccessGreen.copy(alpha = 0.6f)
                                        isChecked && !isCorrect -> ErrorRed.copy(alpha = 0.6f)
                                        else -> accent.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .testTag("order_selected_chip_$pos")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = word,
                                        fontFamily = EditorialSerifFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            isChecked && isCorrect -> SuccessGreen
                                            isChecked && !isCorrect -> ErrorRed
                                            else -> accent
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = isChecked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TtsPillButton(
                            label = if (isSpeaking) "停止" else "听整句",
                            icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            active = isSpeaking,
                            accent = accent,
                            onClick = { onSpeak(primaryAnswer, false, speakId) },
                            testTag = "speak_order_completed_$quizId"
                        )
                    }
                }
            }
        }

        // Tappable word bank
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .testTag("order_word_bank")
        ) {
            wordBank.forEachIndexed { idx, word ->
                val used = idx in selectedIndices
                Surface(
                    onClick = { if (!isChecked && !used) onAddWord(idx) },
                    enabled = !isChecked && !used,
                    shape = RoundedCornerShape(18.dp),
                    color = if (used) Color(0xFFE7EAEE) else CardWhite,
                    shadowElevation = if (used) 0.dp else 2.dp,
                    border = BorderStroke(
                        1.dp,
                        if (used) Color.Transparent else HairlineDivider
                    ),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("order_bank_chip_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = word,
                            fontFamily = EditorialSerifFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (used) Color.Transparent else InkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizStepView(
    quiz: QuizJson,
    selectedOption: String?,
    fillText: String,
    wordBank: List<String>,
    selectedOrderIndices: List<Int>,
    feedbackState: QuizFeedbackState,
    isAiJudging: Boolean,
    canCheck: Boolean,
    accent: Color,
    ttsState: TtsUiState,
    onSelectOption: (String) -> Unit,
    onFillChange: (String) -> Unit,
    onAddOrderWord: (Int) -> Unit,
    onRemoveOrderWord: (Int) -> Unit,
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
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            val (instructionLine, sentenceLine) = remember(quiz.prompt) {
                splitPromptIntoTwoLines(quiz.prompt)
            }
            val boldInstruction = remember(instructionLine) {
                formatPromptWithBoldQuotes(instructionLine)
            }

            if (quiz.type == "order") {
                Text(
                    text = boldInstruction,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        lineHeight = 29.sp
                    ),
                    color = InkPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                OrderWordBankCard(
                    quizId = quiz.id,
                    zhPrompt = quiz.zh ?: sentenceLine,
                    wordBank = wordBank,
                    selectedIndices = selectedOrderIndices,
                    accent = accent,
                    isChecked = isChecked,
                    isCorrect = isCorrectNow,
                    answer = checkedSnapshot?.answer ?: quiz.answer,
                    ttsState = ttsState,
                    onAddWord = onAddOrderWord,
                    onRemoveWord = onRemoveOrderWord,
                    onSpeak = onSpeak
                )
            } else if (quiz.type == "fill") {
                Text(
                    text = boldInstruction,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        lineHeight = 29.sp
                    ),
                    color = InkPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                InlineFillBlankCard(
                    quizId = quiz.id,
                    sentenceTemplate = sentenceLine ?: "___",
                    zhTranslation = quiz.zh,
                    value = fillText,
                    answer = checkedSnapshot?.answer ?: quiz.answer,
                    accent = accent,
                    isChecked = isChecked,
                    isCorrect = isCorrectNow,
                    typoIndices = checkedSnapshot?.typoIndices.orEmpty(),
                    missingCount = checkedSnapshot?.missingCount ?: 0,
                    ttsState = ttsState,
                    onValueChange = onFillChange,
                    onDone = { if (canCheck && !isChecked) onCheck() },
                    onSpeak = onSpeak
                )
            } else {
                if (sentenceLine != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = boldInstruction,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                lineHeight = 29.sp
                            ),
                            color = InkPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(30.dp),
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
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = boldInstruction,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            lineHeight = 32.sp
                        ),
                        color = InkPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val acceptedNorms = remember(quiz) {
                        AnswerEvaluator.acceptedAnswers(quiz)
                            .map { AnswerEvaluator.normalizeAnswer(it) }
                            .toSet()
                    }
                    quiz.options.forEachIndexed { idx, option ->
                        val picked = selectedOption == option
                        val isCorrectOption = AnswerEvaluator.normalizeAnswer(option) in acceptedNorms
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
                            shape = RoundedCornerShape(26.dp),
                            color = bg,
                            border = BorderStroke(
                                if (picked || (isChecked && isCorrectOption)) 2.dp else 1.2.dp,
                                border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(26.dp))
                                .clickable(enabled = !isChecked) { onSelectOption(option) }
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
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
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "正确答案",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (isChecked && picked && !isCorrectNow) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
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
                                    .height(56.dp)
                                    .testTag("quiz_check_button")
                            ) {
                                if (isAiJudging) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI 判定中…",
                                        fontSize = 17.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "检查",
                                        fontSize = 17.sp,
                                        color = if (canCheck) Color.White else InkTertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                is QuizFeedbackState.Checked -> {
                    val panelBg = if (snap.isCorrect) SuccessGreenSoft else ErrorRedSoft
                    val statusColor = if (snap.isCorrect) SuccessGreen else ErrorRed
                    Surface(
                        color = panelBg,
                        shadowElevation = 10.dp,
                        shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (snap.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = when {
                                        snap.isCorrect && snap.typoIndices.isNotEmpty() -> "答对了，注意拼写"
                                        snap.isCorrect && snap.usedAi -> "AI 判定：回答正确"
                                        snap.isCorrect -> "回答正确"
                                        else -> "回答有误"
                                    },
                                    fontSize = 22.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = statusColor
                                )
                            }
                            if (!snap.isCorrect || snap.typoIndices.isNotEmpty() || snap.missingCount > 0) {
                                Text(
                                    text = "参考答案：${snap.answer}",
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                            }
                            if (!snap.aiNote.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (snap.typoIndices.isNotEmpty() || snap.missingCount > 0) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        Color.White.copy(alpha = 0.72f)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = snap.aiNote,
                                        fontSize = 15.sp,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (snap.typoIndices.isNotEmpty() || snap.missingCount > 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            InkPrimary
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                            if (snap.explanation.isNotBlank()) {
                                Text(
                                    text = snap.explanation,
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = InkPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onNextAfterFeedback,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = statusColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    text = if (snap.isCorrect) "下一题" else "知道了，继续",
                                    fontSize = 17.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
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
                imageVector = Icons.Rounded.Replay,
                contentDescription = null,
                tint = BookmarkGold,
                modifier = Modifier.size(42.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "错题重练（$wrongCount 题）",
            style = MaterialTheme.typography.headlineSmall,
            color = InkPrimary,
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
                text = "开始",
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
    reviewPassed: Boolean,
    accent: Color,
    firstRoundCorrect: Int,
    totalQuizzes: Int,
    retryAttempts: Int,
    onCompleteAndBack: () -> Unit,
    onRestart: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val monetPrimary = MaterialTheme.colorScheme.primary
    val reviewFailed = isReviewMode && !reviewPassed
    val errorPercent = remember(firstRoundCorrect, totalQuizzes) {
        ReviewPassEvaluator.errorRatePercent(firstRoundCorrect, totalQuizzes)
    }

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
                .background(if (reviewFailed) ErrorRedSoft else SuccessGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (reviewFailed) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (reviewFailed) ErrorRed else SuccessGreen,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = when {
                reviewFailed -> "复习未通过"
                isReviewMode -> "复习合格"
                else -> "单元已通关"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = if (reviewFailed) ErrorRed else InkPrimary,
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
                    color = if (reviewFailed) ErrorRed else accent,
                    modifier = Modifier.weight(1f)
                )
                if (isReviewMode) {
                    SummaryStatCard(
                        label = "错误率",
                        value = "$errorPercent%",
                        color = if (reviewFailed) ErrorRed else SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SummaryStatCard(
                        label = "错题重练",
                        value = if (retryAttempts == 0) "一次全对" else "$retryAttempts 次",
                        color = if (retryAttempts == 0) SuccessGreen else BookmarkGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        if (reviewFailed) {
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("summary_retry_review_button")
            ) {
                Text(
                    text = "再复习一遍",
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
                    onClick = onCompleteAndBack,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("summary_complete_button")
                ) {
                    Text("返回")
                }
                TextButton(
                    onClick = onOpenNotes,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("写学习笔记", color = accent)
                }
            }
        } else {
            Button(
                onClick = onCompleteAndBack,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = monetPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("summary_complete_button")
            ) {
                Text(
                    text = when {
                        isReviewMode -> "完成复习"
                        unit.isCompleted -> "返回"
                        else -> "完成并解锁下一单元"
                    },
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
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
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
        shape = RoundedCornerShape(28.dp),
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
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
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSubtleSurface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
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
        shape = RoundedCornerShape(24.dp),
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
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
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

/**
 * Renders quoted key phrases (e.g. “你是哪里人？”, 「...」, "...", ‘...’) in ExtraBold so the core
 * target stands out immediately. Single straight apostrophes inside English words (I'm, don't)
 * are intentionally ignored.
 */
private fun formatPromptWithBoldQuotes(prompt: String): AnnotatedString {
    val patterns = listOf(
        Regex("“([^”]+)”"),
        Regex("「([^」]+)」"),
        Regex("‘([^’]+)’"),
        Regex("\"([^\"]+)\""),
        Regex("(?<![A-Za-z])'([^']+)'(?![A-Za-z])")
    )
    val ranges = mutableListOf<IntRange>()
    for (pattern in patterns) {
        pattern.findAll(prompt).forEach { m ->
            val group = m.groups[1] ?: return@forEach
            ranges.add(group.range)
        }
    }
    return buildAnnotatedString {
        append(prompt)
        ranges.forEach { range ->
            addStyle(
                style = SpanStyle(
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary
                ),
                start = range.first,
                end = range.last + 1
            )
        }
    }
}

private class TypoHighlightVisualTransformation(
    private val typoIndices: Set<Int>,
    private val highlightColor: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (typoIndices.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val styled = buildAnnotatedString {
            append(text.text)
            typoIndices.forEach { idx ->
                if (idx in text.text.indices) {
                    addStyle(
                        style = SpanStyle(
                            color = highlightColor,
                            fontWeight = FontWeight.ExtraBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        start = idx,
                        end = idx + 1
                    )
                }
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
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
    typoIndices: Set<Int>,
    missingCount: Int,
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

    val primaryAnswer = remember(answer) {
        answer.split(" / ").firstOrNull().orEmpty().trim()
    }

    val blankWidth = remember(value, primaryAnswer) {
        val charCount = maxOf(value.length, primaryAnswer.length, 3)
        (charCount * 14 + 24).coerceIn(68, 240).dp
    }

    val monetPrimary = MaterialTheme.colorScheme.primary
    val monetPrimarySoft = MaterialTheme.colorScheme.primaryContainer
    val hasTypos = isChecked && isCorrect && (typoIndices.isNotEmpty() || missingCount > 0)

    val underlineColor = when {
        hasTypos -> monetPrimary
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

    val typoVisualTransformation = remember(isChecked, typoIndices, monetPrimary) {
        if (isChecked && typoIndices.isNotEmpty()) {
            TypoHighlightVisualTransformation(typoIndices, monetPrimary)
        } else {
            VisualTransformation.None
        }
    }

    val completedSentence = remember(sentenceTemplate, primaryAnswer) {
        if (sentenceTemplate.contains("___")) {
            sentenceTemplate.replace("___", primaryAnswer)
        } else {
            primaryAnswer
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
            shape = RoundedCornerShape(32.dp),
            color = CardWhite,
            shadowElevation = if (isFocused && !isChecked) 5.dp else 2.dp,
            border = BorderStroke(
                width = if (isFocused && !isChecked) 1.5.dp else 1.dp,
                color = when {
                    hasTypos -> monetPrimary.copy(alpha = 0.55f)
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
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.alignByBaseline()
                    ) {
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            enabled = !isChecked,
                            singleLine = true,
                            visualTransformation = typoVisualTransformation,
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
                        if (!isCorrect || hasTypos) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (hasTypos) monetPrimarySoft else SuccessGreenSoft
                            ) {
                                Text(
                                    text = "标准：$primaryAnswer",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasTypos) monetPrimary else SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        TtsPillButton(
                            label = if (isSpeaking) "停止" else "听整句",
                            icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            active = isSpeaking,
                            accent = accent,
                            onClick = { onSpeak(completedSentence, false, speakId) },
                            testTag = "speak_fill_completed_$quizId"
                        )
                    }
                }
            }
        }
    }
}

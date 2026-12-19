package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CourseTemplateAndSeed
import com.example.tts.EnglishTtsController
import com.example.ui.ActiveRoute
import com.example.ui.BailianViewModel
import com.example.ui.components.CourseLibrarySheet
import com.example.ui.components.ImportAndTemplateSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.CourseDeckScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SavedAndNotesScreen
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.BailianTheme
import com.example.ui.theme.PaperBackground
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            BailianTheme {
                BailianApp()
            }
        }
    }
}

@Composable
private fun BailianApp(
    viewModel: BailianViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val ttsController = remember(context) { EnglishTtsController(context) }
    val ttsState by ttsController.state.collectAsStateWithLifecycle()

    val ttsUnavailableMsg = context.getString(R.string.toast_tts_unavailable)
    val templateCopiedMsg = context.getString(R.string.toast_template_copied)

    val showTtsSettingsSnackbar: () -> Unit = remember(context, ttsUnavailableMsg) {
        {
            coroutineScope.launch {
                val res = snackbarHostState.showSnackbar(
                    message = ttsUnavailableMsg,
                    actionLabel = "去设置",
                    duration = SnackbarDuration.Long
                )
                if (res == SnackbarResult.ActionPerformed) {
                    EnglishTtsController.openTtsSettings(context)
                }
            }
        }
    }

    DisposableEffect(ttsController, showTtsSettingsSnackbar) {
        ttsController.setOnUnavailableListener(showTtsSettingsSnackbar)
        onDispose {
            ttsController.setOnUnavailableListener(null)
            ttsController.shutdown()
        }
    }

    LaunchedEffect(state.route) {
        if (state.route != ActiveRoute.DETAIL) {
            ttsController.stop()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openCourseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val displayName = resolveDocumentDisplayName(context, uri)
        viewModel.importLocalUri(uri, displayName)
    }
    val launchCoursePicker = {
        openCourseLauncher.launch(
            arrayOf(
                "application/json",
                "application/zip",
                "application/x-zip-compressed",
                "text/plain",
                "*/*"
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperBackground)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                color = ActionBlue,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            CourseDeckScreen(
                activeCourse = state.activeCourse,
                units = state.activeCourseUnits,
                selectedUnitIndex = state.selectedUnitIndex,
                savedCount = state.bookmarkedUnits.size + state.notedUnits.size,
                onUnitIndexChanged = viewModel::selectUnitIndex,
                onOpenCourseSheet = { viewModel.setCourseSheetVisible(true) },
                onOpenSavedScreen = viewModel::openSavedAndNotes,
                onOpenSettingsSheet = { viewModel.setSettingsSheetVisible(true) },
                onOpenLessonDetail = { unit -> viewModel.openLessonDetail(unit) },
                onLockedUnitClick = { _, prev ->
                    coroutineScope.launch {
                        val prevLabel = prev?.let { "${it.badgeTop}${it.badgeBottom}" } ?: "上一单元"
                        val res = snackbarHostState.showSnackbar(
                            message = "请先完成 $prevLabel 后解锁本单元",
                            actionLabel = "前往",
                            duration = SnackbarDuration.Short
                        )
                        if (res == SnackbarResult.ActionPerformed) {
                            viewModel.jumpToNextUncompletedUnit()
                        }
                    }
                }
            )

            AnimatedVisibility(
                visible = state.route == ActiveRoute.DETAIL && state.expandedUnit != null,
                enter = scaleIn(
                    initialScale = 0.62f,
                    transformOrigin = TransformOrigin(0.5f, 0.40f),
                    animationSpec = spring(
                        dampingRatio = 0.84f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(180)),
                exit = scaleOut(
                    targetScale = 0.62f,
                    transformOrigin = TransformOrigin(0.5f, 0.40f),
                    animationSpec = spring(
                        dampingRatio = 0.90f,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeOut(animationSpec = tween(160))
            ) {
                state.expandedUnit?.let { unit ->
                    LessonDetailScreen(
                        unit = unit,
                        isReviewMode = state.isReviewMode,
                        ttsState = ttsState,
                        onBack = viewModel::closeLessonDetail,
                        onToggleBookmark = { viewModel.toggleUnitBookmarked(unit) },
                        onToggleComplete = { viewModel.toggleUnitCompleted(unit) },
                        onMarkCompleted = { viewModel.markUnitCompleted(unit) },
                        onSaveNote = { note -> viewModel.saveNote(unit, note) },
                        onSpeak = { text, slow, id ->
                            val ok = ttsController.speak(text, slow, id)
                            if (!ok) showTtsSettingsSnackbar()
                        },
                        onRecordQuizScore = { score, total ->
                            viewModel.recordQuizResult(unit, score, total)
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = state.route == ActiveRoute.SAVED,
                enter = slideInHorizontally(initialOffsetX = { it / 2 }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it / 2 }) + fadeOut()
            ) {
                SavedAndNotesScreen(
                    bookmarkedUnits = state.bookmarkedUnits,
                    notedUnits = state.notedUnits,
                    onBack = viewModel::navigateBackToDeck,
                    onOpenUnit = { unit -> viewModel.openLessonDetail(unit) }
                )
            }
        }

        if (state.showSettingsSheet) {
            SettingsSheet(
                isSyncing = state.isSyncingCatalog,
                onImportLocalJson = {
                    viewModel.setSettingsSheetVisible(false)
                    launchCoursePicker()
                },
                onSyncCatalog = { viewModel.syncOnlineCatalog() },
                onOpenTemplate = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setImportSheetVisible(true, initialTab = 1)
                },
                onOpenCourseLibrary = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setCourseSheetVisible(true)
                },
                onTestTts = {
                    val ok = ttsController.speak("Hello! Welcome to Bai Lian English.", false, "tts_test")
                    if (!ok) showTtsSettingsSnackbar()
                },
                onOpenTtsSettings = {
                    EnglishTtsController.openTtsSettings(context)
                },
                onDismiss = { viewModel.setSettingsSheetVisible(false) }
            )
        }

        if (state.showCourseSheet) {
            CourseLibrarySheet(
                courses = state.courses,
                activeCourseId = state.activeCourse?.entity?.id,
                onSelectCourse = viewModel::selectCourse,
                onDeleteCourse = viewModel::deleteCourse,
                onRestoreBundled = viewModel::restoreBundledCourse,
                onOpenImport = {
                    viewModel.setCourseSheetVisible(false)
                    viewModel.setImportSheetVisible(true, initialTab = 0)
                },
                onDismiss = { viewModel.setCourseSheetVisible(false) }
            )
        }

        if (state.showImportSheet) {
            ImportAndTemplateSheet(
                selectedTab = state.importTabIndex,
                localImportError = state.localImportError,
                onSelectTab = viewModel::setImportTab,
                onPickLocalFile = {
                    launchCoursePicker()
                },
                onCopyTemplate = {
                    copyToClipboard(context, "百练 JSON 模板", CourseTemplateAndSeed.TEMPLATE_JSON)
                    viewModel.emitMessage(templateCopiedMsg)
                },
                onShareTemplate = {
                    shareText(context, "百练社区课程 JSON 模板", CourseTemplateAndSeed.TEMPLATE_JSON)
                },
                onDismiss = { viewModel.setImportSheetVisible(false) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            snackbar = { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF1E2631),
                    contentColor = Color.White,
                    actionColor = Color(0xFF7CC0FF),
                    shape = RoundedCornerShape(14.dp)
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun resolveDocumentDisplayName(context: Context, uri: android.net.Uri): String? {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment
}

private fun shareText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}

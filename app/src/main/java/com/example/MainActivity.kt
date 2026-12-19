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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CourseTemplateAndSeed
import com.example.tts.EnglishTtsController
import com.example.ui.ActiveRoute
import com.example.ui.BailianViewModel
import com.example.ui.ToastTone
import com.example.ui.components.AiSettingsSheet
import com.example.ui.components.CatalogDownloadSheet
import com.example.ui.components.CourseLibrarySheet
import com.example.ui.components.ImportAndTemplateSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.CourseDeckScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.SavedAndNotesScreen
import com.example.ui.screens.UnitListScreen
import com.example.ui.theme.ActionBlue
import com.example.ui.theme.BailianTheme
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PaperBackground
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

private data class TopBannerState(
    val text: String,
    val tone: ToastTone,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val id: Long = System.nanoTime()
)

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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BailianApp(
    viewModel: BailianViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var topBanner by remember { mutableStateOf<TopBannerState?>(null) }

    val ttsController = remember(context) { EnglishTtsController(context) }
    val ttsState by ttsController.state.collectAsStateWithLifecycle()

    val ttsUnavailableMsg = context.getString(R.string.toast_tts_unavailable)
    val templateCopiedMsg = context.getString(R.string.toast_template_copied)

    val showTtsSettingsBanner: () -> Unit = remember(context, ttsUnavailableMsg) {
        {
            topBanner = TopBannerState(
                text = ttsUnavailableMsg,
                tone = ToastTone.ERROR,
                actionLabel = "去设置",
                onAction = { EnglishTtsController.openTtsSettings(context) }
            )
        }
    }

    LaunchedEffect(topBanner?.id) {
        val current = topBanner ?: return@LaunchedEffect
        delay(if (current.actionLabel != null) 4200L else 2600L)
        if (topBanner?.id == current.id) {
            topBanner = null
        }
    }

    DisposableEffect(ttsController, showTtsSettingsBanner) {
        ttsController.setOnUnavailableListener(showTtsSettingsBanner)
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
        viewModel.messages.collect { toast ->
            topBanner = TopBannerState(
                text = toast.text,
                tone = toast.tone,
                id = toast.id
            )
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
            SharedTransitionLayout {
                AnimatedContent(
                    targetState = state.route,
                    transitionSpec = {
                        when {
                            (initialState == ActiveRoute.DECK && targetState == ActiveRoute.UNIT_LIST) ||
                                (initialState == ActiveRoute.UNIT_LIST && targetState == ActiveRoute.DECK) ||
                                (initialState == ActiveRoute.UNIT_LIST && targetState == ActiveRoute.DETAIL) ||
                                (initialState == ActiveRoute.DETAIL && targetState == ActiveRoute.UNIT_LIST) ->
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                            targetState == ActiveRoute.DETAIL || initialState == ActiveRoute.DETAIL ->
                                fadeIn(tween(180)) togetherWith fadeOut(tween(160))
                            targetState == ActiveRoute.SAVED ->
                                (slideInHorizontally(initialOffsetX = { it / 2 }) + fadeIn()) togetherWith
                                    fadeOut(tween(140))
                            else ->
                                fadeIn(tween(160)) togetherWith
                                    (slideOutHorizontally(targetOffsetX = { it / 2 }) + fadeOut())
                        }
                    },
                    label = "root_navigation_transition"
                ) { targetRoute ->
                    when (targetRoute) {
                        ActiveRoute.DECK -> {
                            CourseDeckScreen(
                                courses = state.courses,
                                allUnits = state.allUnits,
                                selectedCourseId = state.selectedCourseId,
                                savedCount = state.bookmarkedUnits.size + state.notedUnits.size,
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                                onCollectionSelected = viewModel::selectCollectionIdOnly,
                                onOpenCourseSheet = { viewModel.setCourseSheetVisible(true) },
                                onOpenSavedScreen = viewModel::openSavedAndNotes,
                                onOpenSettingsSheet = { viewModel.setSettingsSheetVisible(true) },
                                onEnterCollection = { course -> viewModel.openUnitList(course.entity.id) }
                            )
                        }

                        ActiveRoute.UNIT_LIST -> {
                            val activeCourse = state.activeCourse
                            if (activeCourse != null) {
                                UnitListScreen(
                                    course = activeCourse,
                                    units = state.activeCourseUnits,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedContent,
                                    onBack = viewModel::closeUnitList,
                                    onOpenUnit = { unit -> viewModel.openLessonDetail(unit) },
                                    onLockedUnitClick = { _, prev ->
                                        val prevLabel = prev?.let { "${it.badgeTop}${it.badgeBottom}" } ?: "上一单元"
                                        topBanner = TopBannerState(
                                            text = "请先完成 $prevLabel 后解锁本单元",
                                            tone = ToastTone.ERROR
                                        )
                                    }
                                )
                            } else {
                                CourseDeckScreen(
                                    courses = state.courses,
                                    allUnits = state.allUnits,
                                    selectedCourseId = state.selectedCourseId,
                                    savedCount = state.bookmarkedUnits.size + state.notedUnits.size,
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedContent,
                                    onCollectionSelected = viewModel::selectCollectionIdOnly,
                                    onOpenCourseSheet = { viewModel.setCourseSheetVisible(true) },
                                    onOpenSavedScreen = viewModel::openSavedAndNotes,
                                    onOpenSettingsSheet = { viewModel.setSettingsSheetVisible(true) },
                                    onEnterCollection = { course -> viewModel.openUnitList(course.entity.id) }
                                )
                            }
                        }

                        ActiveRoute.DETAIL -> {
                            state.expandedUnit?.let { unit ->
                                LessonDetailScreen(
                                    unit = unit,
                                    isReviewMode = state.isReviewMode,
                                    ttsState = ttsState,
                                    aiConfig = state.aiConfig,
                                    aiJudgeClient = viewModel.openAiJudgeClient,
                                    onBack = viewModel::closeLessonDetail,
                                    onToggleBookmark = { viewModel.toggleUnitBookmarked(unit) },
                                    onToggleComplete = { viewModel.toggleUnitCompleted(unit) },
                                    onMarkCompleted = { viewModel.markUnitCompleted(unit) },
                                    onSaveNote = { note -> viewModel.saveNote(unit, note) },
                                    onSpeak = { text, slow, id ->
                                        val ok = ttsController.speak(text, slow, id)
                                        if (!ok) showTtsSettingsBanner()
                                    },
                                    onRecordQuizScore = { score, total ->
                                        viewModel.recordQuizResult(unit, score, total)
                                    },
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedContent
                                )
                            }
                        }

                        ActiveRoute.SAVED -> {
                            SavedAndNotesScreen(
                                bookmarkedUnits = state.bookmarkedUnits,
                                notedUnits = state.notedUnits,
                                onBack = viewModel::navigateBackToDeck,
                                onOpenUnit = { unit -> viewModel.openLessonDetail(unit) }
                            )
                        }
                    }
                }
            }
        }

        if (state.showSettingsSheet) {
            SettingsSheet(
                aiConfig = state.aiConfig,
                onImportLocalJson = {
                    viewModel.setSettingsSheetVisible(false)
                    launchCoursePicker()
                },
                onOpenCatalogPicker = viewModel::openCatalogSheet,
                onOpenTemplate = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setImportSheetVisible(true, initialTab = 1)
                },
                onOpenCourseLibrary = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setCourseSheetVisible(true)
                },
                onOpenAiSettings = {
                    viewModel.setSettingsSheetVisible(false)
                    viewModel.setAiSettingsSheetVisible(true)
                },
                onTestTts = {
                    val ok = ttsController.speak("Hello! Welcome to Bai Lian English.", false, "tts_test")
                    if (!ok) showTtsSettingsBanner()
                },
                onOpenTtsSettings = {
                    EnglishTtsController.openTtsSettings(context)
                },
                onDismiss = { viewModel.setSettingsSheetVisible(false) }
            )
        }

        if (state.showCatalogSheet) {
            CatalogDownloadSheet(
                entries = state.catalogEntries,
                installedCourseIds = state.courses.map { it.entity.id }.toSet(),
                selectedPaths = state.selectedCatalogPaths,
                isLoading = state.isLoadingCatalog,
                isDownloading = state.isDownloadingCatalog,
                progressText = state.downloadProgressText,
                errorMessage = state.catalogError,
                onToggleSelect = viewModel::toggleCatalogSelection,
                onToggleSelectAll = viewModel::toggleSelectAllCatalog,
                onRefresh = viewModel::refreshCatalogEntries,
                onDownloadSelected = viewModel::downloadSelectedCatalogCourses,
                onDismiss = viewModel::closeCatalogSheet
            )
        }

        if (state.showAiSettingsSheet) {
            AiSettingsSheet(
                initialConfig = state.aiConfig,
                isTesting = state.isTestingAi,
                testFeedback = state.aiTestFeedback,
                onSave = viewModel::saveAiConfig,
                onTestConnection = viewModel::testAiConnection,
                onDismiss = { viewModel.setAiSettingsSheetVisible(false) }
            )
        }

        if (state.showCourseSheet) {
            CourseLibrarySheet(
                courses = state.courses,
                activeCourseId = state.activeCourse?.entity?.id,
                // Switch course back to Home collection carousel (单元集), NOT directly into unit list
                onSelectCourse = { id -> viewModel.selectCourse(id, openUnits = false) },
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
                    viewModel.emitMessage(templateCopiedMsg, ToastTone.SUCCESS)
                },
                onShareTemplate = {
                    shareText(context, "百练社区课程 JSON 模板", CourseTemplateAndSeed.TEMPLATE_JSON)
                },
                onDismiss = { viewModel.setImportSheetVisible(false) }
            )
        }

        // Top floating color-coded toast banner (Green = success, Red = error, Ink = info)
        AnimatedVisibility(
            visible = topBanner != null,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ) + fadeIn(tween(160)),
            exit = slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(180)
            ) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(100f)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            val banner = topBanner
            if (banner != null) {
                val bgColor = when (banner.tone) {
                    ToastTone.SUCCESS -> SuccessGreen
                    ToastTone.ERROR -> ErrorRed
                    ToastTone.INFO -> InkPrimary
                }
                val icon = when (banner.tone) {
                    ToastTone.SUCCESS -> Icons.Default.CheckCircle
                    ToastTone.ERROR -> Icons.Default.ErrorOutline
                    ToastTone.INFO -> Icons.Default.Info
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = bgColor,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .clickable { topBanner = null }
                        .testTag("top_toast_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = banner.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (banner.actionLabel != null && banner.onAction != null) {
                            Text(
                                text = banner.actionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clickable {
                                        val act = banner.onAction
                                        topBanner = null
                                        act()
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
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

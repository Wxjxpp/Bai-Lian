package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CourseJson
import com.example.data.CourseOverview
import com.example.data.CourseRepository
import com.example.data.CourseSource
import com.example.data.CourseSubscription
import com.example.data.CourseTemplateAndSeed
import com.example.data.FetchResult
import com.example.data.LocalImportResult
import com.example.data.ParseCourseResult
import com.example.data.UnitItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ImportPreviewState {
    data object Idle : ImportPreviewState
    data object Loading : ImportPreviewState
    data class PreviewReady(
        val url: String,
        val rawJson: String,
        val course: CourseJson
    ) : ImportPreviewState
    data class Error(val message: String) : ImportPreviewState
}

enum class ActiveRoute {
    DECK,
    DETAIL,
    SAVED
}

data class BailianUiState(
    val isLoading: Boolean = true,
    val courses: List<CourseOverview> = emptyList(),
    val allUnits: List<UnitItem> = emptyList(),
    val selectedCourseId: String? = null,
    val selectedUnitIndex: Int = 0,
    val route: ActiveRoute = ActiveRoute.DECK,
    val expandedUnitKey: String? = null, // "$courseId::$unitId"
    val isReviewMode: Boolean = false,
    val showCourseSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showImportSheet: Boolean = false,
    val isSyncingCatalog: Boolean = false,
    val importTabIndex: Int = 0, // 0=导入, 1=模板
    val urlInput: String = "",
    val urlImportState: ImportPreviewState = ImportPreviewState.Idle,
    val localImportError: String? = null
) {
    val activeCourse: CourseOverview?
        get() = courses.firstOrNull { it.entity.id == selectedCourseId } ?: courses.firstOrNull()

    val activeCourseUnits: List<UnitItem>
        get() {
            val cid = activeCourse?.entity?.id ?: return emptyList()
            return allUnits.filter { it.courseId == cid }.sortedBy { it.orderIndex }
        }

    val expandedUnit: UnitItem?
        get() {
            val key = expandedUnitKey ?: return null
            return allUnits.firstOrNull { "${it.courseId}::${it.id}" == key }
        }

    val bookmarkedUnits: List<UnitItem>
        get() = allUnits.filter { it.isBookmarked }

    val notedUnits: List<UnitItem>
        get() = allUnits.filter { it.userNote.isNotBlank() }

    /** Index of the first uncompleted unit in the active course, or the last index when all completed. */
    val nextRecommendedUnitIndex: Int
        get() {
            val list = activeCourseUnits
            if (list.isEmpty()) return 0
            return list.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 } ?: list.lastIndex
        }
}

/**
 * Returns true if the unit at [index] in [orderedUnits] is unlocked (Unit 1 always unlocked;
 * subsequent units unlock only after the immediately preceding unit is completed).
 */
fun isUnitUnlocked(orderedUnits: List<UnitItem>, index: Int): Boolean {
    if (index <= 0) return true
    return orderedUnits.getOrNull(index - 1)?.isCompleted == true
}

class BailianViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CourseRepository =
        CourseRepository(AppDatabase.getInstance(application).courseDao(), application)

    private val _uiState = MutableStateFlow(BailianUiState())
    val uiState: StateFlow<BailianUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var hasInitializedDefaultUnit = false

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            // 自动同步社区课程目录（jsDelivr CDN 加速）
            repository.syncFromCatalog(
                catalogUrl = CourseSubscription.CATALOG_URL,
                base = CourseSubscription.COURSES_BASE_URL
            )
        }
        viewModelScope.launch {
            combine(repository.coursesOverview, repository.allUnits) { courses, units ->
                courses to units
            }.collect { (courses, units) ->
                _uiState.update { state ->
                    val resolvedCourseId = when {
                        state.selectedCourseId != null &&
                            courses.any { it.entity.id == state.selectedCourseId } -> state.selectedCourseId
                        courses.any { it.entity.id == CourseTemplateAndSeed.BUNDLED_COURSE_ID } ->
                            CourseTemplateAndSeed.BUNDLED_COURSE_ID
                        else -> courses.firstOrNull()?.entity?.id
                    }
                    val activeUnits = if (resolvedCourseId != null) {
                        units.filter { it.courseId == resolvedCourseId }.sortedBy { it.orderIndex }
                    } else {
                        emptyList()
                    }
                    // Default position = first uncompleted unit (the one right after completed units)
                    val resolvedUnitIndex = if (!hasInitializedDefaultUnit && activeUnits.isNotEmpty()) {
                        hasInitializedDefaultUnit = true
                        activeUnits.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
                            ?: activeUnits.lastIndex
                    } else {
                        state.selectedUnitIndex.coerceIn(0, (activeUnits.size - 1).coerceAtLeast(0))
                    }
                    state.copy(
                        isLoading = false,
                        courses = courses,
                        allUnits = units,
                        selectedCourseId = resolvedCourseId,
                        selectedUnitIndex = resolvedUnitIndex
                    )
                }
            }
        }
    }

    fun selectUnitIndex(index: Int) {
        _uiState.update { state ->
            val max = (state.activeCourseUnits.size - 1).coerceAtLeast(0)
            state.copy(selectedUnitIndex = index.coerceIn(0, max))
        }
    }

    fun jumpToNextUncompletedUnit() {
        _uiState.update { state ->
            state.copy(selectedUnitIndex = state.nextRecommendedUnitIndex)
        }
    }

    fun selectCourse(courseId: String) {
        _uiState.update { state ->
            val units = state.allUnits.filter { it.courseId == courseId }.sortedBy { it.orderIndex }
            val startIdx = units.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
                ?: (units.size - 1).coerceAtLeast(0)
            state.copy(
                selectedCourseId = courseId,
                selectedUnitIndex = startIdx,
                showCourseSheet = false,
                route = ActiveRoute.DECK
            )
        }
    }

    /**
     * Opens a unit in Learning mode (hints allowed) when uncompleted, or Hint-Free Review mode
     * when already completed. Locked units are blocked with a friendly toast guiding to previous unit.
     */
    fun openLessonDetail(unit: UnitItem, forceReview: Boolean = false) {
        val unitsInCourse = _uiState.value.allUnits
            .filter { it.courseId == unit.courseId }
            .sortedBy { it.orderIndex }
        val idx = unitsInCourse.indexOfFirst { it.id == unit.id }.coerceAtLeast(0)

        if (!isUnitUnlocked(unitsInCourse, idx)) {
            val prev = unitsInCourse.getOrNull(idx - 1)
            val prevTitle = prev?.let { "${it.badgeTop}${it.badgeBottom}" } ?: "上一单元"
            _messages.tryEmit("请先完成 $prevTitle 后再解锁本单元")
            return
        }

        val reviewMode = forceReview || unit.isCompleted
        _uiState.update {
            it.copy(
                selectedCourseId = unit.courseId,
                selectedUnitIndex = idx,
                expandedUnitKey = "${unit.courseId}::${unit.id}",
                isReviewMode = reviewMode,
                route = ActiveRoute.DETAIL
            )
        }
    }

    fun closeLessonDetail() {
        _uiState.update { state ->
            val nextIdx = state.nextRecommendedUnitIndex
            state.copy(
                route = ActiveRoute.DECK,
                selectedUnitIndex = nextIdx
            )
        }
    }

    fun openSavedAndNotes() {
        _uiState.update { it.copy(route = ActiveRoute.SAVED) }
    }

    fun navigateBackToDeck() {
        _uiState.update { it.copy(route = ActiveRoute.DECK) }
    }

    fun setCourseSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showCourseSheet = visible) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }

    fun setImportSheetVisible(visible: Boolean, initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                showImportSheet = visible,
                importTabIndex = if (visible) initialTab else it.importTabIndex,
                localImportError = if (!visible) null else it.localImportError,
                urlImportState = if (!visible) ImportPreviewState.Idle else it.urlImportState
            )
        }
    }

    fun setImportTab(index: Int) {
        _uiState.update { it.copy(importTabIndex = index) }
    }

    fun syncOnlineCatalog() {
        if (_uiState.value.isSyncingCatalog) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCatalog = true) }
            val count = repository.syncFromCatalog(
                catalogUrl = CourseSubscription.CATALOG_URL,
                base = CourseSubscription.COURSES_BASE_URL
            )
            _uiState.update { it.copy(isSyncingCatalog = false) }
            _messages.tryEmit(
                if (count > 0) "已同步 $count 套最新社区课程" else "暂未检测到更新或网络不可用"
            )
        }
    }

    fun toggleUnitCompleted(unit: UnitItem) {
        viewModelScope.launch {
            val next = !unit.isCompleted
            repository.setUnitCompleted(unit.courseId, unit.id, next)
            _messages.tryEmit(if (next) "已完成「${unit.title}」打卡" else "已取消打卡")
        }
    }

    fun markUnitCompleted(unit: UnitItem) {
        if (unit.isCompleted) return
        viewModelScope.launch {
            repository.setUnitCompleted(unit.courseId, unit.id, true)
            _messages.tryEmit("打卡成功！已解锁下一单元")
        }
    }

    fun toggleUnitBookmarked(unit: UnitItem) {
        viewModelScope.launch {
            val next = !unit.isBookmarked
            repository.setUnitBookmarked(unit.courseId, unit.id, next)
            _messages.tryEmit(if (next) "已加入收藏" else "已取消收藏")
        }
    }

    fun saveNote(unit: UnitItem, note: String) {
        viewModelScope.launch {
            repository.saveUnitNote(unit.courseId, unit.id, note)
        }
    }

    fun recordQuizResult(unit: UnitItem, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizScore(unit.courseId, unit.id, score, total)
        }
    }

    fun importLocalUri(uri: Uri, displayName: String? = null) {
        viewModelScope.launch {
            when (val result = repository.importFromUri(uri, displayName)) {
                is LocalImportResult.Success -> {
                    val targetCourse = result.importedCourses.first()
                    _uiState.update {
                        it.copy(
                            selectedCourseId = targetCourse.id,
                            selectedUnitIndex = 0,
                            showImportSheet = false,
                            showSettingsSheet = false,
                            localImportError = null,
                            route = ActiveRoute.DECK
                        )
                    }
                    val skipSuffix = if (result.skippedCount > 0) "（跳过 ${result.skippedCount} 个无效文件）" else ""
                    val msg = if (result.fromZip) {
                        if (result.importedCourses.size == 1) {
                            "已从 ZIP 导入「${targetCourse.title}」（${targetCourse.units.size} 个单元）$skipSuffix"
                        } else {
                            "已从 ZIP 导入 ${result.importedCourses.size} 套课程$skipSuffix"
                        }
                    } else {
                        "已导入「${targetCourse.title}」（${targetCourse.units.size} 个单元）"
                    }
                    _messages.tryEmit(msg)
                }
                is LocalImportResult.Error -> {
                    _uiState.update { it.copy(localImportError = result.message) }
                    _messages.tryEmit(result.message)
                }
            }
        }
    }

    fun importLocalJson(rawJson: String) {
        viewModelScope.launch {
            when (val result = repository.importCourseFromString(rawJson, CourseSource.LOCAL)) {
                is ParseCourseResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedCourseId = result.course.id,
                            selectedUnitIndex = 0,
                            showImportSheet = false,
                            showSettingsSheet = false,
                            localImportError = null,
                            route = ActiveRoute.DECK
                        )
                    }
                    _messages.tryEmit("已导入「${result.course.title}」（${result.course.units.size} 个单元）")
                }
                is ParseCourseResult.Error -> {
                    _uiState.update { it.copy(localImportError = result.message) }
                }
            }
        }
    }

    fun deleteCourse(course: CourseOverview) {
        viewModelScope.launch {
            repository.deleteCourse(course.entity.id)
            _messages.tryEmit("已移除课程「${course.entity.title}」")
        }
    }

    fun restoreBundledCourse() {
        viewModelScope.launch {
            repository.restoreBundledCourse()
            _uiState.update {
                it.copy(
                    selectedCourseId = CourseTemplateAndSeed.BUNDLED_COURSE_ID,
                    selectedUnitIndex = 0,
                    showCourseSheet = false
                )
            }
            _messages.tryEmit("已恢复内置英文主课")
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}

package com.example.ui

import android.app.Application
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
    val showCourseSheet: Boolean = false,
    val showImportSheet: Boolean = false,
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
}

class BailianViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CourseRepository =
        CourseRepository(AppDatabase.getInstance(application).courseDao())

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
                        else -> courses.firstOrNull()?.entity?.id
                    }
                    val activeUnits = if (resolvedCourseId != null) {
                        units.filter { it.courseId == resolvedCourseId }.sortedBy { it.orderIndex }
                    } else {
                        emptyList()
                    }
                    val resolvedUnitIndex = if (!hasInitializedDefaultUnit && activeUnits.isNotEmpty()) {
                        hasInitializedDefaultUnit = true
                        val defaultIdx = activeUnits.indexOfFirst {
                            it.id == CourseTemplateAndSeed.DEFAULT_START_UNIT_ID
                        }
                        if (defaultIdx >= 0) defaultIdx else 0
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

    fun selectCourse(courseId: String) {
        _uiState.update { state ->
            val units = state.allUnits.filter { it.courseId == courseId }.sortedBy { it.orderIndex }
            val startIdx = if (courseId == CourseTemplateAndSeed.BUNDLED_COURSE_ID) {
                units.indexOfFirst { it.id == CourseTemplateAndSeed.DEFAULT_START_UNIT_ID }.coerceAtLeast(0)
            } else {
                units.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 } ?: 0
            }
            state.copy(
                selectedCourseId = courseId,
                selectedUnitIndex = startIdx,
                showCourseSheet = false,
                route = ActiveRoute.DECK
            )
        }
    }

    fun openLessonDetail(unit: UnitItem) {
        val unitsInCourse = _uiState.value.allUnits
            .filter { it.courseId == unit.courseId }
            .sortedBy { it.orderIndex }
        val idx = unitsInCourse.indexOfFirst { it.id == unit.id }.coerceAtLeast(0)
        _uiState.update {
            it.copy(
                selectedCourseId = unit.courseId,
                selectedUnitIndex = idx,
                expandedUnitKey = "${unit.courseId}::${unit.id}",
                route = ActiveRoute.DETAIL
            )
        }
    }

    fun closeLessonDetail() {
        _uiState.update {
            it.copy(route = ActiveRoute.DECK)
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

    fun updateUrlInput(url: String) {
        _uiState.update {
            it.copy(
                urlInput = url,
                urlImportState = if (it.urlImportState is ImportPreviewState.Error) {
                    ImportPreviewState.Idle
                } else {
                    it.urlImportState
                }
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
            _messages.tryEmit("打卡成功！继续加油")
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

    fun importLocalJson(rawJson: String) {
        viewModelScope.launch {
            when (val result = repository.importCourseFromString(rawJson, CourseSource.LOCAL)) {
                is ParseCourseResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedCourseId = result.course.id,
                            selectedUnitIndex = 0,
                            showImportSheet = false,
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

    fun fetchUrlPreview() {
        val url = _uiState.value.urlInput.trim()
        if (url.isEmpty()) {
            _uiState.update {
                it.copy(urlImportState = ImportPreviewState.Error("请先粘贴 JSON 课程文件的 HTTPS 链接。"))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(urlImportState = ImportPreviewState.Loading) }
            when (val result = repository.fetchCoursePreviewFromUrl(url)) {
                is FetchResult.Success -> {
                    _uiState.update {
                        it.copy(
                            urlImportState = ImportPreviewState.PreviewReady(
                                url = url,
                                rawJson = result.rawJson,
                                course = result.course
                            )
                        )
                    }
                }
                is FetchResult.Error -> {
                    _uiState.update { it.copy(urlImportState = ImportPreviewState.Error(result.message)) }
                }
            }
        }
    }

    fun confirmUrlImport() {
        val preview = _uiState.value.urlImportState as? ImportPreviewState.PreviewReady ?: return
        viewModelScope.launch {
            repository.importCourseJson(preview.course, CourseSource.URL, preview.url)
            _uiState.update {
                it.copy(
                    selectedCourseId = preview.course.id,
                    selectedUnitIndex = 0,
                    showImportSheet = false,
                    urlImportState = ImportPreviewState.Idle,
                    urlInput = "",
                    route = ActiveRoute.DECK
                )
            }
            _messages.tryEmit("已拉取「${preview.course.title}」（${preview.course.units.size} 个单元）")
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
                    showCourseSheet = false
                )
            }
            _messages.tryEmit("已恢复内置示例课程")
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}

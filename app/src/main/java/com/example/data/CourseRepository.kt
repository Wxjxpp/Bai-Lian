package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

sealed class FetchResult {
    data class Success(val rawJson: String, val course: CourseJson) : FetchResult()
    data class Error(val message: String) : FetchResult()
}

class CourseRepository(
    private val dao: CourseDao,
    private val appContext: Context
) {

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val coursesOverview: Flow<List<CourseOverview>> =
        combine(dao.observeCourses(), dao.observeAllUnits()) { courses, units ->
            val grouped = units.groupBy { it.courseId }
            courses.map { course ->
                val list = grouped[course.id].orEmpty()
                CourseOverview(
                    entity = course,
                    totalUnits = list.size,
                    completedUnits = list.count { it.isCompleted },
                    bookmarkedUnits = list.count { it.isBookmarked }
                )
            }
        }

    val allUnits: Flow<List<UnitItem>> =
        combine(dao.observeCourses(), dao.observeAllUnits()) { courses, units ->
            val titleMap = courses.associate { it.id to it.title }
            units.map { it.toDomain(titleMap[it.courseId].orEmpty()) }
        }

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            val bundled = CourseTemplateAndSeed.bundledCourse(appContext)
            val existing = dao.getCourseById(bundled.id)
            if (dao.getCourseCount() == 0 || existing == null || existing.version != bundled.version) {
                importCourseJson(
                    courseJson = bundled,
                    source = CourseSource.BUNDLED,
                    sourceUrl = null
                )
            }
        }
    }

    suspend fun importCourseFromString(
        rawJson: String,
        source: CourseSource,
        sourceUrl: String? = null
    ): ParseCourseResult = withContext(Dispatchers.IO) {
        when (val result = CourseJsonParser.parseAndValidate(rawJson)) {
            is ParseCourseResult.Success -> {
                importCourseJson(result.course, source, sourceUrl)
                result
            }
            is ParseCourseResult.Error -> result
        }
    }

    /**
     * 从课程目录（index.json）同步全部社区课程。
     * index.json 内容是课程文件名数组（字符串列表），每项拼接到 [base] 之后逐个拉取并导入。
     * 返回成功导入的课程数量。
     */
    suspend fun syncFromCatalog(
        catalogUrl: String,
        base: String,
        source: CourseSource = CourseSource.URL
    ): Int = withContext(Dispatchers.IO) {
        val indexRaw = fetchRaw(catalogUrl) ?: return@withContext 0

        // index.json 是一个 JSON 字符串数组：["u1-greetings.json", "u2-grammar.json", ...]
        val courseFiles: List<String> = runCatching {
            val listType = com.squareup.moshi.Types.newParameterizedType(
                List::class.java, String::class.java
            )
            val adapter: com.squareup.moshi.JsonAdapter<List<String>> =
                CourseJsonParser.moshi.adapter(listType)
            adapter.fromJson(indexRaw) ?: emptyList()
        }.getOrElse { emptyList() }

        var count = 0
        for (name in courseFiles) {
            val cleanName = name.trim()
            if (cleanName.isBlank()) continue
            val url = if (cleanName.startsWith("http")) cleanName else base + cleanName
            val raw = fetchRaw(url) ?: continue
            when (val parsed = CourseJsonParser.parseAndValidate(raw)) {
                is ParseCourseResult.Success -> {
                    importCourseJson(parsed.course, source, url)
                    count++
                }
                is ParseCourseResult.Error -> { }
            }
        }
        count
    }

    private fun fetchRaw(url: String): String? = runCatching {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json, text/plain, */*")
            .build()
        httpClient.newCall(request).execute().use { resp ->
            if (resp.isSuccessful) resp.body?.string().orEmpty() else null
        }
    }.getOrElse { null }

    suspend fun fetchCoursePreviewFromUrl(url: String): FetchResult = withContext(Dispatchers.IO) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            return@withContext FetchResult.Error("请输入以 https:// 或 http:// 开头的 JSON 链接。")
        }
        try {
            val request = Request.Builder()
                .url(trimmed)
                .header("Accept", "application/json, text/plain, */*")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext FetchResult.Error("拉取失败（HTTP ${response.code}），请确认链接可公开访问。")
                }
                val body = response.body?.string().orEmpty()
                when (val parsed = CourseJsonParser.parseAndValidate(body)) {
                    is ParseCourseResult.Success -> FetchResult.Success(body, parsed.course)
                    is ParseCourseResult.Error -> FetchResult.Error(parsed.message)
                }
            }
        } catch (e: Exception) {
            FetchResult.Error("网络请求失败：${e.localizedMessage ?: "请检查网络或链接地址"}")
        }
    }

    suspend fun importCourseJson(
        courseJson: CourseJson,
        source: CourseSource,
        sourceUrl: String?
    ) {
        withContext(Dispatchers.IO) {
            val courseEntity = CourseEntity(
                id = courseJson.id.trim(),
                title = courseJson.title.trim(),
                subtitle = courseJson.subtitle.trim(),
                author = courseJson.author.ifBlank { "社区作者" }.trim(),
                language = courseJson.language.ifBlank { "en" }.trim(),
                version = courseJson.version.ifBlank { "1.0.0" }.trim(),
                sourceType = source.name,
                sourceUrl = sourceUrl,
                importedAt = System.currentTimeMillis()
            )
            val units = courseJson.units.mapIndexed { idx, unit ->
                UnitEntity(
                    courseId = courseEntity.id,
                    id = unit.id,
                    orderIndex = idx,
                    badgeTop = unit.badgeTop,
                    badgeBottom = unit.badgeBottom,
                    accentHex = unit.accentHex,
                    title = unit.title,
                    summary = unit.summary,
                    sentencesJson = CourseJsonParser.sentenceListAdapter.toJson(unit.sentences),
                    grammarJson = CourseJsonParser.grammarListAdapter.toJson(unit.grammarPoints),
                    phrasesJson = CourseJsonParser.phraseListAdapter.toJson(unit.phrases),
                    quizzesJson = CourseJsonParser.quizListAdapter.toJson(unit.quizzes),
                    totalQuizCount = unit.quizzes.size
                )
            }
            dao.upsertCoursePreservingProgress(courseEntity, units)
        }
    }

    suspend fun deleteCourse(courseId: String) {
        withContext(Dispatchers.IO) {
            dao.deleteCourseById(courseId)
        }
    }

    suspend fun restoreBundledCourse() {
        withContext(Dispatchers.IO) {
            importCourseJson(
                courseJson = CourseTemplateAndSeed.bundledCourse(appContext),
                source = CourseSource.BUNDLED,
                sourceUrl = null
            )
        }
    }

    suspend fun setUnitCompleted(courseId: String, unitId: String, completed: Boolean) {
        withContext(Dispatchers.IO) {
            dao.updateCompleted(courseId, unitId, completed)
        }
    }

    suspend fun setUnitBookmarked(courseId: String, unitId: String, bookmarked: Boolean) {
        withContext(Dispatchers.IO) {
            dao.updateBookmarked(courseId, unitId, bookmarked)
        }
    }

    suspend fun saveUnitNote(courseId: String, unitId: String, note: String) {
        withContext(Dispatchers.IO) {
            dao.updateNote(courseId, unitId, note)
        }
    }

    suspend fun recordQuizScore(courseId: String, unitId: String, score: Int, total: Int) {
        withContext(Dispatchers.IO) {
            dao.updateQuizScore(courseId, unitId, score, total)
        }
    }
}

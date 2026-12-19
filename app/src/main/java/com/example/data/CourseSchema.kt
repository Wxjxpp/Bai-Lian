package com.example.data

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Single-file JSON schema for community-authored English courses.
 * Authors only need to publish a UTF-8 `.json` file matching this structure.
 */
data class CourseJson(
    val schemaVersion: Int = 1,
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val author: String = "社区作者",
    val language: String = "en",
    val version: String = "1.0.0",
    val units: List<UnitJson> = emptyList()
)

data class UnitJson(
    val id: String = "",
    val badgeTop: String = "U",
    val badgeBottom: String = "1",
    val accentHex: String = "#008CB3",
    val title: String = "",
    val summary: String = "",
    val words: List<WordJson> = emptyList(),
    val sentences: List<SentenceJson> = emptyList(),
    val grammarPoints: List<GrammarPointJson> = emptyList(),
    val phrases: List<PhraseJson> = emptyList(),
    val quizzes: List<QuizJson> = emptyList()
)

data class WordJson(
    val id: String = "",
    val word: String = "",
    val phonetic: String = "",
    val pos: String = "",
    val meaning: String = "",
    val exampleEn: String = "",
    val exampleZh: String = ""
)

data class SentenceJson(
    val id: String = "",
    val en: String = "",
    val zh: String = "",
    val segments: List<SegmentJson> = emptyList()
)

data class SegmentJson(
    val text: String = "",
    val grammarId: String? = null
)

data class GrammarPointJson(
    val id: String = "",
    val title: String = "",
    val tag: String = "语法",
    val explanation: String = "",
    val exampleEn: String = "",
    val exampleZh: String = ""
)

data class PhraseJson(
    val id: String = "",
    val en: String = "",
    val zh: String = "",
    val note: String = ""
)

data class QuizJson(
    val id: String = "",
    val type: String = "choice", // "choice" | "fill" | "order"
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val wordBank: List<String> = emptyList(),
    val answer: String = "",
    val acceptAnswers: List<String> = emptyList(),
    val explanation: String = "",
    val grammarId: String? = null,
    val zh: String? = null
)

sealed class ParseCourseResult {
    data class Success(val course: CourseJson) : ParseCourseResult()
    data class Error(val message: String) : ParseCourseResult()
}

object CourseJsonParser {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val courseAdapter: JsonAdapter<CourseJson> = moshi.adapter(CourseJson::class.java)
    private val wordListType = Types.newParameterizedType(List::class.java, WordJson::class.java)
    private val sentenceListType = Types.newParameterizedType(List::class.java, SentenceJson::class.java)
    private val grammarListType = Types.newParameterizedType(List::class.java, GrammarPointJson::class.java)
    private val phraseListType = Types.newParameterizedType(List::class.java, PhraseJson::class.java)
    private val quizListType = Types.newParameterizedType(List::class.java, QuizJson::class.java)

    val wordListAdapter: JsonAdapter<List<WordJson>> = moshi.adapter(wordListType)
    val sentenceListAdapter: JsonAdapter<List<SentenceJson>> = moshi.adapter(sentenceListType)
    val grammarListAdapter: JsonAdapter<List<GrammarPointJson>> = moshi.adapter(grammarListType)
    val phraseListAdapter: JsonAdapter<List<PhraseJson>> = moshi.adapter(phraseListType)
    val quizListAdapter: JsonAdapter<List<QuizJson>> = moshi.adapter(quizListType)

    fun parseAndValidate(rawJson: String): ParseCourseResult {
        val cleaned = rawJson.trim().removePrefix("\uFEFF")
        if (cleaned.isEmpty()) {
            return ParseCourseResult.Error("文件内容为空，请选择有效的 JSON 课程文件。")
        }
        val parsed = try {
            courseAdapter.fromJson(cleaned)
        } catch (e: Exception) {
            val detail = e.localizedMessage?.take(120).orEmpty()
            return ParseCourseResult.Error("JSON 格式解析失败：$detail")
        } ?: return ParseCourseResult.Error("无法识别课程结构，请对照内置模板检查字段。")

        if (parsed.id.isBlank()) {
            return ParseCourseResult.Error("缺少必填字段：id（课程唯一标识）。")
        }
        if (parsed.title.isBlank()) {
            return ParseCourseResult.Error("缺少必填字段：title（课程名称）。")
        }
        if (parsed.units.isEmpty()) {
            return ParseCourseResult.Error("课程 units 列表为空，至少需要包含 1 个学习单元。")
        }

        val normalizedUnits = parsed.units.mapIndexed { idx, unit ->
            if (unit.title.isBlank()) {
                return ParseCourseResult.Error("第 ${idx + 1} 个单元缺少 title 字段。")
            }
            val safeId = unit.id.ifBlank { "u${idx + 1}" }
            val safeSentences = unit.sentences.mapIndexed { sIdx, s ->
                val resolvedSegments = if (s.segments.isNotEmpty()) {
                    s.segments
                } else if (s.en.isNotBlank()) {
                    listOf(SegmentJson(text = s.en))
                } else {
                    emptyList()
                }
                s.copy(
                    id = s.id.ifBlank { "${safeId}_s${sIdx + 1}" },
                    en = s.en.ifBlank { resolvedSegments.joinToString("") { it.text }.replace("\n", " ") },
                    segments = resolvedSegments
                )
            }
            unit.copy(
                id = safeId,
                badgeTop = unit.badgeTop.ifBlank { "U" }.take(2),
                badgeBottom = unit.badgeBottom.ifBlank { "${idx + 1}" }.take(3),
                accentHex = sanitizeHex(unit.accentHex),
                words = unit.words.mapIndexed { wIdx, w ->
                    w.copy(id = w.id.ifBlank { "${safeId}_w${wIdx + 1}" })
                },
                sentences = safeSentences,
                grammarPoints = unit.grammarPoints.mapIndexed { gIdx, g ->
                    g.copy(id = g.id.ifBlank { "${safeId}_g${gIdx + 1}" })
                },
                phrases = unit.phrases.mapIndexed { pIdx, p ->
                    p.copy(id = p.id.ifBlank { "${safeId}_p${pIdx + 1}" })
                },
                quizzes = unit.quizzes.mapIndexed { qIdx, q ->
                    val normalizedType = when {
                        q.type.equals("fill", ignoreCase = true) -> "fill"
                        q.type.equals("order", ignoreCase = true) -> "order"
                        else -> "choice"
                    }
                    q.copy(
                        id = q.id.ifBlank { "${safeId}_q${qIdx + 1}" },
                        type = normalizedType
                    )
                }
            )
        }

        // Reject duplicate unit IDs within the same course for deterministic progress tracking
        val uniqueIds = normalizedUnits.map { it.id }.toSet()
        if (uniqueIds.size != normalizedUnits.size) {
            return ParseCourseResult.Error("存在重复的单元 id，请确保每个单元的 id 唯一。")
        }

        return ParseCourseResult.Success(parsed.copy(units = normalizedUnits))
    }

    private fun sanitizeHex(raw: String): String {
        val candidate = raw.trim().let { if (it.startsWith("#")) it else "#$it" }
        return if (Regex("^#[0-9A-Fa-f]{6}$").matches(candidate)) candidate else "#008CB3"
    }
}

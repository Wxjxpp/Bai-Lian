package com.example.data

import android.content.Context

object CourseTemplateAndSeed {

    const val BUNDLED_COURSE_ID = "english-progressive-core"
    private const val BUNDLED_ASSET_PATH = "courses/english-progressive-core.json"

    /**
     * Loads the canonical progressive 12-unit English course (3 core lessons + 17 quizzes per unit)
     * directly from bundled assets so it stays 100% in sync with courses/english-progressive-core.json.
     */
    fun bundledCourse(context: Context): CourseJson {
        val raw = runCatching {
            context.assets.open(BUNDLED_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull()
        if (!raw.isNullOrBlank()) {
            val parsed = CourseJsonParser.parseAndValidate(raw)
            if (parsed is ParseCourseResult.Success) {
                return parsed.course
            }
        }
        error("无法读取内置课程资源：$BUNDLED_ASSET_PATH")
    }

    val TEMPLATE_JSON: String = """
{
  "schemaVersion": 1,
  "id": "my-english-course",
  "title": "我的英文进阶课程",
  "subtitle": "一句话介绍这套社区课程",
  "author": "你的昵称",
  "language": "EN",
  "version": "1.0.0",
  "units": [
    {
      "id": "u1",
      "badgeTop": "U",
      "badgeBottom": "1",
      "accentHex": "#009688",
      "title": "单元1 核心句型",
      "summary": "用一句话说明本单元学习目标",
      "sentences": [
        {
          "id": "s1",
          "en": "I am Mike. How are you today?",
          "zh": "我是迈克。你今天过得怎么样？",
          "segments": [
            { "text": "I " },
            { "text": "am", "grammarId": "g_be" },
            { "text": " Mike.\n" },
            { "text": "How are you", "grammarId": "g_greet" },
            { "text": " today?" }
          ]
        }
      ],
      "grammarPoints": [
        {
          "id": "g_be",
          "title": "am / is / are（be 动词）",
          "tag": "基础语法",
          "explanation": "第一人称单数 I 搭配 am，口语常缩写为 I'm。",
          "exampleEn": "I'm happy to help.",
          "exampleZh": "我很乐意帮忙。"
        },
        {
          "id": "g_greet",
          "title": "How are you?",
          "tag": "日常寒暄",
          "explanation": "经典问候句，常见回应为 Pretty good! 或 I'm great!",
          "exampleEn": "Hi! How are you doing?",
          "exampleZh": "嗨！你最近怎么样？"
        }
      ],
      "phrases": [
        {
          "id": "p1",
          "en": "How's it going?",
          "zh": "最近怎么样？",
          "note": "朋友间常用"
        }
      ],
      "quizzes": [
        {
          "id": "q1",
          "type": "choice",
          "grammarId": "g_be",
          "prompt": "补全句子：I ___ Mike.",
          "options": ["is", "am", "are", "be"],
          "answer": "am",
          "explanation": "主语为 I，固定搭配 am。"
        },
        {
          "id": "q2",
          "type": "fill",
          "grammarId": "g_greet",
          "prompt": "想表达“你好”，常用英文是：___!",
          "zh": "你好！",
          "answer": "Hello",
          "acceptAnswers": ["Hi", "Hey"],
          "explanation": "Hello / Hi / Hey 都可用于日常打招呼。"
        }
      ]
    }
  ]
}
""".trimIndent()
}

package com.example.data

object CourseTemplateAndSeed {

    /**
     * Built-in English sample course featuring 5 progressive units.
     * Unit 4 intentionally mirrors the user's screenshot ("I am Mike / How are you today?" + U/4 teal ribbon)
     * and opens on Unit 4 by default so the first launch immediately feels faithful to their mockup.
     */
    const val BUNDLED_COURSE_ID = "english-daily-starter"
    const val DEFAULT_START_UNIT_ID = "u4"

    fun bundledCourse(): CourseJson = CourseJson(
        schemaVersion = 1,
        id = BUNDLED_COURSE_ID,
        title = "日常英语核心入门",
        subtitle = "从高频问候到地道生活表达",
        author = "百练示例团队",
        language = "en",
        version = "1.0.0",
        units = listOf(
            UnitJson(
                id = "u1",
                badgeTop = "U",
                badgeBottom = "1",
                accentHex = "#009688",
                title = "单元1 初次见面",
                summary = "学会自然地打招呼与自我介绍",
                sentences = listOf(
                    SentenceJson(
                        id = "u1_s1",
                        en = "Nice to meet you. Where are you from?",
                        zh = "很高兴认识你。你来自哪里？",
                        segments = listOf(
                            SegmentJson("Nice to meet you", "g_meet"),
                            SegmentJson(".\n"),
                            SegmentJson("Where are you from", "g_from"),
                            SegmentJson("?")
                        )
                    ),
                    SentenceJson(
                        id = "u1_s2",
                        en = "I'm from Shanghai, and I work as a designer.",
                        zh = "我来自上海，是一名设计师。",
                        segments = listOf(
                            SegmentJson("I'm from Shanghai,\nand I "),
                            SegmentJson("work as", "g_work_as"),
                            SegmentJson(" a designer.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_meet",
                        title = "Nice to meet you",
                        tag = "礼貌寒暄",
                        explanation = "初次见面时的标准表达。如果是再次见面，改为 Nice to see you again。",
                        exampleEn = "Hi Emma, nice to meet you at last!",
                        exampleZh = "嗨，艾玛，终于见到你很高兴！"
                    ),
                    GrammarPointJson(
                        id = "g_from",
                        title = "Where are you from?",
                        tag = "特殊疑问句",
                        explanation = "询问国籍或家乡的最常用句型，也可以说 Where do you come from?。",
                        exampleEn = "Where are your parents from?",
                        exampleZh = "你的父母来自哪里？"
                    ),
                    GrammarPointJson(
                        id = "g_work_as",
                        title = "work as + 职业",
                        tag = "高频搭配",
                        explanation = "表示“从事……工作 / 担任……职务”，后面接职业名词并通常加不定冠词 a/an。",
                        exampleEn = "She works as a product manager.",
                        exampleZh = "她是一名产品经理。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u1_p1", "Pleasure meeting you.", "很荣幸见到你。", "比 Nice to meet you 略正式"),
                    PhraseJson("u1_p2", "I grew up in Chengdu.", "我在成都长大。", "补充说明成长地点"),
                    PhraseJson("u1_p3", "What do you do for a living?", "你是做什么工作的？", "比 What's your job 更自然")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u1_q1",
                        type = "choice",
                        prompt = "初次见面时，最自然的英文表达是：",
                        options = listOf(
                            "Nice to meet you.",
                            "How old are you?",
                            "Where do you sleep?",
                            "Give me your card."
                        ),
                        answer = "Nice to meet you.",
                        explanation = "Nice to meet you. 用于初次相识时的礼貌问候。"
                    ),
                    QuizJson(
                        id = "u1_q2",
                        type = "fill",
                        prompt = "补全职业表达：He works ___ an engineer.",
                        answer = "as",
                        explanation = "固定搭配 work as + 职业，表示“担任/从事某职业”。"
                    )
                )
            ),
            UnitJson(
                id = "u2",
                badgeTop = "U",
                badgeBottom = "2",
                accentHex = "#D97706",
                title = "单元2 咖啡店点单",
                summary = "轻松掌握礼貌点餐与偏好说明",
                sentences = listOf(
                    SentenceJson(
                        id = "u2_s1",
                        en = "Could I get an iced oat latte, please?",
                        zh = "可以给我来一杯冰燕麦拿铁吗？",
                        segments = listOf(
                            SegmentJson("Could I get", "g_could_get"),
                            SegmentJson("\nan iced oat latte,\n"),
                            SegmentJson("please", "g_please"),
                            SegmentJson("?")
                        )
                    ),
                    SentenceJson(
                        id = "u2_s2",
                        en = "For here or to go? To go, thanks.",
                        zh = "在这里喝还是打包？打包，谢谢。",
                        segments = listOf(
                            SegmentJson("For here", "g_here_togo"),
                            SegmentJson(" or "),
                            SegmentJson("to go", "g_here_togo"),
                            SegmentJson("?\nTo go, thanks.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_could_get",
                        title = "Could I get ...?",
                        tag = "礼貌请求",
                        explanation = "国外咖啡馆最地道且礼貌的点单句式，比 I want... 柔和很多。也可用 Can I have...?。",
                        exampleEn = "Could I get a medium Americano?",
                        exampleZh = "可以给我一杯中杯美式吗？"
                    ),
                    GrammarPointJson(
                        id = "g_please",
                        title = "句尾加 please",
                        tag = "社交礼仪",
                        explanation = "英文点餐时在句尾加上 please 非常加分，逗号隔开，语调轻柔上扬。",
                        exampleEn = "Less ice, please.",
                        exampleZh = "请少冰。"
                    ),
                    GrammarPointJson(
                        id = "g_here_togo",
                        title = "For here or to go?",
                        tag = "场景高频",
                        explanation = "美式英语里堂食用 for here，打包用 to go（英式常说 eat in or take away）。",
                        exampleEn = "I'll take it to go, thank you.",
                        exampleZh = "我打包带走，谢谢。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u2_p1", "Less ice, half sweet.", "少冰，半糖。", "调整饮品甜度冰量"),
                    PhraseJson("u2_p2", "Can I pay by card?", "可以刷卡吗？", "结账常用语"),
                    PhraseJson("u2_p3", "Keep the change.", "不用找零了。", "付小费场景")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u2_q1",
                        type = "choice",
                        prompt = "店员问 “For here or to go?”，你想打包带走，应该回答：",
                        options = listOf("To go, please.", "Go home.", "Yes, I am.", "Here go."),
                        answer = "To go, please.",
                        explanation = "在北美点餐场景中，to go 表示外带/打包。"
                    ),
                    QuizJson(
                        id = "u2_q2",
                        type = "fill",
                        prompt = "填出更礼貌的点单情态动词：___ I get a cappuccino, please?",
                        answer = "Could",
                        explanation = "Could I get...? 是最地道委婉的英文点单句型。"
                    )
                )
            ),
            UnitJson(
                id = "u3",
                badgeTop = "U",
                badgeBottom = "3",
                accentHex = "#6D28D9",
                title = "单元3 问路与交通",
                summary = "准确询问路线、地铁与步行时间",
                sentences = listOf(
                    SentenceJson(
                        id = "u3_s1",
                        en = "Excuse me, how do I get to the subway?",
                        zh = "打扰一下，去地铁站怎么走？",
                        segments = listOf(
                            SegmentJson("Excuse me", "g_excuse"),
                            SegmentJson(",\n"),
                            SegmentJson("how do I get to", "g_get_to"),
                            SegmentJson("\nthe subway?")
                        )
                    ),
                    SentenceJson(
                        id = "u3_s2",
                        en = "Go straight and turn left at the corner.",
                        zh = "直走，然后在拐角处左转。",
                        segments = listOf(
                            SegmentJson("Go straight", "g_straight"),
                            SegmentJson(" and\nturn left at the corner.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_excuse",
                        title = "Excuse me",
                        tag = "礼貌起手",
                        explanation = "向陌生人搭话、问路或引起注意时必用 Excuse me，而犯错道歉才用 Sorry。",
                        exampleEn = "Excuse me, is this seat taken?",
                        exampleZh = "请问这个座位有人吗？"
                    ),
                    GrammarPointJson(
                        id = "g_get_to",
                        title = "how do I get to + 地点?",
                        tag = "实用句型",
                        explanation = "询问到达某地的方法或路线。若接 home/here/there 等副词时需省略 to。",
                        exampleEn = "How do I get to the airport?",
                        exampleZh = "去机场怎么走？"
                    ),
                    GrammarPointJson(
                        id = "g_straight",
                        title = "go straight & turn left",
                        tag = "方向指示",
                        explanation = "常用指路祈使句：go straight（直走），turn left/right（左转/右转），at the corner（在转角处）。",
                        exampleEn = "Walk two blocks and turn right.",
                        exampleZh = "走两个街区然后右转。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u3_p1", "It's within walking distance.", "步行就能到。", "表示距离很近"),
                    PhraseJson("u3_p2", "Take Line 2 and get off at Central.", "坐 2 号线在中央站下车。", "地铁换乘表达"),
                    PhraseJson("u3_p3", "You can't miss it.", "就在那儿，你肯定找得到。", "安慰对方位置显眼")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u3_q1",
                        type = "choice",
                        prompt = "想礼貌拦住路人问路，开头应该说：",
                        options = listOf("Excuse me", "Watch out", "Never mind", "No problem"),
                        answer = "Excuse me",
                        explanation = "打扰陌生人问路时使用 Excuse me 最礼貌得体。"
                    ),
                    QuizJson(
                        id = "u3_q2",
                        type = "fill",
                        prompt = "补全指路表达：Go ___ and turn left at the lights.",
                        answer = "straight",
                        explanation = "go straight 意为“直行”。"
                    )
                )
            ),
            UnitJson(
                id = "u4",
                badgeTop = "U",
                badgeBottom = "4",
                accentHex = "#008CB3",
                title = "单元4 基础语法",
                summary = "掌握 be 动词自我介绍与高频寒暄",
                sentences = listOf(
                    SentenceJson(
                        id = "u4_s1",
                        en = "I am Mike. How are you today?",
                        zh = "我是迈克。你今天过得怎么样？",
                        segments = listOf(
                            SegmentJson("I "),
                            SegmentJson("am", "g_be"),
                            SegmentJson(" Mike.\n"),
                            SegmentJson("How are you", "g_how_are_you"),
                            SegmentJson("\ntoday?")
                        )
                    ),
                    SentenceJson(
                        id = "u4_s2",
                        en = "I'm doing great, thanks for asking!",
                        zh = "我今天挺好的，谢谢关心！",
                        segments = listOf(
                            SegmentJson("I'm "),
                            SegmentJson("doing great", "g_doing_great"),
                            SegmentJson(",\nthanks for asking!")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_be",
                        title = "am / is / are（be 动词）",
                        tag = "核心语法",
                        explanation = "第一人称单数 I 固定搭配 am，he/she/it 搭配 is，you/we/they 搭配 are。日常口语中 I am 常缩写为 I'm。",
                        exampleEn = "I am ready, and she is on her way.",
                        exampleZh = "我准备好了，她也在路上了。"
                    ),
                    GrammarPointJson(
                        id = "g_how_are_you",
                        title = "How are you?",
                        tag = "高频寒暄",
                        explanation = "英语中最经典的问候句，通常用来开启对话，不一定是真正在打听健康细节。常见回应有 Pretty good! / I'm great, thanks!",
                        exampleEn = "Hey Mike! How are you today?",
                        exampleZh = "嘿，迈克！你今天怎么样？"
                    ),
                    GrammarPointJson(
                        id = "g_doing_great",
                        title = "be doing + 副词/形容词",
                        tag = "地道口语",
                        explanation = "回答近期状态时，I'm doing great / well / alright 比教科书式的 I'm fine, thank you, and you? 更加轻松自然。",
                        exampleEn = "We're doing pretty well this week.",
                        exampleZh = "我们这周状态很不错。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u4_p1", "How's it going?", "最近过得怎么样？", "朋友间更随意的寒暄"),
                    PhraseJson("u4_p2", "Not bad, and you?", "还不错，你呢？", "地道回问方式"),
                    PhraseJson("u4_p3", "Glad to hear that!", "听到这消息真高兴！", "回应对方好消息")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u4_q1",
                        type = "choice",
                        prompt = "选择正确的 be 动词：I ___ Mike.",
                        options = listOf("is", "am", "are", "be"),
                        answer = "am",
                        explanation = "主语是第一人称单数 I，必须搭配 am。"
                    ),
                    QuizJson(
                        id = "u4_q2",
                        type = "fill",
                        prompt = "填入合适的单词完成问候：___ are you today?",
                        answer = "How",
                        explanation = "How are you today? 是“你今天过得怎么样？”的固定问法。"
                    )
                )
            ),
            UnitJson(
                id = "u5",
                badgeTop = "U",
                badgeBottom = "5",
                accentHex = "#0A56A6",
                title = "单元5 周末计划",
                summary = "用 be going to 自然聊聊安排与邀约",
                sentences = listOf(
                    SentenceJson(
                        id = "u5_s1",
                        en = "Are you free this Saturday evening?",
                        zh = "你这周六晚上有空吗？",
                        segments = listOf(
                            SegmentJson("Are you free", "g_free"),
                            SegmentJson("\nthis Saturday\nevening?")
                        )
                    ),
                    SentenceJson(
                        id = "u5_s2",
                        en = "I'm going to try a new bookshop downtown.",
                        zh = "我打算去市中心一家新开的书店逛逛。",
                        segments = listOf(
                            SegmentJson("I'm "),
                            SegmentJson("going to try", "g_going_to"),
                            SegmentJson("\na new bookshop\ndowntown.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_free",
                        title = "Are you free + 时间?",
                        tag = "邀约高频",
                        explanation = "邀请朋友吃饭、看电影前先确认时间。注意星期和具体哪一天晚上通常搭配 this / next，前面不需要再加 on。",
                        exampleEn = "Are you free tomorrow afternoon?",
                        exampleZh = "你明天下午有空吗？"
                    ),
                    GrammarPointJson(
                        id = "g_going_to",
                        title = "be going to + 动词原形",
                        tag = "将来打算",
                        explanation = "表示“已经计划或打算做某事”。后面必须接动词原形（如 try / visit / watch）。",
                        exampleEn = "We're going to hike this Sunday.",
                        exampleZh = "我们打算这周日去徒步。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u5_p1", "Sounds like a plan!", "听起来很棒，就这么定了！", "爽快答应邀约"),
                    PhraseJson("u5_p2", "I'll let you know.", "到时候我告诉你。", "暂时不确定时使用"),
                    PhraseJson("u5_p3", "Maybe next time.", "下次吧。", "委婉拒绝邀约")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u5_q1",
                        type = "choice",
                        prompt = "表示“我打算明天去游泳”，最准确的表达是：",
                        options = listOf(
                            "I'm going to swim tomorrow.",
                            "I go to swimming tomorrow.",
                            "I'm going swim tomorrow.",
                            "I am swim tomorrow."
                        ),
                        answer = "I'm going to swim tomorrow.",
                        explanation = "be going to + 动词原形 表示计划好的将来动作。"
                    ),
                    QuizJson(
                        id = "u5_q2",
                        type = "fill",
                        prompt = "填词完成邀约句：Are you ___ this weekend?",
                        answer = "free",
                        explanation = "Are you free...? 用来询问对方是否有空。"
                    )
                )
            )
        )
    )

    val TEMPLATE_JSON: String = """
{
  "schemaVersion": 1,
  "id": "my-english-course",
  "title": "我的英文进阶课程",
  "subtitle": "一句话介绍这套社区课程",
  "author": "你的昵称",
  "language": "en",
  "version": "1.0.0",
  "units": [
    {
      "id": "u1",
      "badgeTop": "U",
      "badgeBottom": "1",
      "accentHex": "#008CB3",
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
          "prompt": "补全句子：I ___ Mike.",
          "options": ["is", "am", "are", "be"],
          "answer": "am",
          "explanation": "主语为 I，固定搭配 am。"
        },
        {
          "id": "q2",
          "type": "fill",
          "prompt": "填空完成问候：___ are you today?",
          "answer": "How",
          "explanation": "How are you today? 表示你今天怎么样？"
        }
      ]
    }
  ]
}
""".trimIndent()
}

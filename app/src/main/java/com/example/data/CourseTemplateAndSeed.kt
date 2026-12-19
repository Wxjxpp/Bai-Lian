package com.example.data

object CourseTemplateAndSeed {

    const val BUNDLED_COURSE_ID = "english-progressive-core"

    /**
     * Progressive 5-unit core English course bundled directly in the app and mirrored in courses/.
     * Difficulty scales smoothly from Be verbs & greetings (U1) -> polite ordering (U2) ->
     * present simple & directions (U3) -> past & future plans (U4) -> linked/reduced speech (U5).
     */
    fun bundledCourse(): CourseJson = CourseJson(
        schemaVersion = 1,
        id = BUNDLED_COURSE_ID,
        title = "百练英语核心入门",
        subtitle = "从 Be 动词到自然连读，循序渐进掌握日常英语",
        author = "百练社区",
        language = "en",
        version = "2.0.0",
        units = listOf(
            UnitJson(
                id = "u1",
                badgeTop = "U",
                badgeBottom = "1",
                accentHex = "#009688",
                title = "单元1 Be 动词与寒暄",
                summary = "最基础：am / is / are 自我介绍与高频问候",
                sentences = listOf(
                    SentenceJson(
                        id = "u1_s1",
                        en = "I am Mike. How are you today?",
                        zh = "我是迈克。你今天过得怎么样？",
                        segments = listOf(
                            SegmentJson("I "),
                            SegmentJson("am", "g_be"),
                            SegmentJson(" Mike.\n"),
                            SegmentJson("How are you", "g_how_are_you"),
                            SegmentJson(" today?")
                        )
                    ),
                    SentenceJson(
                        id = "u1_s2",
                        en = "Nice to meet you. She is my friend Anna.",
                        zh = "很高兴认识你。她是我的朋友安娜。",
                        segments = listOf(
                            SegmentJson("Nice to meet you", "g_meet"),
                            SegmentJson(".\nShe "),
                            SegmentJson("is", "g_be"),
                            SegmentJson(" my friend Anna.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_be",
                        title = "am / is / are（be 动词）",
                        tag = "核心语法",
                        explanation = "第一人称单数 I 搭配 am，第三人称单数 he / she / it 搭配 is，you / we / they 搭配 are。口语中常缩写为 I'm / she's / you're。",
                        exampleEn = "I am ready, and she is on her way.",
                        exampleZh = "我准备好了，她也在路上了。"
                    ),
                    GrammarPointJson(
                        id = "g_how_are_you",
                        title = "How are you?",
                        tag = "高频寒暄",
                        explanation = "英语中最经典的问候句，常用来自然开启对话。常见地道回应有 Pretty good! / I'm doing great, thanks!",
                        exampleEn = "Hey Mike! How are you today?",
                        exampleZh = "嘿，迈克！你今天怎么样？"
                    ),
                    GrammarPointJson(
                        id = "g_meet",
                        title = "Nice to meet you",
                        tag = "礼貌表达",
                        explanation = "初次见面时的标准礼貌用语。如果是再次见面，改为 Nice to see you again。",
                        exampleEn = "Hi Emma, nice to meet you at last!",
                        exampleZh = "嗨，艾玛，终于见到你很高兴！"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u1_p1", "I'm doing great, thanks!", "我挺好的，谢谢！", "回应问候更自然"),
                    PhraseJson("u1_p2", "How's it going?", "最近过得怎么样？", "朋友间更随意的寒暄"),
                    PhraseJson("u1_p3", "Pleasure meeting you.", "很荣幸见到你。", "略微正式场合使用")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u1_q1",
                        type = "choice",
                        prompt = "选择正确的 be 动词：I ___ Mike.",
                        options = listOf("is", "am", "are", "be"),
                        answer = "am",
                        explanation = "主语是第一人称单数 I，必须搭配 am。",
                        grammarId = "g_be"
                    ),
                    QuizJson(
                        id = "u1_q2",
                        type = "choice",
                        prompt = "选择正确的 be 动词：She ___ my friend Anna.",
                        options = listOf("am", "are", "is", "be"),
                        answer = "is",
                        explanation = "第三人称单数 she 固定搭配 is。",
                        grammarId = "g_be"
                    ),
                    QuizJson(
                        id = "u1_q3",
                        type = "fill",
                        prompt = "填入合适的单词完成问候：___ are you today?",
                        answer = "How",
                        explanation = "How are you today? 表示“你今天过得怎么样？”。",
                        grammarId = "g_how_are_you"
                    )
                )
            ),
            UnitJson(
                id = "u2",
                badgeTop = "U",
                badgeBottom = "2",
                accentHex = "#008CB3",
                title = "单元2 日常寒暄与点单",
                summary = "入门：用礼貌请求表达需求与偏好",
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
                        explanation = "咖啡馆与餐厅最地道的点单句式，比 I want... 柔和礼貌很多。也可用 Can I have...?。",
                        exampleEn = "Could I get a medium Americano?",
                        exampleZh = "可以给我一杯中杯美式吗？"
                    ),
                    GrammarPointJson(
                        id = "g_please",
                        title = "句尾加 please",
                        tag = "社交礼仪",
                        explanation = "英文提出请求时在句尾加 please 并用逗号隔开，显得礼貌友好。",
                        exampleEn = "Less ice, please.",
                        exampleZh = "请少冰。"
                    ),
                    GrammarPointJson(
                        id = "g_here_togo",
                        title = "For here or to go?",
                        tag = "高频场景",
                        explanation = "美式英语里堂食用 for here，打包带走用 to go（英式常说 eat in or take away）。",
                        exampleEn = "I'll take it to go, thank you.",
                        exampleZh = "我打包带走，谢谢。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u2_p1", "Less ice, half sweet.", "少冰，半糖。", "调整饮品偏好"),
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
                        explanation = "在北美点餐场景中，to go 表示外带/打包。",
                        grammarId = "g_here_togo"
                    ),
                    QuizJson(
                        id = "u2_q2",
                        type = "fill",
                        prompt = "填出更礼貌的点单情态动词：___ I get a cappuccino, please?",
                        answer = "Could",
                        explanation = "Could I get...? 是最地道委婉的英文点单句型。",
                        grammarId = "g_could_get"
                    )
                )
            ),
            UnitJson(
                id = "u3",
                badgeTop = "U",
                badgeBottom = "3",
                accentHex = "#D97706",
                title = "单元3 一般现在时与问路",
                summary = "基础：日常习惯动词与实用指路句型",
                sentences = listOf(
                    SentenceJson(
                        id = "u3_s1",
                        en = "I work as a designer, and she lives nearby.",
                        zh = "我是一名设计师，她住在附近。",
                        segments = listOf(
                            SegmentJson("I "),
                            SegmentJson("work as", "g_present_simple"),
                            SegmentJson(" a designer,\nand she "),
                            SegmentJson("lives", "g_third_person_s"),
                            SegmentJson(" nearby.")
                        )
                    ),
                    SentenceJson(
                        id = "u3_s2",
                        en = "Excuse me, how do I get to the subway?",
                        zh = "打扰一下，去地铁站怎么走？",
                        segments = listOf(
                            SegmentJson("Excuse me", "g_excuse"),
                            SegmentJson(",\n"),
                            SegmentJson("how do I get to", "g_get_to"),
                            SegmentJson(" the subway?")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_present_simple",
                        title = "work as + 职业",
                        tag = "一般现在时",
                        explanation = "描述长期状态或职业习惯时使用一般现在时。固定搭配 work as + a/an + 职业。",
                        exampleEn = "He works as a software engineer.",
                        exampleZh = "他是一名软件工程师。"
                    ),
                    GrammarPointJson(
                        id = "g_third_person_s",
                        title = "第三人称单数加 -s",
                        tag = "核心语法",
                        explanation = "一般现在时中，主语是 he / she / it 等单数名词时，动词词尾通常要加 -s 或 -es（live → lives）。",
                        exampleEn = "She goes straight to work every day.",
                        exampleZh = "她每天直接去上班。"
                    ),
                    GrammarPointJson(
                        id = "g_excuse",
                        title = "Excuse me",
                        tag = "礼貌起手",
                        explanation = "向陌生人搭话或问路时先说 Excuse me，犯错道歉才用 Sorry。",
                        exampleEn = "Excuse me, is this seat taken?",
                        exampleZh = "请问这个座位有人吗？"
                    ),
                    GrammarPointJson(
                        id = "g_get_to",
                        title = "how do I get to + 地点?",
                        tag = "实用句型",
                        explanation = "询问去某地的路线，借助助动词 do 构成一般现在时疑问句。",
                        exampleEn = "Go straight and turn left at the corner.",
                        exampleZh = "直走，在拐角处左转。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u3_p1", "Go straight and turn left.", "直走然后左转。", "指路祈使句"),
                    PhraseJson("u3_p2", "It's within walking distance.", "步行就能到。", "表示距离很近"),
                    PhraseJson("u3_p3", "You can't miss it.", "位置很显眼，肯定找得到。", "常用补充")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u3_q1",
                        type = "choice",
                        prompt = "一般现在时中，填入正确的动词形式：She ___ near the park.",
                        options = listOf("live", "lives", "living", "is live"),
                        answer = "lives",
                        explanation = "主语是第三人称单数 she，一般现在时动词需要加 -s。",
                        grammarId = "g_third_person_s"
                    ),
                    QuizJson(
                        id = "u3_q2",
                        type = "fill",
                        prompt = "补全职业搭配：He works ___ an engineer.",
                        answer = "as",
                        explanation = "固定搭配 work as + 职业。",
                        grammarId = "g_present_simple"
                    ),
                    QuizJson(
                        id = "u3_q3",
                        type = "choice",
                        prompt = "想礼貌拦住路人问路，开头应该说：",
                        options = listOf("Excuse me", "Watch out", "Never mind", "No problem"),
                        answer = "Excuse me",
                        explanation = "引起陌生人注意或问路时使用 Excuse me 最礼貌。",
                        grammarId = "g_excuse"
                    )
                )
            ),
            UnitJson(
                id = "u4",
                badgeTop = "U",
                badgeBottom = "4",
                accentHex = "#0A56A6",
                title = "单元4 过去表达与周末计划",
                summary = "进阶：对比一般过去时 did 与将来打算 be going to",
                sentences = listOf(
                    SentenceJson(
                        id = "u4_s1",
                        en = "What did you do yesterday?",
                        zh = "你昨天做了什么？",
                        segments = listOf(
                            SegmentJson("What "),
                            SegmentJson("did you do", "g_past_did"),
                            SegmentJson("\nyesterday?")
                        )
                    ),
                    SentenceJson(
                        id = "u4_s2",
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
                        id = "g_past_did",
                        title = "What did you + 动词原形?",
                        tag = "一般过去时",
                        explanation = "询问过去发生的事时，用助动词 did 提前，后面的实义动词必须保持原形（do 而不是 did）。",
                        exampleEn = "Did you visit the museum last Sunday?",
                        exampleZh = "你上周日去参观博物馆了吗？"
                    ),
                    GrammarPointJson(
                        id = "g_going_to",
                        title = "be going to + 动词原形",
                        tag = "将来打算",
                        explanation = "表示“已经计划或打算做某事”。后面同样接动词原形（如 try / visit / swim）。",
                        exampleEn = "We're going to hike this Saturday.",
                        exampleZh = "我们打算这周六去徒步。"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u4_p1", "Are you free this weekend?", "你这周末有空吗？", "邀约前先确认时间"),
                    PhraseJson("u4_p2", "Sounds like a plan!", "听起来很棒，就这么定了！", "爽快答应邀约"),
                    PhraseJson("u4_p3", "Maybe next time.", "下次吧。", "委婉拒绝邀约")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u4_q1",
                        type = "fill",
                        prompt = "补全过去时疑问句：What ___ you do yesterday?",
                        answer = "did",
                        explanation = "询问昨天发生的事情用过去时助动词 did。",
                        grammarId = "g_past_did"
                    ),
                    QuizJson(
                        id = "u4_q2",
                        type = "choice",
                        prompt = "表示“我打算明天去游泳”，最准确的表达是：",
                        options = listOf(
                            "I'm going to swim tomorrow.",
                            "I go to swimming tomorrow.",
                            "I'm going swim tomorrow.",
                            "I am swim tomorrow."
                        ),
                        answer = "I'm going to swim tomorrow.",
                        explanation = "be going to + 动词原形 表示计划好的将来动作。",
                        grammarId = "g_going_to"
                    )
                )
            ),
            UnitJson(
                id = "u5",
                badgeTop = "U",
                badgeBottom = "5",
                accentHex = "#6D28D9",
                title = "单元5 连读与弱读",
                summary = "提升：听懂母语者自然语速与节奏的关键",
                sentences = listOf(
                    SentenceJson(
                        id = "u5_s1",
                        en = "What did you do yesterday?",
                        zh = "你昨天做了什么？（连读练习）",
                        segments = listOf(
                            SegmentJson("What did you", "g_linking"),
                            SegmentJson(" do "),
                            SegmentJson("yesterday?", "g_rhythm")
                        )
                    ),
                    SentenceJson(
                        id = "u5_s2",
                        en = "Pick it up before we leave.",
                        zh = "我们走之前把它捡起来。",
                        segments = listOf(
                            SegmentJson("Pick it up", "g_linking"),
                            SegmentJson("\nbefore we leave.")
                        )
                    )
                ),
                grammarPoints = listOf(
                    GrammarPointJson(
                        id = "g_linking",
                        title = "辅音 + 元音连读",
                        tag = "连读技巧",
                        explanation = "前一个词以辅音结尾、后一个词以元音开头时，两个词自然连在一起读。例如 Pick it up 听起来像 /pɪkɪtʌp/。",
                        exampleEn = "Pick it up → /pɪkɪtʌp/",
                        exampleZh = "连起来读像一个流畅的词"
                    ),
                    GrammarPointJson(
                        id = "g_rhythm",
                        title = "重读与弱读节奏",
                        tag = "语音节奏",
                        explanation = "英语是重音计时语言：实词（动词、名词）重读清晰，虚词（did, you, to, a）常弱读，这样听起来才自然地道。",
                        exampleEn = "What are you going to do?",
                        exampleZh = "实词重读，虚词轻读带过"
                    )
                ),
                phrases = listOf(
                    PhraseJson("u5_p1", "Check it out!", "快来看看！（连读 /tʃekɪtaʊt/）", "辅元连读高频口语"),
                    PhraseJson("u5_p2", "I'll think about it.", "我考虑一下。", "介词与代词自然弱读"),
                    PhraseJson("u5_p3", "Hold on a second.", "等一下。", "连续辅元连读练习")
                ),
                quizzes = listOf(
                    QuizJson(
                        id = "u5_q1",
                        type = "choice",
                        prompt = "下列哪一组短语最容易发生「辅音 + 元音」连读？",
                        options = listOf(
                            "Pick it up",
                            "Big cat",
                            "Go home",
                            "My book"
                        ),
                        answer = "Pick it up",
                        explanation = "pick(k) + it(ɪ) + up(ʌ) 都是辅音结尾接元音开头，连读最明显。",
                        grammarId = "g_linking"
                    ),
                    QuizJson(
                        id = "u5_q2",
                        type = "choice",
                        prompt = "自然语流中，句子里通常需要「重读」的是：",
                        options = listOf(
                            "名词和实义动词",
                            "介词和冠词",
                            "人称代词",
                            "所有单词一样响"
                        ),
                        answer = "名词和实义动词",
                        explanation = "英语里承载核心信息的实词重读，功能虚词弱读。",
                        grammarId = "g_rhythm"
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

package com.example.data

/**
 * 百练社区课程订阅配置。
 * 课程 JSON 由 PR 贡献者修改 [Wxjxpp/Bai-Lian/courses] 后通过 CI 自动发布，
 * 应用通过 jsDelivr CDN 加速拉取，用户不可修改此链接。
 */
object CourseSubscription {
    /** jsDelivr 加速的 GitHub raw 课程目录（index.json） */
    const val CATALOG_URL =
        "https://cdn.jsdelivr.net/gh/Wxjxpp/Bai-Lian@main/courses/index.json"

    /** 课程文件的基础 URL，index.json 中每个条目将拼接到此路径之后 */
    const val COURSES_BASE_URL =
        "https://cdn.jsdelivr.net/gh/Wxjxpp/Bai-Lian@main/courses/"
}

package com.example.data

/**
 * 百练社区课程订阅配置。
 * 课程 JSON 由 PR 贡献者修改 [Wxjxpp/Bai-Lian/courses] 后通过 CI 自动发布，
 * 应用通过 jsDelivr CDN 加速拉取，用户不可修改此链接。
 */
object CourseSubscription {
    /** jsDelivr 加速的 GitHub 课程目录（index.json） */
    const val CATALOG_URL =
        "https://cdn.jsdelivr.net/gh/Wxjxpp/Bai-Lian@main/courses/index.json"

    /** 课程文件的基础 URL（jsDelivr CDN 加速） */
    const val COURSES_BASE_URL =
        "https://cdn.jsdelivr.net/gh/Wxjxpp/Bai-Lian@main/courses/"

    /** GitHub Raw 源站目录（始终实时，避免 CDN 缓存导致目录滞后） */
    const val RAW_CATALOG_URL =
        "https://raw.githubusercontent.com/Wxjxpp/Bai-Lian/main/courses/index.json"

    /** GitHub Raw 课程文件兜底地址 */
    const val RAW_COURSES_BASE_URL =
        "https://raw.githubusercontent.com/Wxjxpp/Bai-Lian/main/courses/"
}

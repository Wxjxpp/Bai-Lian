package com.example.data

object CourseSubscription {
    const val CATALOG_URL =
        "https://cdn.jsdelivr.net/gh/pengwenhao600/Bai-Lian@main/courses/index.json"

    const val COURSES_BASE_URL =
        "https://cdn.jsdelivr.net/gh/pengwenhao600/Bai-Lian@main/courses/"

    // Fallback when the jsDelivr cache is stale or unreachable.
    const val CATALOG_FALLBACK_URL =
        "https://raw.githubusercontent.com/pengwenhao600/Bai-Lian/main/courses/index.json"

    const val COURSES_FALLBACK_BASE_URL =
        "https://raw.githubusercontent.com/pengwenhao600/Bai-Lian/main/courses/"
}

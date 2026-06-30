package com.example.bookmarks.model

/**
 * A discoverable article shown on the Discover screen. Saving one (tapping its bookmark
 * button) creates a [Bookmark] with the same [id], so saved-state lookups are a simple id check.
 */
data class Article(
    val id: Long,
    val title: String,
    val url: String,
    val source: String,
    val summary: String,
)

/** Builds the saved representation of this article. */
fun Article.toBookmark(): Bookmark = Bookmark(
    id = id,
    title = title,
    url = url,
    source = source,
)

/** Seed catalog backing the Discover screen. No network — these are static samples. */
val sampleArticles: List<Article> = listOf(
    Article(
        id = 1,
        title = "Compose performance best practices",
        url = "https://developer.android.com/develop/ui/compose/performance",
        source = "developer.android.com",
        summary = "Recomposition, stability, and the tools to find what's slowing your UI down.",
    ),
    Article(
        id = 2,
        title = "Guide to app architecture",
        url = "https://developer.android.com/topic/architecture",
        source = "developer.android.com",
        summary = "The recommended UI / domain / data layering for modern Android apps.",
    ),
    Article(
        id = 3,
        title = "Kotlin coroutines on Android",
        url = "https://developer.android.com/kotlin/coroutines",
        source = "developer.android.com",
        summary = "Structured concurrency for background work without callback spaghetti.",
    ),
    Article(
        id = 4,
        title = "Material 3 design for Compose",
        url = "https://developer.android.com/develop/ui/compose/designsystems/material3",
        source = "developer.android.com",
        summary = "Dynamic color, components, and theming with the Material 3 system.",
    ),
    Article(
        id = 5,
        title = "State and Jetpack Compose",
        url = "https://developer.android.com/develop/ui/compose/state",
        source = "developer.android.com",
        summary = "State hoisting, remember vs. rememberSaveable, and unidirectional data flow.",
    ),
    Article(
        id = 6,
        title = "Testing your Compose layout",
        url = "https://developer.android.com/develop/ui/compose/testing",
        source = "developer.android.com",
        summary = "Finders, actions, and assertions for reliable Compose UI tests.",
    ),
    Article(
        id = 7,
        title = "Navigation with Compose",
        url = "https://developer.android.com/develop/ui/compose/navigation",
        source = "developer.android.com",
        summary = "Defining destinations and moving between screens in a Compose app.",
    ),
    Article(
        id = 8,
        title = "Now in Android, episode roundup",
        url = "https://developer.android.com/series/now-in-android",
        source = "developer.android.com",
        summary = "A regular digest of platform releases, libraries, and best practices.",
    ),
    Article(
        id = 9,
        title = "Effective Kotlin: idiomatic patterns",
        url = "https://kotlinlang.org/docs/coding-conventions.html",
        source = "kotlinlang.org",
        summary = "Conventions that keep Kotlin code concise, safe, and readable.",
    ),
)

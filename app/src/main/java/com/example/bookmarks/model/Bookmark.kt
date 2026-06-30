package com.example.bookmarks.model

/**
 * A single saved article. Held entirely in memory for now (see [com.example.bookmarks.BookmarksViewModel]).
 */
data class Bookmark(
    val id: Long,
    val title: String,
    val url: String,
    val source: String = "",
    val note: String = "",
    val isRead: Boolean = false,
    val isArchived: Boolean = false,
)

/** Seed data used to populate the list on first launch. */
val sampleBookmarks: List<Bookmark> = listOf(
    Bookmark(
        id = 1,
        title = "Now in Android: Compose performance",
        url = "https://developer.android.com/develop/ui/compose/performance",
    ),
    Bookmark(
        id = 2,
        title = "Architecture: a guide to app architecture",
        url = "https://developer.android.com/topic/architecture",
        note = "Re-read the UI layer section before refactoring.",
    ),
    Bookmark(
        id = 3,
        title = "Kotlin coroutines on Android",
        url = "https://developer.android.com/kotlin/coroutines",
        isRead = true,
    ),
    Bookmark(
        id = 4,
        title = "Material 3 design for Compose",
        url = "https://developer.android.com/develop/ui/compose/designsystems/material3",
    ),
    Bookmark(
        id = 5,
        title = "State and Jetpack Compose",
        url = "https://developer.android.com/develop/ui/compose/state",
        note = "Good explanation of remember vs. rememberSaveable.",
        isRead = true,
    ),
    Bookmark(
        id = 6,
        title = "Testing your Compose layout",
        url = "https://developer.android.com/develop/ui/compose/testing",
        isArchived = true,
    ),
)

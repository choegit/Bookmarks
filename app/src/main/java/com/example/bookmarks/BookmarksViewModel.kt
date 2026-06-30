package com.example.bookmarks

import androidx.lifecycle.ViewModel
import com.example.bookmarks.model.Article
import com.example.bookmarks.model.Bookmark
import com.example.bookmarks.model.sampleArticles
import com.example.bookmarks.model.toBookmark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Immutable snapshot the UI renders from.
 *
 * [bookmarks] is already filtered for display: archived items are only included when
 * [archivedVisible] is true.
 */
data class BookmarksUiState(
    val bookmarks: List<Bookmark> = emptyList(),
    val archivedVisible: Boolean = false,
    val selectionMode: Boolean = false,
    val selectedIds: Set<Long> = emptySet(),
    val editingNoteFor: Long? = null,
    val showAddDialog: Boolean = false,
) {
    val selectedCount: Int get() = selectedIds.size

    /** True when every currently visible bookmark is selected. */
    val allSelected: Boolean
        get() = bookmarks.isNotEmpty() && selectedIds.containsAll(bookmarks.map { it.id })
}

/** A Discover-screen entry: an article plus whether it is currently saved. */
data class DiscoverItem(
    val article: Article,
    val isSaved: Boolean,
)

/**
 * Single shared, in-memory store for the whole library. Backs both the Discover screen
 * (the static [catalog]) and the Bookmarks screen (the user's [bookmarks]). One instance is
 * scoped to the activity so a bookmark toggled in Discover shows up in Bookmarks and vice versa.
 *
 * State resets on process death — there is no persistence layer by design.
 */
class BookmarksViewModel(
    initial: List<Bookmark> = emptyList(),
    private val catalog: List<Article> = sampleArticles,
) : ViewModel() {

    private val bookmarks = MutableStateFlow(initial)
    private val archivedVisible = MutableStateFlow(false)
    private val selectionMode = MutableStateFlow(false)
    private val selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    private val editingNoteFor = MutableStateFlow<Long?>(null)
    private val showAddDialog = MutableStateFlow(false)

    // Articles the user added by URL. Surfaced on Discover alongside the static [catalog], and kept
    // even after un-bookmarking so they remain discoverable.
    private val userArticles = MutableStateFlow<List<Article>>(emptyList())

    // Ids for user-added bookmarks, kept above any catalog/initial id so they never collide.
    private var nextBookmarkId: Long =
        ((catalog.map { it.id } + initial.map { it.id }).maxOrNull() ?: 0L) + 1

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()

    private val _discoverState = MutableStateFlow(buildDiscover())
    val discoverState: StateFlow<List<DiscoverItem>> = _discoverState.asStateFlow()

    private fun buildDiscover(): List<DiscoverItem> {
        val savedIds = bookmarks.value.map { it.id }.toSet()
        // User-added articles appear first (most recent), then the curated catalog. They persist
        // here even when un-bookmarked, mirroring how catalog articles stay after un-saving.
        return (userArticles.value + catalog).map { DiscoverItem(it, isSaved = it.id in savedIds) }
    }

    private fun buildState(): BookmarksUiState {
        val visible = bookmarks.value.filter { archivedVisible.value || !it.isArchived }
        // Drop selections that point at items no longer visible (e.g. deleted or hidden).
        val visibleIds = visible.map { it.id }.toSet()
        val prunedSelection = selectedIds.value.intersect(visibleIds)
        if (prunedSelection != selectedIds.value) selectedIds.value = prunedSelection

        // An empty selection is never a valid selection-mode state, so leave the mode when the
        // last item is deselected or pruned away (otherwise a zero-selection toolbar would show).
        val inSelectionMode = selectionMode.value && prunedSelection.isNotEmpty()
        if (inSelectionMode != selectionMode.value) selectionMode.value = inSelectionMode

        // Don't keep the note editor open for a bookmark that has since been removed.
        val editing = editingNoteFor.value?.takeIf { id -> bookmarks.value.any { it.id == id } }
        if (editing != editingNoteFor.value) editingNoteFor.value = editing

        return BookmarksUiState(
            bookmarks = visible,
            archivedVisible = archivedVisible.value,
            selectionMode = inSelectionMode,
            selectedIds = prunedSelection,
            editingNoteFor = editing,
            showAddDialog = showAddDialog.value,
        )
    }

    private fun refresh() {
        _uiState.value = buildState()
        _discoverState.value = buildDiscover()
    }

    // --- Discover ---

    /** Saves [article] as a bookmark, or removes it if already saved. */
    fun toggleBookmark(article: Article) {
        bookmarks.update { list ->
            if (list.any { it.id == article.id }) list.filterNot { it.id == article.id }
            else list + article.toBookmark()
        }
        refresh()
    }

    // --- Add by URL ---

    fun openAddDialog() {
        showAddDialog.value = true
        refresh()
    }

    fun dismissAddDialog() {
        showAddDialog.value = false
        refresh()
    }

    /**
     * Creates a bookmark from a user-entered [url] and [title] and shows it at the top of the list.
     * The URL is normalized (a missing scheme defaults to https) and the source is derived from it.
     */
    fun addBookmark(url: String, title: String) {
        val normalizedUrl = normalizeUrl(url.trim())
        val article = Article(
            id = nextBookmarkId++,
            title = title.trim(),
            url = normalizedUrl,
            source = hostOf(normalizedUrl),
            summary = "",
        )
        // Register it as a discoverable article and as a saved bookmark.
        userArticles.update { listOf(article) + it }
        bookmarks.update { listOf(article.toBookmark()) + it }
        showAddDialog.value = false
        refresh()
    }

    private fun normalizeUrl(raw: String): String =
        if (raw.contains("://")) raw else "https://$raw"

    private fun hostOf(url: String): String =
        url.substringAfter("://").substringBefore("/").removePrefix("www.")

    // --- Archived visibility ---

    fun toggleArchivedVisible() {
        archivedVisible.update { !it }
        refresh()
    }

    // --- Notes ---

    fun openNoteEditor(id: Long) {
        editingNoteFor.value = id
        refresh()
    }

    fun dismissNoteEditor() {
        editingNoteFor.value = null
        refresh()
    }

    fun saveNote(id: Long, text: String) {
        bookmarks.update { list ->
            list.map { if (it.id == id) it.copy(note = text.trim()) else it }
        }
        editingNoteFor.value = null
        refresh()
    }

    // --- Selection ---

    fun enterSelectionMode(id: Long) {
        selectionMode.value = true
        selectedIds.value = selectedIds.value + id
        refresh()
    }

    fun toggleSelection(id: Long) {
        selectedIds.update { if (id in it) it - id else it + id }
        refresh()
    }

    fun selectAll() {
        selectedIds.value = _uiState.value.bookmarks.map { it.id }.toSet()
        refresh()
    }

    fun clearSelection() {
        selectionMode.value = false
        selectedIds.value = emptySet()
        refresh()
    }

    // --- Bulk actions (operate on the current selection, then exit selection mode) ---

    fun deleteSelected() {
        val ids = selectedIds.value
        bookmarks.update { list -> list.filterNot { it.id in ids } }
        clearSelection()
    }

    fun archiveSelected() {
        val ids = selectedIds.value
        bookmarks.update { list ->
            list.map { if (it.id in ids) it.copy(isArchived = true) else it }
        }
        clearSelection()
    }

    fun unarchiveSelected() {
        val ids = selectedIds.value
        bookmarks.update { list ->
            list.map { if (it.id in ids) it.copy(isArchived = false) else it }
        }
        clearSelection()
    }

    fun markSelectedRead(read: Boolean) {
        val ids = selectedIds.value
        bookmarks.update { list ->
            list.map { if (it.id in ids) it.copy(isRead = read) else it }
        }
        clearSelection()
    }
}

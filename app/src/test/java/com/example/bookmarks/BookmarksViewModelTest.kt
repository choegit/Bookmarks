package com.example.bookmarks

import com.example.bookmarks.model.Article
import com.example.bookmarks.model.Bookmark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarksViewModelTest {

    private fun vm(vararg bookmarks: Bookmark) = BookmarksViewModel(initial = bookmarks.toList())

    private fun article(id: Long) =
        Article(id = id, title = "A$id", url = "https://example.com/a$id", source = "example.com", summary = "S$id")

    private fun sample(
        id: Long,
        read: Boolean = false,
        archived: Boolean = false,
        note: String = "",
    ) = Bookmark(id = id, title = "T$id", url = "https://example.com/$id", note = note, isRead = read, isArchived = archived)

    @Test
    fun saveNote_updatesNote_andClosesEditor() {
        val vm = vm(sample(1))
        vm.openNoteEditor(1)
        assertEquals(1L, vm.uiState.value.editingNoteFor)

        vm.saveNote(1, "  remember this  ")

        assertEquals("remember this", vm.uiState.value.bookmarks.first { it.id == 1L }.note)
        assertEquals(null, vm.uiState.value.editingNoteFor)
    }

    @Test
    fun deleteSelected_removesItems_andExitsSelection() {
        val vm = vm(sample(1), sample(2), sample(3))
        vm.enterSelectionMode(1)
        vm.toggleSelection(3)
        assertTrue(vm.uiState.value.selectionMode)

        vm.deleteSelected()

        assertEquals(listOf(2L), vm.uiState.value.bookmarks.map { it.id })
        assertFalse(vm.uiState.value.selectionMode)
        assertTrue(vm.uiState.value.selectedIds.isEmpty())
    }

    @Test
    fun archiveSelected_hidesFromMainList_butVisibleWhenArchivedShown() {
        val vm = vm(sample(1), sample(2))
        vm.enterSelectionMode(1)

        vm.archiveSelected()

        assertEquals(listOf(2L), vm.uiState.value.bookmarks.map { it.id })

        vm.toggleArchivedVisible()
        assertEquals(listOf(1L, 2L), vm.uiState.value.bookmarks.map { it.id })
    }

    @Test
    fun unarchiveSelected_restoresToMainList() {
        val vm = vm(sample(1, archived = true), sample(2))
        vm.toggleArchivedVisible()
        vm.enterSelectionMode(1)

        vm.unarchiveSelected()

        vm.toggleArchivedVisible() // hide archived again
        assertEquals(listOf(1L, 2L), vm.uiState.value.bookmarks.map { it.id })
    }

    @Test
    fun markSelectedRead_flipsFlag() {
        val vm = vm(sample(1), sample(2, read = true))
        vm.enterSelectionMode(1)
        vm.toggleSelection(2)

        vm.markSelectedRead(true)
        assertTrue(vm.uiState.value.bookmarks.all { it.isRead })
    }

    @Test
    fun selectAll_selectsEveryVisibleItem() {
        val vm = vm(sample(1), sample(2), sample(3, archived = true))
        vm.enterSelectionMode(1)

        vm.selectAll()

        // Archived item is not visible, so it is not selected.
        assertEquals(setOf(1L, 2L), vm.uiState.value.selectedIds)
        assertTrue(vm.uiState.value.allSelected)
    }

    @Test
    fun deletingHiddenSelectionViaArchive_prunesStaleSelection() {
        val vm = vm(sample(1), sample(2))
        vm.enterSelectionMode(1)
        vm.toggleSelection(2)
        vm.archiveSelected() // both archived -> hidden -> selection cleared by clearSelection

        // After archiving, main list is empty and nothing is selected.
        assertTrue(vm.uiState.value.bookmarks.isEmpty())
        assertTrue(vm.uiState.value.selectedIds.isEmpty())
    }

    @Test
    fun deselectingLastItem_exitsSelectionMode() {
        val vm = vm(sample(1), sample(2))
        vm.enterSelectionMode(1)
        vm.toggleSelection(2)
        assertTrue(vm.uiState.value.selectionMode)

        vm.toggleSelection(1)
        vm.toggleSelection(2) // selection now empty

        assertTrue(vm.uiState.value.selectedIds.isEmpty())
        assertFalse(vm.uiState.value.selectionMode)
    }

    @Test
    fun removingBookmarkWhileEditingNote_closesEditor() {
        val a = article(1)
        val vm = BookmarksViewModel(initial = emptyList(), catalog = listOf(a))
        vm.toggleBookmark(a)
        vm.openNoteEditor(1)
        assertEquals(1L, vm.uiState.value.editingNoteFor)

        vm.toggleBookmark(a) // removes the bookmark whose note editor is open

        assertEquals(null, vm.uiState.value.editingNoteFor)
    }

    // --- Discover ---

    @Test
    fun toggleBookmark_addsThenRemoves_fromSavedList() {
        val a = article(1)
        val vm = BookmarksViewModel(initial = emptyList(), catalog = listOf(a))

        vm.toggleBookmark(a)
        assertEquals(listOf(1L), vm.uiState.value.bookmarks.map { it.id })

        vm.toggleBookmark(a)
        assertTrue(vm.uiState.value.bookmarks.isEmpty())
    }

    @Test
    fun discoverState_reportsSaved_andFlipsWhenBookmarkRemoved() {
        val a1 = article(1)
        val a2 = article(2)
        val vm = BookmarksViewModel(initial = emptyList(), catalog = listOf(a1, a2))

        // Nothing saved initially.
        assertTrue(vm.discoverState.value.none { it.isSaved })

        vm.toggleBookmark(a1)
        assertEquals(setOf(1L), vm.discoverState.value.filter { it.isSaved }.map { it.article.id }.toSet())

        // Removing the saved bookmark on the Bookmarks screen flips Discover back to unsaved.
        vm.enterSelectionMode(1)
        vm.deleteSelected()
        assertTrue(vm.discoverState.value.none { it.isSaved })
    }

    // --- Add by URL ---

    @Test
    fun addBookmark_prependsBookmark_withTrimmedFields() {
        val vm = BookmarksViewModel(initial = emptyList(), catalog = emptyList())

        vm.addBookmark(url = "  https://example.com/post  ", title = "  My post  ")

        val first = vm.uiState.value.bookmarks.first()
        assertEquals("My post", first.title)
        assertEquals("https://example.com/post", first.url)
        assertEquals("example.com", first.source)
    }

    @Test
    fun addBookmark_defaultsMissingSchemeToHttps_andStripsWww() {
        val vm = BookmarksViewModel(initial = emptyList(), catalog = emptyList())

        vm.addBookmark(url = "www.example.com/x", title = "T")

        val first = vm.uiState.value.bookmarks.first()
        assertEquals("https://www.example.com/x", first.url)
        assertEquals("example.com", first.source)
    }

    @Test
    fun addBookmark_usesIdAboveCatalog_andClosesDialog() {
        val vm = BookmarksViewModel(initial = emptyList(), catalog = listOf(article(5)))
        vm.openAddDialog()
        assertTrue(vm.uiState.value.showAddDialog)

        vm.addBookmark(url = "example.com", title = "T")

        assertEquals(6L, vm.uiState.value.bookmarks.first().id) // above catalog max id (5)
        assertFalse(vm.uiState.value.showAddDialog)
    }

    @Test
    fun addedArticle_appearsInDiscover_andSurvivesUnbookmarking() {
        val vm = BookmarksViewModel(initial = emptyList(), catalog = emptyList())
        vm.addBookmark(url = "https://example.com/post", title = "My post")

        // Shows in Discover, marked saved.
        val item = vm.discoverState.value.single { it.article.url == "https://example.com/post" }
        assertTrue(item.isSaved)

        // Un-bookmarking it keeps it in Discover, now unsaved.
        vm.toggleBookmark(item.article)
        val after = vm.discoverState.value.single { it.article.url == "https://example.com/post" }
        assertFalse(after.isSaved)
        assertTrue(vm.uiState.value.bookmarks.isEmpty())
    }

    @Test
    fun dismissAddDialog_closesWithoutAdding() {
        val vm = BookmarksViewModel(initial = emptyList(), catalog = emptyList())
        vm.openAddDialog()

        vm.dismissAddDialog()

        assertFalse(vm.uiState.value.showAddDialog)
        assertTrue(vm.uiState.value.bookmarks.isEmpty())
    }

    @Test
    fun noteSurvives_onArticleSavedFromDiscover() {
        val a = article(1)
        val vm = BookmarksViewModel(initial = emptyList(), catalog = listOf(a))
        vm.toggleBookmark(a)

        vm.saveNote(1, "remember this")

        assertEquals("remember this", vm.uiState.value.bookmarks.first { it.id == 1L }.note)
        // Re-saving the same article must not wipe the existing note (toggle off then on would,
        // which is expected — but a no-op refresh keeps it).
        assertEquals(1, vm.uiState.value.bookmarks.size)
    }
}

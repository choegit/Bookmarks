package com.example.bookmarks.ui.bookmarks

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookmarks.BookmarksUiState
import com.example.bookmarks.BookmarksViewModel
import com.example.bookmarks.R
import com.example.bookmarks.model.Bookmark
import com.example.bookmarks.model.sampleBookmarks
import com.example.bookmarks.ui.openArticle
import com.example.bookmarks.ui.theme.BookmarksTheme

@Composable
fun BookmarksScreen(
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    BookmarksScreen(
        state = state,
        modifier = modifier,
        onToggleArchived = viewModel::toggleArchivedVisible,
        onRowClick = { bookmark ->
            if (state.selectionMode) viewModel.toggleSelection(bookmark.id)
            else openArticle(context, bookmark.url)
        },
        onRowLongClick = { bookmark -> viewModel.enterSelectionMode(bookmark.id) },
        onEditNote = { bookmark -> viewModel.openNoteEditor(bookmark.id) },
        onCloseSelection = viewModel::clearSelection,
        onSelectAll = viewModel::selectAll,
        onDelete = viewModel::deleteSelected,
        onArchive = viewModel::archiveSelected,
        onUnarchive = viewModel::unarchiveSelected,
        onMarkRead = { viewModel.markSelectedRead(true) },
        onMarkUnread = { viewModel.markSelectedRead(false) },
        onSaveNote = viewModel::saveNote,
        onDismissNote = viewModel::dismissNoteEditor,
        onOpenAddDialog = viewModel::openAddDialog,
        onDismissAddDialog = viewModel::dismissAddDialog,
        onAddBookmark = viewModel::addBookmark,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookmarksScreen(
    state: BookmarksUiState,
    modifier: Modifier = Modifier,
    onToggleArchived: () -> Unit = {},
    onRowClick: (Bookmark) -> Unit = {},
    onRowLongClick: (Bookmark) -> Unit = {},
    onEditNote: (Bookmark) -> Unit = {},
    onCloseSelection: () -> Unit = {},
    onSelectAll: () -> Unit = {},
    onDelete: () -> Unit = {},
    onArchive: () -> Unit = {},
    onUnarchive: () -> Unit = {},
    onMarkRead: () -> Unit = {},
    onMarkUnread: () -> Unit = {},
    onSaveNote: (Long, String) -> Unit = { _, _ -> },
    onDismissNote: () -> Unit = {},
    onOpenAddDialog: () -> Unit = {},
    onDismissAddDialog: () -> Unit = {},
    onAddBookmark: (String, String) -> Unit = { _, _ -> },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (!state.selectionMode) {
                FloatingActionButton(onClick = onOpenAddDialog) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_bookmark))
                }
            }
        },
        topBar = {
            if (state.selectionMode) {
                SelectionTopBar(
                    selectedCount = state.selectedCount,
                    onClose = onCloseSelection,
                    onSelectAll = onSelectAll,
                    onDelete = onDelete,
                    onArchive = onArchive,
                    onUnarchive = onUnarchive,
                    onMarkRead = onMarkRead,
                    onMarkUnread = onMarkUnread,
                )
            } else {
                MainTopBar(
                    archivedVisible = state.archivedVisible,
                    onToggleArchived = onToggleArchived,
                )
            }
        },
    ) { innerPadding ->
        if (state.bookmarks.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(stringResource(R.string.bookmarks_empty), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                items(state.bookmarks, key = { it.id }) { bookmark ->
                    BookmarkRow(
                        bookmark = bookmark,
                        selectionMode = state.selectionMode,
                        selected = bookmark.id in state.selectedIds,
                        onClick = { onRowClick(bookmark) },
                        onLongClick = { onRowLongClick(bookmark) },
                        onEditNote = { onEditNote(bookmark) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    state.editingNoteFor?.let { id ->
        val bookmark = state.bookmarks.firstOrNull { it.id == id }
        if (bookmark != null) {
            NoteEditorDialog(
                bookmark = bookmark,
                onSave = { text -> onSaveNote(id, text) },
                onDismiss = onDismissNote,
            )
        }
    }

    if (state.showAddDialog) {
        AddBookmarkDialog(
            onAdd = onAddBookmark,
            onDismiss = onDismissAddDialog,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTopBar(
    archivedVisible: Boolean,
    onToggleArchived: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text(stringResource(R.string.bookmarks_title)) },
        actions = {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = null)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                val label = if (archivedVisible) R.string.action_hide_archived else R.string.action_show_archived
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    onClick = {
                        menuOpen = false
                        onToggleArchived()
                    },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    onMarkRead: () -> Unit,
    onMarkUnread: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close_selection))
            }
        },
        title = { Text(stringResource(R.string.selected_count, selectedCount)) },
        actions = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete))
            }
            IconButton(onClick = onArchive) {
                Icon(Icons.Default.Archive, contentDescription = stringResource(R.string.action_archive))
            }
            IconButton(onClick = onSelectAll) {
                Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.action_select_all))
            }
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = null)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_mark_read)) },
                    leadingIcon = { Icon(Icons.Default.Done, contentDescription = null) },
                    onClick = { menuOpen = false; onMarkRead() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_mark_unread)) },
                    onClick = { menuOpen = false; onMarkUnread() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_unarchive)) },
                    leadingIcon = { Icon(Icons.Default.Unarchive, contentDescription = null) },
                    onClick = { menuOpen = false; onUnarchive() },
                )
            }
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BookmarkRow(
    bookmark: Bookmark,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onEditNote: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectionMode) {
            Checkbox(checked = selected, onCheckedChange = { onClick() })
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = if (selectionMode) 8.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = bookmark.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = bookmark.url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val noteText = bookmark.note.ifBlank { stringResource(R.string.note_hint) }
            Text(
                text = noteText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (bookmark.note.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (bookmark.isRead || bookmark.isArchived) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (bookmark.isRead) Badge(stringResource(R.string.badge_read))
                    if (bookmark.isArchived) Badge(stringResource(R.string.badge_archived))
                }
            }
        }
        if (!selectionMode) {
            IconButton(onClick = onEditNote) {
                Icon(
                    imageVector = if (bookmark.note.isBlank()) Icons.AutoMirrored.Filled.NoteAdd else Icons.Default.EditNote,
                    contentDescription = stringResource(R.string.action_edit_note),
                )
            }
        }
    }
}

@Composable
private fun Badge(label: String) {
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(),
    )
}

@Composable
private fun NoteEditorDialog(
    bookmark: Bookmark,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable(bookmark.id) { mutableStateOf(bookmark.note) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.note_dialog_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.note_dialog_field_label)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) {
                Text(stringResource(R.string.note_dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.note_dialog_cancel))
            }
        },
    )
}

@Composable
private fun AddBookmarkDialog(
    onAdd: (url: String, title: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var url by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    val canSave = url.isNotBlank() && title.isNotBlank()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.add_dialog_url_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.add_dialog_title_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(url, title) }, enabled = canSave) {
                Text(stringResource(R.string.add_dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.note_dialog_cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun BookmarksScreenPreview() {
    BookmarksTheme {
        BookmarksScreen(state = BookmarksUiState(bookmarks = sampleBookmarks.filterNot { it.isArchived }))
    }
}

@Preview(showBackground = true)
@Composable
private fun BookmarksScreenSelectionPreview() {
    BookmarksTheme {
        BookmarksScreen(
            state = BookmarksUiState(
                bookmarks = sampleBookmarks.filterNot { it.isArchived },
                selectionMode = true,
                selectedIds = setOf(1, 3),
            ),
        )
    }
}

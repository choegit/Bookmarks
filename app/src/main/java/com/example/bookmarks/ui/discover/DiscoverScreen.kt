package com.example.bookmarks.ui.discover

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookmarks.BookmarksViewModel
import com.example.bookmarks.DiscoverItem
import com.example.bookmarks.R
import com.example.bookmarks.model.Article
import com.example.bookmarks.model.sampleArticles
import com.example.bookmarks.ui.openArticle
import com.example.bookmarks.ui.theme.BookmarksTheme

@Composable
fun DiscoverScreen(
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = viewModel(),
) {
    val items by viewModel.discoverState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    DiscoverScreen(
        items = items,
        modifier = modifier,
        onOpenArticle = { article -> openArticle(context, article.url) },
        onToggleBookmark = viewModel::toggleBookmark,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverScreen(
    items: List<DiscoverItem>,
    modifier: Modifier = Modifier,
    onOpenArticle: (Article) -> Unit = {},
    onToggleBookmark: (Article) -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.discover_title)) }) },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            items(items, key = { it.article.id }) { item ->
                DiscoverRow(
                    item = item,
                    onOpen = { onOpenArticle(item.article) },
                    onToggleBookmark = { onToggleBookmark(item.article) },
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun DiscoverRow(
    item: DiscoverItem,
    onOpen: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    val article = item.article
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = article.source,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (article.summary.isNotBlank()) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onToggleBookmark) {
            Icon(
                imageVector = if (item.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = stringResource(
                    if (item.isSaved) R.string.action_remove_bookmark else R.string.action_add_bookmark
                ),
                tint = if (item.isSaved) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiscoverScreenPreview() {
    BookmarksTheme {
        DiscoverScreen(
            items = sampleArticles.mapIndexed { index, article ->
                DiscoverItem(article, isSaved = index % 3 == 0)
            },
        )
    }
}

package com.example.bookmarks.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bookmarks.BookmarksViewModel
import com.example.bookmarks.R
import com.example.bookmarks.ui.bookmarks.BookmarksScreen
import com.example.bookmarks.ui.discover.DiscoverScreen

private enum class Tab(val labelRes: Int, val icon: ImageVector) {
    Discover(R.string.tab_discover, Icons.Filled.Explore),
    Bookmarks(R.string.tab_bookmarks, Icons.Filled.Bookmarks),
}

/**
 * App shell hosting the Discover and Bookmarks screens under a bottom navigation bar.
 *
 * Both screens are handed the same activity-scoped [BookmarksViewModel], so saving a bookmark in
 * Discover is immediately reflected in Bookmarks (and vice versa).
 */
@Composable
fun LibraryApp(
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = viewModel(),
) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                Tab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (Tab.entries[selected]) {
            Tab.Discover -> DiscoverScreen(modifier = contentModifier, viewModel = viewModel)
            Tab.Bookmarks -> BookmarksScreen(modifier = contentModifier, viewModel = viewModel)
        }
    }
}

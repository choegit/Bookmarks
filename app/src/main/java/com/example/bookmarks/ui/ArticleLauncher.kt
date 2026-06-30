package com.example.bookmarks.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.bookmarks.R

/** Opens [url] in the user's browser (or any app that handles the link). */
fun openArticle(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        Toast.makeText(context, R.string.error_open_article, Toast.LENGTH_SHORT).show()
    }
}

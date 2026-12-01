package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkRemove
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.Bookmark
import com.example.ui.components.MaqamatStateView
import com.example.ui.components.ShareHelper

private enum class BookmarkFilter(val label: String) {
  ALL("الكل"),
  POSTS("المقالات"),
  WEB("صفحات الموقع"),
}

@Composable
fun BookmarksScreen(
  bookmarks: List<Bookmark>,
  onOpenBookmark: (Bookmark) -> Unit,
  onRemoveBookmark: (String) -> Unit,
  onBrowseSite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var filter by remember { mutableStateOf(BookmarkFilter.ALL) }

  val filteredBookmarks =
    remember(bookmarks, filter) {
      when (filter) {
        BookmarkFilter.ALL -> bookmarks
        BookmarkFilter.POSTS -> bookmarks.filter { it.sourceType == "POST" }
        BookmarkFilter.WEB -> bookmarks.filter { it.sourceType == "WEB" }
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
      Text(
        text = stringResource(R.string.nav_bookmarks),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 8.dp),
      )

      if (bookmarks.isEmpty()) {
        MaqamatStateView(
          icon = Icons.Filled.Bookmarks,
          title = stringResource(R.string.bookmarks_empty_title),
          subtitle = stringResource(R.string.bookmarks_empty_subtitle),
          primaryActionLabel = "تصفح الموقع الآن",
          onPrimaryAction = onBrowseSite,
          primaryActionTag = "bookmarks_browse_site_button",
        )
      } else {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(BookmarkFilter.entries) { item ->
            FilterChip(
              selected = filter == item,
              onClick = { filter = item },
              label = { Text(item.label) },
              modifier = Modifier.testTag("bookmark_filter_${item.name.lowercase()}"),
            )
          }
        }

        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize().testTag("bookmarks_list"),
        ) {
          items(filteredBookmarks, key = { it.url }) { bookmark ->
            Card(
              shape = MaterialTheme.shapes.medium,
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                ),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(MaterialTheme.shapes.medium)
                  .clickable { onOpenBookmark(bookmark) }
                  .testTag("bookmark_card_${bookmark.url.hashCode()}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (!bookmark.thumbnailUrl.isNullOrBlank()) {
                  AsyncImage(
                    model = bookmark.thumbnailUrl,
                    contentDescription = bookmark.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                } else {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Language,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(14.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                  ) {
                    Text(
                      text = if (bookmark.sourceType == "POST") "مقال" else "صفحة موقع",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (bookmark.excerpt.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = bookmark.excerpt,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  IconButton(
                    onClick = {
                      ShareHelper.shareLink(context, bookmark.title, bookmark.url)
                    },
                    modifier = Modifier.testTag("bookmark_share_${bookmark.url.hashCode()}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Share,
                      contentDescription = stringResource(R.string.action_share),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(
                    onClick = { onRemoveBookmark(bookmark.url) },
                    modifier = Modifier.testTag("bookmark_delete_${bookmark.url.hashCode()}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.BookmarkRemove,
                      contentDescription = stringResource(R.string.action_unbookmark),
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

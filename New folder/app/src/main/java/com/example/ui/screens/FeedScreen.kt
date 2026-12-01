package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.formatArabicDate
import com.example.domain.Article
import com.example.ui.components.MaqamatStateView
import com.example.ui.viewmodel.FeedUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
  feedState: FeedUiState,
  searchQuery: String,
  selectedCategory: String?,
  bookmarkedUrls: Set<String>,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelected: (String?) -> Unit,
  onRefresh: () -> Unit,
  onArticleClick: (Article) -> Unit,
  onToggleBookmark: (Article) -> Unit,
  onOpenWebTab: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
      when (feedState) {
        FeedUiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "جاري تحميل المقالات...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is FeedUiState.Error -> {
          MaqamatStateView(
            icon = Icons.Filled.CloudOff,
            title = stringResource(R.string.articles_empty_title),
            subtitle = feedState.message,
            primaryActionLabel = stringResource(R.string.action_retry),
            onPrimaryAction = onRefresh,
            primaryActionTag = "feed_retry_button",
            secondaryActionLabel = stringResource(R.string.action_open_in_site),
            onSecondaryAction = onOpenWebTab,
            secondaryActionTag = "feed_open_site_button",
          )
        }
        is FeedUiState.Success -> {
          PullToRefreshBox(
            isRefreshing = feedState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
          ) {
            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("feed_article_list"),
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              item(key = "hero_banner") {
                FeedHeroBanner(
                  title = feedState.meta.title,
                  subtitle = feedState.meta.subtitle,
                  onOpenSiteClick = onOpenWebTab,
                )
              }

              if (feedState.isFromCache) {
                item(key = "cache_notice") {
                  Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "تعرض المقالات المحفوظة مؤقتاً (وضع عدم الاتصال)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                      )
                    }
                  }
                }
              }

              item(key = "search_bar") {
                OutlinedTextField(
                  value = searchQuery,
                  onValueChange = onSearchQueryChange,
                  placeholder = { Text(stringResource(R.string.search_posts_hint)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.Search,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  },
                  trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                      IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("feed_clear_search"),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Clear,
                          contentDescription = "مسح البحث",
                        )
                      }
                    }
                  },
                  singleLine = true,
                  shape = RoundedCornerShape(16.dp),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                      unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                      focusedBorderColor = MaterialTheme.colorScheme.primary,
                      unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                  modifier = Modifier.fillMaxWidth().testTag("feed_search_input"),
                )
              }

              if (feedState.meta.categories.isNotEmpty()) {
                item(key = "category_chips") {
                  LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    item(key = "all_cat") {
                      FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text(stringResource(R.string.all_categories)) },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                          ),
                        modifier = Modifier.testTag("category_chip_all"),
                      )
                    }
                    items(feedState.meta.categories, key = { it }) { cat ->
                      FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategorySelected(cat) },
                        label = { Text(cat) },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                          ),
                        modifier = Modifier.testTag("category_chip_$cat"),
                      )
                    }
                  }
                }
              }

              if (feedState.articles.isEmpty()) {
                item(key = "empty_feed") {
                  Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                    MaqamatStateView(
                      icon = Icons.Filled.Article,
                      title = stringResource(R.string.articles_empty_title),
                      subtitle = stringResource(R.string.articles_empty_subtitle),
                      primaryActionLabel = stringResource(R.string.action_open_in_site),
                      onPrimaryAction = onOpenWebTab,
                      primaryActionTag = "feed_empty_open_site",
                    )
                  }
                }
              } else {
                items(feedState.articles, key = { it.id }) { article ->
                  ArticleCard(
                    article = article,
                    isBookmarked = article.url in bookmarkedUrls,
                    onClick = { onArticleClick(article) },
                    onToggleBookmark = { onToggleBookmark(article) },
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

@Composable
private fun FeedHeroBanner(
  title: String,
  subtitle: String,
  onOpenSiteClick: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().height(168.dp),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_maqamat_banner),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0x660A2E29),
                    Color(0xD90A2E29),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0x33FFFFFF),
          ) {
            Text(
              text = "sub-maqamat.blogspot.com",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFBE6C2),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          AssistChip(
            onClick = onOpenSiteClick,
            label = { Text("الموقع المباشر") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors =
              AssistChipDefaults.assistChipColors(
                containerColor = Color(0xE6FAF6EE),
                labelColor = Color(0xFF0F524B),
                leadingIconContentColor = Color(0xFF0F524B),
              ),
            border = null,
            modifier = Modifier.testTag("hero_open_site_chip"),
          )
        }

        Column {
          Text(
            text = title.ifBlank { "مقامات" },
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFEAE3D8),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ArticleCard(
  article: Article,
  isBookmarked: Boolean,
  onClick: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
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
        .clickable(onClick = onClick)
        .testTag("article_card_${article.id.hashCode()}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      if (!article.thumbnailUrl.isNullOrBlank()) {
        AsyncImage(
          model = article.thumbnailUrl,
          contentDescription = article.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().height(180.dp),
        )
      }

      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val primaryCategory = article.categories.firstOrNull()
          if (primaryCategory != null) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = primaryCategory,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }

          Text(
            text = formatArabicDate(article.publishedAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = article.title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (article.excerpt.isNotBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = article.excerpt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "اقرأ المزيد",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("article_bookmark_${article.id.hashCode()}"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription =
                stringResource(
                  if (isBookmarked) R.string.action_unbookmark else R.string.action_bookmark
                ),
              tint =
                if (isBookmarked) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

package com.example.data.repository

import androidx.core.text.HtmlCompat
import com.example.data.local.ArticleDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedPostEntity
import com.example.data.remote.BloggerApiService
import com.example.data.remote.BloggerEntry
import com.example.domain.Article
import com.example.domain.BlogMeta
import com.example.domain.Bookmark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Locale

data class FeedFetchResult(
  val meta: BlogMeta,
  val articles: List<Article>,
  val isFromCache: Boolean,
)

class MaqamatRepository(
  private val api: BloggerApiService,
  private val dao: ArticleDao,
) {

  val cachedPostsFlow: Flow<List<Article>> =
    dao.observeCachedPosts().map { list -> list.map { it.toDomain() } }

  val bookmarksFlow: Flow<List<Bookmark>> =
    dao.observeBookmarks().map { list -> list.map { it.toDomain() } }

  fun observeIsBookmarked(url: String): Flow<Boolean> = dao.observeIsBookmarked(url)

  suspend fun fetchPosts(query: String? = null, category: String? = null): Result<FeedFetchResult> {
    return try {
      val response =
        when {
          !category.isNullOrBlank() -> api.getPostsByLabel(label = category)
          !query.isNullOrBlank() -> api.getPosts(query = query.trim())
          else -> api.getPosts()
        }
      val feed = response.feed
      val articles = (feed?.entry ?: emptyList()).mapNotNull { it.toDomain() }
      val meta =
        BlogMeta(
          title = feed?.title?.value?.ifBlank { "مقامات" } ?: "مقامات",
          subtitle = feed?.subtitle?.value?.ifBlank { "sub-maqamat.blogspot.com" }
            ?: "sub-maqamat.blogspot.com",
          categories =
            (feed?.category ?: emptyList())
              .map { it.term.trim() }
              .filter { it.isNotBlank() }
              .distinct(),
          totalResults = feed?.totalResults?.value?.toIntOrNull() ?: articles.size,
        )

      if (query.isNullOrBlank() && category.isNullOrBlank() && articles.isNotEmpty()) {
        dao.insertCachedPosts(articles.map { it.toEntity() })
      }

      Result.success(FeedFetchResult(meta = meta, articles = articles, isFromCache = false))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  suspend fun getArticleById(id: String): Article? {
    return dao.getCachedPostById(id)?.toDomain()
  }

  suspend fun getArticleByUrl(url: String): Article? {
    return dao.getCachedPostByUrl(url)?.toDomain()
  }

  suspend fun toggleBookmark(
    url: String,
    title: String,
    excerpt: String = "",
    thumbnailUrl: String? = null,
    sourceType: String = "WEB",
    postId: String? = null,
  ): Boolean {
    val exists = dao.isBookmarked(url)
    return if (exists) {
      dao.deleteBookmarkByUrl(url)
      false
    } else {
      dao.insertBookmark(
        BookmarkEntity(
          url = url,
          title = title.ifBlank { "مقامات" },
          excerpt = excerpt,
          thumbnailUrl = thumbnailUrl,
          sourceType = sourceType,
          postId = postId,
        )
      )
      true
    }
  }

  suspend fun removeBookmark(url: String) {
    dao.deleteBookmarkByUrl(url)
  }

  suspend fun clearCache() {
    dao.clearCachedPosts()
  }

  private fun BloggerEntry.toDomain(): Article? {
    val postUrl =
      link?.firstOrNull { it.rel == "alternate" }?.href?.takeIf { it.isNotBlank() }
        ?: link?.firstOrNull()?.href?.takeIf { it.isNotBlank() }
        ?: return null

    val rawId = id?.value?.takeIf { it.isNotBlank() } ?: postUrl
    val rawTitle = title?.value?.trim()?.ifBlank { "مقال بدون عنوان" } ?: "مقال بدون عنوان"
    val htmlBody = content?.value ?: summary?.value ?: ""
    val plainExcerpt =
      HtmlCompat.fromHtml(summary?.value ?: htmlBody, HtmlCompat.FROM_HTML_MODE_COMPACT)
        .toString()
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(180)

    val rawThumb =
      mediaThumbnail?.url?.takeIf { it.isNotBlank() } ?: extractFirstImageUrl(htmlBody)
    val highResThumb = upgradeBloggerImageUrl(rawThumb)

    val author = author?.firstOrNull()?.name?.value?.ifBlank { "مقامات" } ?: "مقامات"
    val publishedRaw = published?.value ?: updated?.value ?: ""
    val tags =
      (category ?: emptyList())
        .map { it.term.trim() }
        .filter { it.isNotBlank() }
        .distinct()

    return Article(
      id = rawId,
      title = rawTitle,
      url = postUrl,
      excerpt = plainExcerpt,
      contentHtml = htmlBody,
      thumbnailUrl = highResThumb,
      authorName = author,
      publishedAt = publishedRaw,
      categories = tags,
    )
  }

  private fun extractFirstImageUrl(html: String): String? {
    val regex = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    return regex.find(html)?.groupValues?.getOrNull(1)
  }

  private fun upgradeBloggerImageUrl(url: String?): String? {
    if (url.isNullOrBlank()) return null
    return url
      .replace(Regex("""/s\d+(-c)?/"""), "/s640/")
      .replace(Regex("""/w\d+-h\d+[^/]*/"""), "/s640/")
      .replace("http://", "https://")
  }

  private fun Article.toEntity(): CachedPostEntity =
    CachedPostEntity(
      id = id,
      title = title,
      url = url,
      excerpt = excerpt,
      contentHtml = contentHtml,
      thumbnailUrl = thumbnailUrl,
      authorName = authorName,
      publishedAt = publishedAt,
      categoriesCsv = categories.joinToString("||"),
    )

  private fun CachedPostEntity.toDomain(): Article =
    Article(
      id = id,
      title = title,
      url = url,
      excerpt = excerpt,
      contentHtml = contentHtml,
      thumbnailUrl = thumbnailUrl,
      authorName = authorName,
      publishedAt = publishedAt,
      categories =
        categoriesCsv
          .split("||")
          .map { it.trim() }
          .filter { it.isNotBlank() },
    )

  private fun BookmarkEntity.toDomain(): Bookmark =
    Bookmark(
      url = url,
      title = title,
      excerpt = excerpt,
      thumbnailUrl = thumbnailUrl,
      sourceType = sourceType,
      postId = postId,
      savedAt = savedAt,
    )
}

fun formatArabicDate(isoDate: String): String {
  if (isoDate.isBlank()) return ""
  val patterns =
    listOf(
      "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
      "yyyy-MM-dd'T'HH:mm:ssXXX",
      "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
      "yyyy-MM-dd",
    )
  for (pattern in patterns) {
    try {
      val parser = SimpleDateFormat(pattern, Locale.US)
      val date = parser.parse(isoDate)
      if (date != null) {
        val formatter = SimpleDateFormat("d MMMM yyyy", Locale("ar"))
        return formatter.format(date)
      }
    } catch (_: Exception) {
      // Try next format
    }
  }
  return isoDate.take(10)
}

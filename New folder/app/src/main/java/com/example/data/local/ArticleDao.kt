package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

  @Query("SELECT * FROM cached_posts ORDER BY publishedAt DESC")
  fun observeCachedPosts(): Flow<List<CachedPostEntity>>

  @Query("SELECT * FROM cached_posts WHERE id = :id LIMIT 1")
  suspend fun getCachedPostById(id: String): CachedPostEntity?

  @Query("SELECT * FROM cached_posts WHERE url = :url LIMIT 1")
  suspend fun getCachedPostByUrl(url: String): CachedPostEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCachedPosts(posts: List<CachedPostEntity>)

  @Query("DELETE FROM cached_posts")
  suspend fun clearCachedPosts()

  @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
  fun observeBookmarks(): Flow<List<BookmarkEntity>>

  @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url)")
  fun observeIsBookmarked(url: String): Flow<Boolean>

  @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE url = :url)")
  suspend fun isBookmarked(url: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE url = :url")
  suspend fun deleteBookmarkByUrl(url: String)
}

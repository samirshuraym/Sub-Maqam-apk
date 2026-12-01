package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_posts")
data class CachedPostEntity(
  @PrimaryKey val id: String,
  val title: String,
  val url: String,
  val excerpt: String,
  val contentHtml: String,
  val thumbnailUrl: String?,
  val authorName: String,
  val publishedAt: String,
  val categoriesCsv: String,
  val cachedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey val url: String,
  val title: String,
  val excerpt: String,
  val thumbnailUrl: String?,
  val sourceType: String, // "POST" or "WEB"
  val postId: String? = null,
  val savedAt: Long = System.currentTimeMillis(),
)

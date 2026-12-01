package com.example.domain

data class Article(
  val id: String,
  val title: String,
  val url: String,
  val excerpt: String,
  val contentHtml: String,
  val thumbnailUrl: String?,
  val authorName: String,
  val publishedAt: String,
  val categories: List<String>,
)

data class Bookmark(
  val url: String,
  val title: String,
  val excerpt: String,
  val thumbnailUrl: String?,
  val sourceType: String, // "POST" or "WEB"
  val postId: String?,
  val savedAt: Long,
)

data class BlogMeta(
  val title: String = "مقامات",
  val subtitle: String = "sub-maqamat.blogspot.com",
  val categories: List<String> = emptyList(),
  val totalResults: Int = 0,
)

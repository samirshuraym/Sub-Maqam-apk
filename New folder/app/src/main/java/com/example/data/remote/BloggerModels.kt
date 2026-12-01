package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BloggerFeedResponse(
  val feed: BloggerFeed? = null,
)

@JsonClass(generateAdapter = true)
data class BloggerFeed(
  val title: BloggerTextValue? = null,
  val subtitle: BloggerTextValue? = null,
  val category: List<BloggerCategory>? = null,
  val entry: List<BloggerEntry>? = null,
  @Json(name = "openSearch\$totalResults") val totalResults: BloggerTextValue? = null,
)

@JsonClass(generateAdapter = true)
data class BloggerTextValue(
  @Json(name = "\$t") val value: String = "",
)

@JsonClass(generateAdapter = true)
data class BloggerCategory(
  val term: String = "",
)

@JsonClass(generateAdapter = true)
data class BloggerLink(
  val rel: String = "",
  val type: String? = null,
  val href: String = "",
  val title: String? = null,
)

@JsonClass(generateAdapter = true)
data class BloggerAuthor(
  val name: BloggerTextValue? = null,
)

@JsonClass(generateAdapter = true)
data class BloggerMediaThumbnail(
  val url: String = "",
)

@JsonClass(generateAdapter = true)
data class BloggerEntry(
  val id: BloggerTextValue? = null,
  val published: BloggerTextValue? = null,
  val updated: BloggerTextValue? = null,
  val title: BloggerTextValue? = null,
  val content: BloggerTextValue? = null,
  val summary: BloggerTextValue? = null,
  val link: List<BloggerLink>? = null,
  val category: List<BloggerCategory>? = null,
  val author: List<BloggerAuthor>? = null,
  @Json(name = "media\$thumbnail") val mediaThumbnail: BloggerMediaThumbnail? = null,
)

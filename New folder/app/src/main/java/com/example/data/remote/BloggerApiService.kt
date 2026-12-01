package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface BloggerApiService {

  @GET("feeds/posts/default")
  suspend fun getPosts(
    @Query("alt") alt: String = "json",
    @Query("max-results") maxResults: Int = 30,
    @Query("start-index") startIndex: Int = 1,
    @Query("q") query: String? = null,
  ): BloggerFeedResponse

  @GET("feeds/posts/default/-/{label}")
  suspend fun getPostsByLabel(
    @Path("label") label: String,
    @Query("alt") alt: String = "json",
    @Query("max-results") maxResults: Int = 30,
    @Query("start-index") startIndex: Int = 1,
  ): BloggerFeedResponse

  @GET("feeds/pages/default")
  suspend fun getPages(
    @Query("alt") alt: String = "json",
    @Query("max-results") maxResults: Int = 20,
  ): BloggerFeedResponse

  companion object {
    const val BASE_URL = "https://sub-maqamat.blogspot.com/"

    fun create(): BloggerApiService {
      val logging =
        HttpLoggingInterceptor().apply {
          level = HttpLoggingInterceptor.Level.BASIC
        }
      val client =
        OkHttpClient.Builder()
          .addInterceptor(logging)
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(20, TimeUnit.SECONDS)
          .build()
      val moshi =
        Moshi.Builder()
          .addLast(KotlinJsonAdapterFactory())
          .build()
      return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(BloggerApiService::class.java)
    }
  }
}

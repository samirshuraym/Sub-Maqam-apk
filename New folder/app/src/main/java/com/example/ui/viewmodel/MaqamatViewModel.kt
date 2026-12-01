package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.StartTab
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.BloggerApiService
import com.example.data.repository.MaqamatRepository
import com.example.domain.Article
import com.example.domain.BlogMeta
import com.example.domain.Bookmark
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FeedUiState {
  data object Loading : FeedUiState
  data class Success(
    val meta: BlogMeta,
    val articles: List<Article>,
    val isRefreshing: Boolean = false,
    val isFromCache: Boolean = false,
  ) : FeedUiState
  data class Error(val message: String) : FeedUiState
}

data class WebTabState(
  val currentUrl: String = BloggerApiService.BASE_URL,
  val currentTitle: String = "مقامات",
  val progress: Int = 0,
  val isLoading: Boolean = true,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val hasError: Boolean = false,
  val errorDescription: String? = null,
)

sealed interface WebCommand {
  data class LoadUrl(val url: String) : WebCommand
  data object Reload : WebCommand
  data object GoBack : WebCommand
  data object GoForward : WebCommand
  data object ClearCache : WebCommand
}

class MaqamatViewModel(application: Application) : AndroidViewModel(application) {

  private val database = AppDatabase.getInstance(application)
  private val repository =
    MaqamatRepository(
      api = BloggerApiService.create(),
      dao = database.articleDao(),
    )
  private val prefsRepository = UserPreferencesRepository(application)

  val userPreferences: StateFlow<UserPreferences> =
    prefsRepository.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences(),
    )

  val bookmarks: StateFlow<List<Bookmark>> =
    repository.bookmarksFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val bookmarkedUrls: StateFlow<Set<String>> =
    bookmarks
      .combine(MutableStateFlow(Unit)) { list, _ -> list.map { it.url }.toSet() }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet(),
      )

  private val _feedState = MutableStateFlow<FeedUiState>(FeedUiState.Loading)
  val feedState: StateFlow<FeedUiState> = _feedState.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow<String?>(null)
  val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

  private val _selectedArticle = MutableStateFlow<Article?>(null)
  val selectedArticle: StateFlow<Article?> = _selectedArticle.asStateFlow()

  private val _webState = MutableStateFlow(WebTabState())
  val webState: StateFlow<WebTabState> = _webState.asStateFlow()

  private val _webCommands = MutableSharedFlow<WebCommand>(extraBufferCapacity = 16)
  val webCommands: SharedFlow<WebCommand> = _webCommands.asSharedFlow()

  private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

  private var latestCachedPosts: List<Article> = emptyList()
  private var searchDebounceJob: Job? = null

  init {
    viewModelScope.launch {
      repository.cachedPostsFlow.collect { cached ->
        latestCachedPosts = cached
      }
    }
    loadFeed()
  }

  fun loadFeed(isRefresh: Boolean = false) {
    viewModelScope.launch {
      val currentState = _feedState.value
      if (isRefresh && currentState is FeedUiState.Success) {
        _feedState.value = currentState.copy(isRefreshing = true)
      } else if (currentState !is FeedUiState.Success) {
        _feedState.value = FeedUiState.Loading
      }

      val query = _searchQuery.value.takeIf { it.isNotBlank() }
      val category = _selectedCategory.value
      val result = repository.fetchPosts(query = query, category = category)

      result.fold(
        onSuccess = { fetched ->
          val categories =
            fetched.meta.categories.ifEmpty {
              fetched.articles.flatMap { it.categories }.distinct()
            }
          _feedState.value =
            FeedUiState.Success(
              meta = fetched.meta.copy(categories = categories),
              articles = fetched.articles,
              isRefreshing = false,
              isFromCache = false,
            )
        },
        onFailure = {
          if (latestCachedPosts.isNotEmpty() && query == null && category == null) {
            val cachedCategories = latestCachedPosts.flatMap { it.categories }.distinct()
            _feedState.value =
              FeedUiState.Success(
                meta = BlogMeta(categories = cachedCategories, totalResults = latestCachedPosts.size),
                articles = latestCachedPosts,
                isRefreshing = false,
                isFromCache = true,
              )
          } else if (currentState is FeedUiState.Success) {
            _feedState.value = currentState.copy(isRefreshing = false)
            _snackbarMessage.tryEmit("تعذر تحديث المقالات، تحقق من الاتصال")
          } else {
            _feedState.value =
              FeedUiState.Error("تعذر تحميل المقالات من الموقع حالياً. يمكنك تصفح الموقع مباشرة.")
          }
        },
      )
    }
  }

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
    searchDebounceJob?.cancel()
    searchDebounceJob =
      viewModelScope.launch {
        delay(380)
        loadFeed(isRefresh = true)
      }
  }

  fun onCategorySelected(category: String?) {
    if (_selectedCategory.value == category) return
    _selectedCategory.value = category
    loadFeed(isRefresh = true)
  }

  fun selectArticle(article: Article) {
    _selectedArticle.value = article
  }

  fun openBookmark(
    bookmark: Bookmark,
    onOpenReader: () -> Unit,
    onOpenWeb: (String) -> Unit,
  ) {
    if (bookmark.sourceType != "POST") {
      openUrlInWebTab(bookmark.url)
      onOpenWeb(bookmark.url)
      return
    }
    viewModelScope.launch {
      val cached =
        (if (!bookmark.postId.isNullOrBlank()) repository.getArticleById(bookmark.postId) else null)
          ?: repository.getArticleByUrl(bookmark.url)
      if (cached != null) {
        _selectedArticle.value = cached
        onOpenReader()
      } else {
        openUrlInWebTab(bookmark.url)
        onOpenWeb(bookmark.url)
      }
    }
  }

  fun toggleBookmarkForArticle(article: Article) {
    viewModelScope.launch {
      val saved =
        repository.toggleBookmark(
          url = article.url,
          title = article.title,
          excerpt = article.excerpt,
          thumbnailUrl = article.thumbnailUrl,
          sourceType = "POST",
          postId = article.id,
        )
      _snackbarMessage.tryEmit(if (saved) "تم الحفظ في المفضلة" else "تمت الإزالة من المفضلة")
    }
  }

  fun toggleBookmarkForCurrentWebPage() {
    val state = _webState.value
    viewModelScope.launch {
      val saved =
        repository.toggleBookmark(
          url = state.currentUrl,
          title = state.currentTitle.ifBlank { "مقامات" },
          excerpt = state.currentUrl,
          sourceType = "WEB",
        )
      _snackbarMessage.tryEmit(if (saved) "تم حفظ الصفحة في المفضلة" else "تمت إزالة الصفحة من المفضلة")
    }
  }

  fun removeBookmark(url: String) {
    viewModelScope.launch {
      repository.removeBookmark(url)
      _snackbarMessage.tryEmit("تمت الإزالة من المفضلة")
    }
  }

  fun updateWebState(transform: (WebTabState) -> WebTabState) {
    _webState.update(transform)
  }

  fun sendWebCommand(command: WebCommand) {
    _webCommands.tryEmit(command)
  }

  fun openUrlInWebTab(url: String) {
    _webCommands.tryEmit(WebCommand.LoadUrl(url))
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepository.setThemeMode(mode) }
  }

  fun setStartTab(tab: StartTab) {
    viewModelScope.launch { prefsRepository.setStartTab(tab) }
  }

  fun setTextZoomPercent(percent: Int) {
    viewModelScope.launch { prefsRepository.setTextZoomPercent(percent) }
  }

  fun clearAllCache() {
    viewModelScope.launch {
      repository.clearCache()
      _webCommands.tryEmit(WebCommand.ClearCache)
      _snackbarMessage.tryEmit("تم مسح ذاكرة التخزين المؤقت")
    }
  }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.StartTab
import com.example.data.local.ThemeMode
import com.example.data.remote.BloggerApiService
import com.example.ui.screens.ArticleReaderScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WebPortalScreen
import com.example.ui.screens.rememberMaqamatWebController
import com.example.ui.theme.MaqamatTheme
import com.example.ui.viewmodel.MaqamatViewModel
import com.example.ui.viewmodel.WebCommand

const val ROUTE_WEB = "web"
const val ROUTE_ARTICLES = "articles"
const val ROUTE_BOOKMARKS = "bookmarks"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_READER = "reader"

private data class TopLevelDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopLevelDestinations =
  listOf(
    TopLevelDestination(
      route = ROUTE_WEB,
      labelRes = R.string.nav_web,
      selectedIcon = Icons.Filled.Language,
      unselectedIcon = Icons.Outlined.Language,
      testTag = "nav_tab_web",
    ),
    TopLevelDestination(
      route = ROUTE_ARTICLES,
      labelRes = R.string.nav_articles,
      selectedIcon = Icons.Filled.Article,
      unselectedIcon = Icons.Outlined.Article,
      testTag = "nav_tab_articles",
    ),
    TopLevelDestination(
      route = ROUTE_BOOKMARKS,
      labelRes = R.string.nav_bookmarks,
      selectedIcon = Icons.Filled.Bookmarks,
      unselectedIcon = Icons.Outlined.Bookmarks,
      testTag = "nav_tab_bookmarks",
    ),
    TopLevelDestination(
      route = ROUTE_SETTINGS,
      labelRes = R.string.nav_settings,
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { MaqamatApp() }
  }
}

@Composable
fun MaqamatApp(viewModel: MaqamatViewModel = viewModel()) {
  val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
  val feedState by viewModel.feedState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val selectedArticle by viewModel.selectedArticle.collectAsStateWithLifecycle()
  val webState by viewModel.webState.collectAsStateWithLifecycle()
  val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
  val bookmarkedUrls by viewModel.bookmarkedUrls.collectAsStateWithLifecycle()

  val isDarkTheme =
    when (preferences.themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  MaqamatTheme(darkTheme = isDarkTheme) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isReaderScreen = currentDestination?.route == ROUTE_READER
    val snackbarHostState = remember { SnackbarHostState() }

    val webController =
      rememberMaqamatWebController(
        textZoomPercent = preferences.textZoomPercent,
        webCommands = viewModel.webCommands,
        onStateUpdate = viewModel::updateWebState,
      )

    var appliedInitialStartTab by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(preferences.startTab) {
      if (!appliedInitialStartTab) {
        appliedInitialStartTab = true
        if (preferences.startTab == StartTab.ARTICLES) {
          navController.navigate(ROUTE_ARTICLES) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
          }
        }
      }
    }

    LaunchedEffect(Unit) {
      viewModel.snackbarMessage.collect { msg ->
        snackbarHostState.showSnackbar(msg)
      }
    }

    fun navigateTopLevel(route: String) {
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 840.dp

      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          if (!useNavigationRail && !isReaderScreen) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              tonalElevation = 2.dp,
            ) {
              TopLevelDestinations.forEach { dest ->
                val selected =
                  currentDestination?.hierarchy?.any { it.route == dest.route } == true
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(text = stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (useNavigationRail && !isReaderScreen) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
              modifier = Modifier.fillMaxHeight(),
            ) {
              TopLevelDestinations.forEach { dest ->
                val selected =
                  currentDestination?.hierarchy?.any { it.route == dest.route } == true
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(text = stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            NavHost(
              navController = navController,
              startDestination = ROUTE_WEB,
              modifier = Modifier.fillMaxSize(),
            ) {
              composable(ROUTE_WEB) {
                WebPortalScreen(
                  controller = webController,
                  webState = webState,
                  isCurrentPageBookmarked = webState.currentUrl in bookmarkedUrls,
                  onToggleBookmark = viewModel::toggleBookmarkForCurrentWebPage,
                  onReload = { viewModel.sendWebCommand(WebCommand.Reload) },
                  onGoBack = { viewModel.sendWebCommand(WebCommand.GoBack) },
                  onGoForward = { viewModel.sendWebCommand(WebCommand.GoForward) },
                  onGoHome = {
                    viewModel.sendWebCommand(WebCommand.LoadUrl(BloggerApiService.BASE_URL))
                  },
                )
              }

              composable(ROUTE_ARTICLES) {
                FeedScreen(
                  feedState = feedState,
                  searchQuery = searchQuery,
                  selectedCategory = selectedCategory,
                  bookmarkedUrls = bookmarkedUrls,
                  onSearchQueryChange = viewModel::onSearchQueryChange,
                  onCategorySelected = viewModel::onCategorySelected,
                  onRefresh = { viewModel.loadFeed(isRefresh = true) },
                  onArticleClick = { article ->
                    viewModel.selectArticle(article)
                    navController.navigate(ROUTE_READER)
                  },
                  onToggleBookmark = viewModel::toggleBookmarkForArticle,
                  onOpenWebTab = { navigateTopLevel(ROUTE_WEB) },
                )
              }

              composable(ROUTE_BOOKMARKS) {
                BookmarksScreen(
                  bookmarks = bookmarks,
                  onOpenBookmark = { bookmark ->
                    viewModel.openBookmark(
                      bookmark = bookmark,
                      onOpenReader = { navController.navigate(ROUTE_READER) },
                      onOpenWeb = { navigateTopLevel(ROUTE_WEB) },
                    )
                  },
                  onRemoveBookmark = viewModel::removeBookmark,
                  onBrowseSite = { navigateTopLevel(ROUTE_WEB) },
                )
              }

              composable(ROUTE_SETTINGS) {
                SettingsScreen(
                  preferences = preferences,
                  onThemeModeChange = viewModel::setThemeMode,
                  onStartTabChange = viewModel::setStartTab,
                  onTextZoomChange = viewModel::setTextZoomPercent,
                  onClearCache = viewModel::clearAllCache,
                )
              }

              composable(ROUTE_READER) {
                val article = selectedArticle
                if (article != null) {
                  ArticleReaderScreen(
                    article = article,
                    isBookmarked = article.url in bookmarkedUrls,
                    textZoomPercent = preferences.textZoomPercent,
                    onBack = { navController.popBackStack() },
                    onToggleBookmark = { viewModel.toggleBookmarkForArticle(article) },
                    onAdjustZoom = viewModel::setTextZoomPercent,
                    onOpenInWebTab = { url ->
                      viewModel.openUrlInWebTab(url)
                      navController.popBackStack()
                      navigateTopLevel(ROUTE_WEB)
                    },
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

package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.remote.BloggerApiService
import com.example.ui.components.MaqamatStateView
import com.example.ui.components.ShareHelper
import com.example.ui.viewmodel.WebCommand
import com.example.ui.viewmodel.WebTabState
import kotlinx.coroutines.flow.SharedFlow

class MaqamatWebController(
  val webView: WebView,
  val fullscreenViewState: androidx.compose.runtime.MutableState<View?>,
  val customViewCallbackState: androidx.compose.runtime.MutableState<WebChromeClient.CustomViewCallback?>,
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun rememberMaqamatWebController(
  textZoomPercent: Int,
  webCommands: SharedFlow<WebCommand>,
  onStateUpdate: ((WebTabState) -> WebTabState) -> Unit,
): MaqamatWebController {
  val context = LocalContext.current
  val fullscreenView = remember { mutableStateOf<View?>(null) }
  val customCallback = remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

  val webView = remember {
    WebView(context).apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        loadsImagesAutomatically = true
        useWideViewPort = true
        loadWithOverviewMode = true
        builtInZoomControls = true
        displayZoomControls = false
        mediaPlaybackRequiresUserGesture = false
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        cacheMode = WebSettings.LOAD_DEFAULT
        setSupportZoom(true)
        textZoom = textZoomPercent
      }

      webViewClient =
        object : WebViewClient() {
          override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
          ): Boolean {
            val uri = request?.url ?: return false
            val scheme = uri.scheme?.lowercase() ?: ""
            val host = uri.host?.lowercase() ?: ""

            if (scheme != "http" && scheme != "https") {
              openExternalUri(context, uri)
              return true
            }

            val isInternalHost =
              host == "sub-maqamat.blogspot.com" ||
                host.endsWith(".blogspot.com") ||
                host.endsWith(".blogger.com") ||
                host == "accounts.google.com"

            return if (isInternalHost) {
              false
            } else {
              openExternalUri(context, uri)
              true
            }
          }

          override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            onStateUpdate { state ->
              state.copy(
                currentUrl = url ?: state.currentUrl,
                isLoading = true,
                hasError = false,
                errorDescription = null,
                canGoBack = view?.canGoBack() ?: false,
                canGoForward = view?.canGoForward() ?: false,
              )
            }
          }

          override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            onStateUpdate { state ->
              state.copy(
                currentUrl = url ?: state.currentUrl,
                currentTitle = view?.title?.takeIf { it.isNotBlank() } ?: state.currentTitle,
                isLoading = false,
                progress = 100,
                canGoBack = view?.canGoBack() ?: false,
                canGoForward = view?.canGoForward() ?: false,
              )
            }
          }

          override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?,
          ) {
            super.onReceivedError(view, request, error)
            if (request?.isForMainFrame == true) {
              onStateUpdate { state ->
                state.copy(
                  isLoading = false,
                  hasError = true,
                  errorDescription = error?.description?.toString(),
                )
              }
            }
          }
        }

      webChromeClient =
        object : WebChromeClient() {
          override fun onProgressChanged(view: WebView?, newProgress: Int) {
            onStateUpdate { state ->
              state.copy(
                progress = newProgress,
                isLoading = newProgress < 100,
              )
            }
          }

          override fun onReceivedTitle(view: WebView?, title: String?) {
            if (!title.isNullOrBlank()) {
              onStateUpdate { state -> state.copy(currentTitle = title) }
            }
          }

          override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
            fullscreenView.value = view
            customCallback.value = callback
          }

          override fun onHideCustomView() {
            fullscreenView.value = null
            customCallback.value?.onCustomViewHidden()
            customCallback.value = null
          }
        }

      loadUrl(BloggerApiService.BASE_URL)
    }
  }

  LaunchedEffect(textZoomPercent) {
    webView.settings.textZoom = textZoomPercent
  }

  LaunchedEffect(webCommands) {
    webCommands.collect { cmd ->
      when (cmd) {
        is WebCommand.LoadUrl -> {
          onStateUpdate { it.copy(hasError = false) }
          webView.loadUrl(cmd.url)
        }
        WebCommand.Reload -> {
          onStateUpdate { it.copy(hasError = false) }
          webView.reload()
        }
        WebCommand.GoBack -> {
          if (webView.canGoBack()) webView.goBack()
        }
        WebCommand.GoForward -> {
          if (webView.canGoForward()) webView.goForward()
        }
        WebCommand.ClearCache -> {
          webView.clearCache(true)
        }
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webView.stopLoading()
      webView.destroy()
    }
  }

  return remember(webView) {
    MaqamatWebController(
      webView = webView,
      fullscreenViewState = fullscreenView,
      customViewCallbackState = customCallback,
    )
  }
}

private fun openExternalUri(context: Context, uri: Uri) {
  runCatching {
    val intent = Intent(Intent.ACTION_VIEW, uri)
    context.startActivity(intent)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebPortalScreen(
  controller: MaqamatWebController,
  webState: WebTabState,
  isCurrentPageBookmarked: Boolean,
  onToggleBookmark: () -> Unit,
  onReload: () -> Unit,
  onGoBack: () -> Unit,
  onGoForward: () -> Unit,
  onGoHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showOverflowMenu by remember { mutableStateOf(false) }

  BackHandler(enabled = controller.fullscreenViewState.value != null || webState.canGoBack) {
    if (controller.fullscreenViewState.value != null) {
      controller.customViewCallbackState.value?.onCustomViewHidden()
      controller.fullscreenViewState.value = null
    } else if (webState.canGoBack) {
      onGoBack()
    }
  }

  val fullscreenView = controller.fullscreenViewState.value
  if (fullscreenView != null) {
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
      AndroidView(
        factory = {
          (fullscreenView.parent as? ViewGroup)?.removeView(fullscreenView)
          FrameLayout(it).apply {
            addView(
              fullscreenView,
              FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
              ),
            )
          }
        },
        modifier = Modifier.fillMaxSize(),
      )
    }
    return
  }

  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
      windowInsets = WindowInsets(0, 0, 0, 0),
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
      title = {
        Column(verticalArrangement = Arrangement.Center) {
          Text(
            text = webState.currentTitle.ifBlank { stringResource(R.string.app_name) },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
          ) {
            Text(
              text =
                Uri.parse(webState.currentUrl).host
                  ?: stringResource(R.string.site_domain),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      },
      actions = {
        IconButton(
          onClick = onToggleBookmark,
          modifier = Modifier.testTag("web_bookmark_button"),
        ) {
          Icon(
            imageVector =
              if (isCurrentPageBookmarked) Icons.Filled.Bookmark
              else Icons.Outlined.BookmarkBorder,
            contentDescription =
              stringResource(
                if (isCurrentPageBookmarked) R.string.action_unbookmark
                else R.string.action_bookmark
              ),
            tint =
              if (isCurrentPageBookmarked) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onReload,
          modifier = Modifier.testTag("web_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.action_refresh),
          )
        }
        IconButton(
          onClick = {
            ShareHelper.shareLink(context, webState.currentTitle, webState.currentUrl)
          },
          modifier = Modifier.testTag("web_share_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = stringResource(R.string.action_share),
          )
        }
        Box {
          IconButton(
            onClick = { showOverflowMenu = true },
            modifier = Modifier.testTag("web_more_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.MoreVert,
              contentDescription = stringResource(R.string.action_more_options),
            )
          }
          DropdownMenu(
            expanded = showOverflowMenu,
            onDismissRequest = { showOverflowMenu = false },
          ) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_home)) },
              leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
              onClick = {
                showOverflowMenu = false
                onGoHome()
              },
              modifier = Modifier.testTag("web_menu_home"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_back)) },
              enabled = webState.canGoBack,
              leadingIcon = {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
              },
              onClick = {
                showOverflowMenu = false
                onGoBack()
              },
              modifier = Modifier.testTag("web_menu_back"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_forward)) },
              enabled = webState.canGoForward,
              leadingIcon = {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
              },
              onClick = {
                showOverflowMenu = false
                onGoForward()
              },
              modifier = Modifier.testTag("web_menu_forward"),
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.action_open_browser)) },
              leadingIcon = { Icon(Icons.Filled.OpenInBrowser, contentDescription = null) },
              onClick = {
                showOverflowMenu = false
                ShareHelper.openExternalBrowser(context, webState.currentUrl)
              },
              modifier = Modifier.testTag("web_menu_browser"),
            )
          }
        }
      },
    )

    AnimatedVisibility(
      visible = webState.isLoading && !webState.hasError,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      LinearProgressIndicator(
        progress = { (webState.progress.coerceIn(5, 100)) / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }

    if (webState.canGoBack || webState.canGoForward) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onGoBack,
              enabled = webState.canGoBack,
              modifier = Modifier.size(48.dp).testTag("web_bar_back"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
              onClick = onGoForward,
              enabled = webState.canGoForward,
              modifier = Modifier.size(48.dp).testTag("web_bar_forward"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.action_forward),
              )
            }
          }
          IconButton(
            onClick = onGoHome,
            modifier = Modifier.size(48.dp).testTag("web_bar_home"),
          ) {
            Icon(
              imageVector = Icons.Filled.Home,
              contentDescription = stringResource(R.string.action_home),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      AndroidView(
        factory = {
          val wv = controller.webView
          (wv.parent as? ViewGroup)?.removeView(wv)
          wv
        },
        modifier = Modifier.fillMaxSize().testTag("web_portal_webview"),
      )

      if (webState.hasError) {
        Surface(
          color = MaterialTheme.colorScheme.background,
          modifier = Modifier.fillMaxSize(),
        ) {
          MaqamatStateView(
            icon = Icons.Filled.WifiOff,
            title = stringResource(R.string.offline_title),
            subtitle = stringResource(R.string.offline_subtitle),
            primaryActionLabel = stringResource(R.string.action_retry),
            onPrimaryAction = onReload,
            primaryActionTag = "web_retry_button",
            secondaryActionLabel = stringResource(R.string.action_home),
            onSecondaryAction = onGoHome,
            secondaryActionTag = "web_error_home_button",
          )
        }
      }
    }
  }
}

package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.formatArabicDate
import com.example.domain.Article
import com.example.ui.components.ShareHelper

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArticleReaderScreen(
  article: Article,
  isBookmarked: Boolean,
  textZoomPercent: Int,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onAdjustZoom: (Int) -> Unit,
  onOpenInWebTab: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  BackHandler(onBack = onBack)

  val bgColorHex = String.format("#%06X", 0xFFFFFF and MaterialTheme.colorScheme.background.toArgb())
  val textColorHex = String.format("#%06X", 0xFFFFFF and MaterialTheme.colorScheme.onBackground.toArgb())
  val accentColorHex = String.format("#%06X", 0xFFFFFF and MaterialTheme.colorScheme.primary.toArgb())
  val surfaceColorHex =
    String.format("#%06X", 0xFFFFFF and MaterialTheme.colorScheme.surfaceContainerLow.toArgb())

  val styledHtml =
    remember(article.id, article.contentHtml, bgColorHex, textColorHex, accentColorHex, textZoomPercent) {
      val fontSizePx = (17 * textZoomPercent) / 100
      """
      <!DOCTYPE html>
      <html lang="ar" dir="rtl">
      <head>
        <meta charset="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=2.0" />
        <style>
          body {
            background-color: $bgColorHex;
            color: $textColorHex;
            font-family: sans-serif;
            font-size: ${fontSizePx}px;
            line-height: 1.85;
            margin: 0;
            padding: 4px 0 24px 0;
            direction: rtl;
            text-align: right;
            word-wrap: break-word;
          }
          a { color: $accentColorHex; text-decoration: underline; }
          img, video, iframe {
            max-width: 100% !important;
            height: auto !important;
            border-radius: 12px;
            margin: 12px 0;
          }
          audio {
            width: 100%;
            margin: 12px 0;
          }
          blockquote {
            background-color: $surfaceColorHex;
            border-right: 4px solid $accentColorHex;
            margin: 14px 0;
            padding: 12px 16px;
            border-radius: 8px;
          }
          table {
            width: 100%;
            border-collapse: collapse;
            overflow-x: auto;
            display: block;
          }
          th, td {
            border: 1px solid rgba(128,128,128,0.3);
            padding: 8px;
          }
        </style>
      </head>
      <body>
        ${article.contentHtml}
      </body>
      </html>
      """.trimIndent()
    }

  Column(modifier = modifier.fillMaxSize()) {
    TopAppBar(
      windowInsets = WindowInsets(0, 0, 0, 0),
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      navigationIcon = {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("reader_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
          )
        }
      },
      title = {
        Text(
          text = article.title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      actions = {
        IconButton(
          onClick = { onAdjustZoom((textZoomPercent - 10).coerceAtLeast(85)) },
          modifier = Modifier.testTag("reader_zoom_out"),
        ) {
          Icon(imageVector = Icons.Filled.TextDecrease, contentDescription = "تصغير الخط")
        }
        IconButton(
          onClick = { onAdjustZoom((textZoomPercent + 10).coerceAtMost(145)) },
          modifier = Modifier.testTag("reader_zoom_in"),
        ) {
          Icon(imageVector = Icons.Filled.TextIncrease, contentDescription = "تكبير الخط")
        }
        IconButton(
          onClick = onToggleBookmark,
          modifier = Modifier.testTag("reader_bookmark_button"),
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
        IconButton(
          onClick = { ShareHelper.shareLink(context, article.title, article.url) },
          modifier = Modifier.testTag("reader_share_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = stringResource(R.string.action_share),
          )
        }
      },
    )

    Box(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
      ) {
        if (!article.thumbnailUrl.isNullOrBlank()) {
          AsyncImage(
            model = article.thumbnailUrl,
            contentDescription = article.title,
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.fillMaxWidth()
                .height(210.dp)
                .clip(MaterialTheme.shapes.large),
          )
          Spacer(modifier = Modifier.height(16.dp))
        }

        if (article.categories.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            article.categories.forEach { cat ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = cat,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        Text(
          text = article.title,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = article.authorName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          val formattedDate = formatArabicDate(article.publishedAt)
          if (formattedDate.isNotBlank()) {
            Text(
              text = "•  $formattedDate",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(14.dp))

        AndroidView(
          factory = { ctx ->
            WebView(ctx).apply {
              layoutParams =
                ViewGroup.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.WRAP_CONTENT,
                )
              setBackgroundColor(AndroidColor.TRANSPARENT)
              settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadsImagesAutomatically = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
              }
              webViewClient =
                object : WebViewClient() {
                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val uri = request?.url ?: return false
                    val host = uri.host?.lowercase() ?: ""
                    if (host == "sub-maqamat.blogspot.com") {
                      onOpenInWebTab(uri.toString())
                    } else {
                      runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri.toString())))
                      }
                    }
                    return true
                  }
                }
            }
          },
          update = { wv ->
            wv.loadDataWithBaseURL(
              "https://sub-maqamat.blogspot.com/",
              styledHtml,
              "text/html",
              "UTF-8",
              null,
            )
          },
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
          onClick = { onOpenInWebTab(article.url) },
          modifier = Modifier.fillMaxWidth().testTag("reader_open_in_site_button"),
        ) {
          Icon(imageVector = Icons.Filled.OpenInBrowser, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.action_open_in_site))
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

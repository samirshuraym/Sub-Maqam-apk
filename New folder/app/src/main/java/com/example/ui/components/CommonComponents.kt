package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

object ShareHelper {
  fun shareLink(context: Context, title: String, url: String) {
    val shareBody = if (title.isNotBlank()) "$title\n$url" else url
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, shareBody)
      }
    runCatching {
      context.startActivity(Intent.createChooser(intent, "مشاركة عبر"))
    }
  }

  fun openExternalBrowser(context: Context, url: String) {
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
      context.startActivity(intent)
    }
  }
}

@Composable
fun MaqamatStateView(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  primaryActionTag: String = "state_primary_button",
  secondaryActionLabel: String? = null,
  onSecondaryAction: (() -> Unit)? = null,
  secondaryActionTag: String = "state_secondary_button",
) {
  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
      modifier = Modifier.size(84.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(22.dp).fillMaxSize(),
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    if (primaryActionLabel != null && onPrimaryAction != null) {
      Spacer(modifier = Modifier.height(24.dp))
      Button(
        onClick = onPrimaryAction,
        modifier = Modifier.testTag(primaryActionTag),
      ) {
        Text(text = primaryActionLabel)
      }
    }

    if (secondaryActionLabel != null && onSecondaryAction != null) {
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedButton(
        onClick = onSecondaryAction,
        modifier = Modifier.testTag(secondaryActionTag),
      ) {
        Text(text = secondaryActionLabel)
      }
    }
  }
}

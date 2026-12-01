package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StartTab
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.remote.BloggerApiService
import com.example.ui.components.ShareHelper
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  onThemeModeChange: (ThemeMode) -> Unit,
  onStartTabChange: (StartTab) -> Unit,
  onTextZoomChange: (Int) -> Unit,
  onClearCache: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 720.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(R.string.nav_settings),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )

      SettingsSectionCard(
        icon = Icons.Filled.Palette,
        title = "المظهر",
      ) {
        val options =
          listOf(
            ThemeMode.SYSTEM to "تلقائي",
            ThemeMode.LIGHT to "فاتح",
            ThemeMode.DARK to "داكن",
          )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          options.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
              selected = preferences.themeMode == mode,
              onClick = { onThemeModeChange(mode) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
              modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
            ) {
              Text(text = label, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      SettingsSectionCard(
        icon = Icons.Filled.Language,
        title = "الشاشة الافتراضية عند الفتح",
      ) {
        val tabs =
          listOf(
            StartTab.WEB to "الموقع المباشر",
            StartTab.ARTICLES to "المقالات",
          )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          tabs.forEachIndexed { index, (tab, label) ->
            SegmentedButton(
              selected = preferences.startTab == tab,
              onClick = { onStartTabChange(tab) },
              shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
              modifier = Modifier.testTag("settings_start_tab_${tab.name.lowercase()}"),
            ) {
              Text(text = label, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      SettingsSectionCard(
        icon = Icons.Filled.TextFields,
        title = "حجم الخط في التصفح والقراءة (${preferences.textZoomPercent}%)",
      ) {
        Slider(
          value = preferences.textZoomPercent.toFloat(),
          onValueChange = { onTextZoomChange(it.roundToInt()) },
          valueRange = 85f..145f,
          steps = 5,
          modifier = Modifier.fillMaxWidth().testTag("settings_text_zoom_slider"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("صغير", style = MaterialTheme.typography.labelSmall)
          Text("افتراضي", style = MaterialTheme.typography.labelSmall)
          Text("كبير", style = MaterialTheme.typography.labelSmall)
        }
      }

      SettingsSectionCard(
        icon = Icons.Filled.DeleteSweep,
        title = "التخزين المؤقت",
      ) {
        Text(
          text = "حذف المقالات المخزنة مؤقتاً وذاكرة المتصفح المؤقتة لتحرير المساحة أو تحديث المحتوى.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
          onClick = onClearCache,
          modifier = Modifier.fillMaxWidth().testTag("settings_clear_cache_button"),
        ) {
          Icon(imageVector = Icons.Filled.DeleteSweep, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "مسح ذاكرة التخزين المؤقت")
        }
      }

      Card(
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "عن تطبيق مقامات",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "تطبيق مخصص لتصفح ومتابعة موقع sub-maqamat.blogspot.com بتجربة سريعة ومتكاملة مع حفظ المفضلة وقراءة المقالات.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = {
                ShareHelper.openExternalBrowser(context, BloggerApiService.BASE_URL)
              },
              modifier = Modifier.weight(1f).testTag("settings_open_external_button"),
            ) {
              Icon(imageVector = Icons.Filled.OpenInBrowser, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("زيارة الموقع")
            }
            OutlinedButton(
              onClick = {
                ShareHelper.shareLink(context, "مقامات", BloggerApiService.BASE_URL)
              },
              modifier = Modifier.weight(1f).testTag("settings_share_site_button"),
            ) {
              Icon(imageVector = Icons.Filled.Share, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("مشاركة")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsSectionCard(
  icon: ImageVector,
  title: String,
  content: @Composable () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      content()
    }
  }
}

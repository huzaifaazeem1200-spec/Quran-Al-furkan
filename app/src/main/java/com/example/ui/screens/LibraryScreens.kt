package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QueueItemEntity
import com.example.data.QuranCatalog
import com.example.data.Reciter
import com.example.data.Surah
import com.example.ui.NoorUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGlass

@Composable
fun FavoritesScreen(
  state: NoorUiState,
  onPlaySurah: (Surah, Reciter) -> Unit,
  onSelectReciter: (Reciter) -> Unit,
  onToggleFavoriteSurah: (Int) -> Unit,
  onToggleFavoriteReciter: (Reciter) -> Unit,
  onAddToQueue: (Surah, Reciter) -> Unit,
  onGoToBrowse: () -> Unit,
  contentPadding: PaddingValues,
) {
  val t = NoorGlass.tokens
  val favReciters = QuranCatalog.reciters.filter { state.favoriteReciterIds.contains(it.id) }
  val favSurahs = QuranCatalog.surahs.filter { state.favoriteSurahNumbers.contains(it.number) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 6.dp),
      ) {
        Text(
          text = stringResource(R.string.nav_favorites),
          style = MaterialTheme.typography.headlineMedium,
          color = t.inkPrimary,
        )
        Text(
          text = "Your saved reciters and surahs for calm return listening",
          style = MaterialTheme.typography.bodySmall,
          color = t.inkSecondary,
        )
      }
    }

    if (favReciters.isEmpty() && favSurahs.isEmpty()) {
      item {
        GlassEmptyStateCard(
          title = stringResource(R.string.favorites_empty_title),
          body = stringResource(R.string.favorites_empty_body),
          actionLabel = "Explore Surahs",
          onAction = onGoToBrowse,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
      }
    } else {
      if (favReciters.isNotEmpty()) {
        item {
          Text(
            text = "Saved Reciters",
            style = MaterialTheme.typography.titleLarge,
            color = t.inkPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
          )
        }
        item {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            items(favReciters, key = { it.id }) { reciter ->
              GlassCard(
                modifier = Modifier.width(210.dp),
                shape = RoundedCornerShape(22.dp),
                strong = true,
                onClick = { onSelectReciter(reciter) },
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = reciter.nameArabic,
                      fontFamily = AmiriFontFamily,
                      fontSize = 18.sp,
                      color = t.accent,
                    )
                    Text(
                      text = reciter.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = t.inkPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = reciter.origin,
                      style = MaterialTheme.typography.bodySmall,
                      color = t.inkSecondary,
                      maxLines = 1,
                    )
                  }
                  IconButton(onClick = { onToggleFavoriteReciter(reciter) }) {
                    Icon(
                      imageVector = Icons.Rounded.Favorite,
                      contentDescription = "Remove ${reciter.name} from favorites",
                      tint = t.heartRose,
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (favSurahs.isNotEmpty()) {
        item {
          Text(
            text = "Saved Surahs (${favSurahs.size})",
            style = MaterialTheme.typography.titleLarge,
            color = t.inkPrimary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
          )
        }
        items(favSurahs, key = { it.number }) { surah ->
          val isCurrent = state.currentSurah.number == surah.number
          val isCached = state.cachedTrackKeys.contains("${state.selectedReciter.id}_${surah.number}")
          SurahGlassRow(
            surah = surah,
            isCurrent = isCurrent,
            isPlaying = isCurrent && state.player.isPlaying,
            isFavorite = true,
            isOfflineReady = isCached,
            onClick = { onPlaySurah(surah, state.selectedReciter) },
            onFavoriteClick = { onToggleFavoriteSurah(surah.number) },
            onAddQueueClick = { onAddToQueue(surah, state.selectedReciter) },
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun QueueScreen(
  state: NoorUiState,
  onPlayQueueItem: (QueueItemEntity) -> Unit,
  onMoveUp: (Long) -> Unit,
  onMoveDown: (Long) -> Unit,
  onRemoveItem: (QueueItemEntity) -> Unit,
  onDownloadItem: (Surah, Reciter) -> Unit,
  onDeleteOffline: (Int, String) -> Unit,
  onClearQueue: () -> Unit,
  onGoToBrowse: () -> Unit,
  contentPadding: PaddingValues,
) {
  val t = NoorGlass.tokens

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Offline Queue",
            style = MaterialTheme.typography.headlineMedium,
            color = t.inkPrimary,
          )
          Text(
            text = "${state.queueItems.size} queued · ${state.cachedTrackKeys.size} saved offline",
            style = MaterialTheme.typography.bodySmall,
            color = t.inkSecondary,
          )
        }
        if (state.queueItems.isNotEmpty()) {
          TextButton(
            onClick = onClearQueue,
            modifier = Modifier.testTag("clear_queue_button"),
          ) {
            Text("Clear", color = t.accent, style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    if (state.queueItems.isEmpty()) {
      item {
        GlassEmptyStateCard(
          title = stringResource(R.string.queue_empty_title),
          body = stringResource(R.string.queue_empty_body),
          actionLabel = "Browse Recitations",
          onAction = onGoToBrowse,
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
      }
    } else {
      itemsIndexed(state.queueItems, key = { _, item -> item.id }) { index, item ->
        val surah = QuranCatalog.surahByNumber(item.surahNumber)
        val reciter = QuranCatalog.reciterById(item.reciterId)
        val key = "${reciter.id}_${surah.number}"
        val isDownloaded = state.cachedTrackKeys.contains(key)
        val progress = state.downloadingKeys[key]
        val isCurrent = state.currentSurah.number == surah.number && state.currentReciter.id == reciter.id

        QueueItemGlassCard(
          index = index,
          total = state.queueItems.size,
          surah = surah,
          reciter = reciter,
          isCurrent = isCurrent,
          isPlaying = isCurrent && state.player.isPlaying,
          isDownloaded = isDownloaded,
          downloadProgress = progress,
          onPlay = { onPlayQueueItem(item) },
          onMoveUp = { onMoveUp(item.id) },
          onMoveDown = { onMoveDown(item.id) },
          onDownloadOrDelete = {
            if (isDownloaded) {
              onDeleteOffline(surah.number, reciter.id)
            } else {
              onDownloadItem(surah, reciter)
            }
          },
          onRemove = { onRemoveItem(item) },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }
  }
}

@Composable
private fun QueueItemGlassCard(
  index: Int,
  total: Int,
  surah: Surah,
  reciter: Reciter,
  isCurrent: Boolean,
  isPlaying: Boolean,
  isDownloaded: Boolean,
  downloadProgress: Float?,
  onPlay: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onDownloadOrDelete: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .testTag("queue_item_${surah.number}"),
    shape = RoundedCornerShape(22.dp),
    strong = isCurrent,
    onClick = onPlay,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (isCurrent) t.accent else t.accentSoft),
          contentAlignment = Alignment.Center,
        ) {
          if (isPlaying) {
            RecitationBars(color = if (t.isDark) Color(0xFF042235) else Color.White)
          } else {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = "Play ${surah.nameEnglish}",
              tint = if (isCurrent) {
                if (t.isDark) Color(0xFF042235) else Color.White
              } else {
                t.accent
              },
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "${surah.number}. ${surah.nameEnglish}",
              style = MaterialTheme.typography.titleMedium,
              color = if (isCurrent) t.accent else t.inkPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (isDownloaded) {
              Text(
                text = "Offline",
                style = MaterialTheme.typography.labelSmall,
                color = t.successTeal,
              )
            }
          }
          Text(
            text = "${reciter.name} · ${surah.juzSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = t.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = surah.nameArabic,
          fontFamily = AmiriFontFamily,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = t.inkPrimary,
          modifier = Modifier.padding(end = 10.dp),
        )
      }

      // Reorder & Offline Action Row (all 48dp accessible touch targets)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onMoveUp,
          enabled = index > 0,
          modifier = Modifier.testTag("queue_up_${surah.number}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ArrowUpward,
            contentDescription = "Move ${surah.nameEnglish} up",
            tint = if (index > 0) t.inkSecondary else t.inkTertiary.copy(alpha = 0.35f),
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onMoveDown,
          enabled = index < total - 1,
          modifier = Modifier.testTag("queue_down_${surah.number}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ArrowDownward,
            contentDescription = "Move ${surah.nameEnglish} down",
            tint = if (index < total - 1) t.inkSecondary else t.inkTertiary.copy(alpha = 0.35f),
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = onDownloadOrDelete,
          enabled = downloadProgress == null,
          modifier = Modifier.testTag("queue_offline_${surah.number}"),
        ) {
          if (downloadProgress != null) {
            CircularProgressIndicator(
              progress = { downloadProgress.coerceIn(0.05f, 1f) },
              modifier = Modifier.size(18.dp),
              color = t.accent,
              strokeWidth = 2.dp,
            )
          } else {
            Icon(
              imageVector = if (isDownloaded) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
              contentDescription = if (isDownloaded) "Remove offline copy" else "Save offline",
              tint = if (isDownloaded) t.successTeal else t.accent,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        IconButton(
          onClick = onRemove,
          modifier = Modifier.testTag("queue_remove_${surah.number}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Remove ${surah.nameEnglish} from queue",
            tint = t.inkTertiary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun GlassEmptyStateCard(
  title: String,
  body: String,
  actionLabel: String,
  onAction: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  GlassCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_sanctuary_1797657196722),
        contentDescription = title,
        modifier = Modifier
          .fillMaxWidth(0.8f)
          .height(150.dp)
          .clip(RoundedCornerShape(20.dp)),
        contentScale = ContentScale.Crop,
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = t.inkPrimary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = t.inkSecondary,
        textAlign = TextAlign.Center,
      )
      Button(
        onClick = onAction,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
          containerColor = t.accent,
          contentColor = if (t.isDark) Color(0xFF042235) else Color.White,
        ),
      ) {
        Text(actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

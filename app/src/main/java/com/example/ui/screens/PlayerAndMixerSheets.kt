package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NoorUiState
import com.example.ui.RepeatMode
import com.example.ui.SleepTimerOption
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GlassPillChip
import com.example.ui.formatCountdown
import com.example.ui.formatTimeMs
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGlass

@Composable
fun MiniPlayerBar(
  state: NoorUiState,
  onExpand: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onOpenAmbient: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  val progress = if (state.player.durationMs > 0L) {
    (state.player.positionMs.toFloat() / state.player.durationMs.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }

  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .testTag("mini_player_bar"),
    shape = RoundedCornerShape(26.dp),
    strong = true,
    elevation = 14.dp,
    onClick = onExpand,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_player_orb_bg_1797657196718),
            contentDescription = "Now playing orb",
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
          )
          if (state.player.isPlaying) {
            RecitationBars(color = Color.White)
          }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = state.currentSurah.nameEnglish,
              style = MaterialTheme.typography.titleMedium,
              color = t.inkPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = state.currentSurah.nameArabic,
              fontFamily = AmiriFontFamily,
              fontSize = 15.sp,
              color = t.accent,
              maxLines = 1,
            )
          }
          val statusSuffix = when {
            state.player.isBuffering -> " · Buffering…"
            state.ambient.masterEnabled -> " · Ambient On"
            else -> ""
          }
          Text(
            text = "${state.currentReciter.name} · ${stringResource(R.string.app_name)}$statusSuffix",
            style = MaterialTheme.typography.bodySmall,
            color = t.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(
          onClick = onOpenAmbient,
          modifier = Modifier.testTag("mini_ambient_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Air,
            contentDescription = "Open ambient mixer",
            tint = if (state.ambient.masterEnabled) t.accent else t.inkSecondary,
            modifier = Modifier.size(20.dp),
          )
        }

        if (state.player.isBuffering) {
          Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(22.dp),
              color = t.accent,
              strokeWidth = 2.4.dp,
            )
          }
        } else {
          GlassCircleIconButton(
            icon = if (state.player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (state.player.isPlaying) "Pause recitation" else "Play recitation",
            onClick = onTogglePlayPause,
            highlighted = true,
            visualSize = 38.dp,
            iconSize = 22.dp,
            modifier = Modifier.testTag("mini_play_pause_button"),
          )
        }

        IconButton(
          onClick = onNext,
          modifier = Modifier.testTag("mini_next_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = "Next surah",
            tint = t.inkPrimary,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
          .fillMaxWidth()
          .height(2.5.dp),
        color = t.accent,
        trackColor = t.accent.copy(alpha = 0.14f),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
  state: NoorUiState,
  onDismiss: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onCycleRepeat: () -> Unit,
  onToggleShuffle: () -> Unit,
  onSetSpeed: (Float) -> Unit,
  onToggleFavorite: () -> Unit,
  onAddToQueue: () -> Unit,
  onDownloadOrDeleteOffline: () -> Unit,
  onOpenAmbientMixer: () -> Unit,
  onOpenAyahs: () -> Unit,
  onDismissError: () -> Unit,
) {
  val t = NoorGlass.tokens
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val isFav = state.favoriteSurahNumbers.contains(state.currentSurah.number)
  val trackKey = "${state.currentReciter.id}_${state.currentSurah.number}"
  val isOffline = state.cachedTrackKeys.contains(trackKey)
  val downloadProgress = state.downloadingKeys[trackKey]

  val inf = rememberInfiniteTransition(label = "orbPulse")
  val pulseScale by inf.animateFloat(
    initialValue = 0.96f,
    targetValue = if (state.player.isPlaying) 1.045f else 0.98f,
    animationSpec = infiniteRepeatable(
      tween(2600, easing = FastOutSlowInEasing),
      AnimRepeatMode.Reverse,
    ),
    label = "pulseScale",
  )

  var isDragging by remember { mutableStateOf(false) }
  var dragPositionMs by remember { mutableFloatStateOf(0f) }
  val displayedPosMs = if (isDragging) dragPositionMs.toLong() else state.player.positionMs
  val durationMs = state.player.durationMs.coerceAtLeast(1L)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = if (t.isDark) Color(0xFF0A1B2C) else Color(0xFFF1F8FD),
    contentColor = t.inkPrimary,
    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    dragHandle = null,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Header bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_player_sheet"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close player",
            tint = t.inkPrimary,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${stringResource(R.string.app_name)} · ${stringResource(R.string.recitation_label).uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = t.accent,
          )
          Text(
            text = "${state.currentSurah.juzSummary} · ${state.currentSurah.revelationType.label}",
            style = MaterialTheme.typography.labelMedium,
            color = t.inkSecondary,
          )
        }
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("player_favorite_button"),
        ) {
          Icon(
            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFav) "Remove favorite" else "Add favorite",
            tint = if (isFav) t.heartRose else t.inkPrimary,
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      // Luminous Liquid Glass Resonance Orb
      Box(
        modifier = Modifier.size(240.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(230.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                colors = listOf(t.accent.copy(alpha = if (t.isDark) 0.34f else 0.24f), Color.Transparent)
              )
            )
        )
        Box(
          modifier = Modifier
            .size(198.dp)
            .clip(CircleShape)
            .border(1.5.dp, t.glassBorder, CircleShape)
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_player_orb_bg_1797657196718),
            contentDescription = "Recitation liquid glass orb",
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, Color.Black.copy(alpha = 0.26f))
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = state.currentSurah.nameArabic,
              fontFamily = AmiriFontFamily,
              fontSize = 36.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      Spacer(Modifier.height(16.dp))

      // Surah & Reciter Titles
      Text(
        text = "${state.currentSurah.number}. ${state.currentSurah.nameEnglish}",
        style = MaterialTheme.typography.headlineMedium,
        color = t.inkPrimary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "${state.currentSurah.nameMeaning} · ${state.currentSurah.ayahCount} ayahs",
        style = MaterialTheme.typography.bodyMedium,
        color = t.inkSecondary,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = state.currentReciter.name,
        style = MaterialTheme.typography.titleMedium,
        color = t.accent,
      )
      Spacer(Modifier.height(10.dp))
      GlassPillChip(
        label = "${stringResource(R.string.tab_ayahs_ar)}  Read Ayahs",
        selected = false,
        onClick = onOpenAyahs,
        modifier = Modifier.testTag("player_read_ayahs_chip"),
      )

      // Error state banner (honest feedback with Retry)
      AnimatedVisibility(visible = state.player.errorMessage != null) {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
          shape = RoundedCornerShape(16.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = state.player.errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = t.heartRose,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = {
              onDismissError()
              onTogglePlayPause()
            }) {
              Text("Retry", color = t.accent)
            }
          }
        }
      }

      Spacer(Modifier.height(18.dp))

      // Scrubber
      Slider(
        value = displayedPosMs.toFloat().coerceIn(0f, durationMs.toFloat()),
        onValueChange = {
          isDragging = true
          dragPositionMs = it
        },
        onValueChangeFinished = {
          onSeekTo(dragPositionMs.toLong())
          isDragging = false
        },
        valueRange = 0f..durationMs.toFloat(),
        colors = SliderDefaults.colors(
          thumbColor = t.accent,
          activeTrackColor = t.accent,
          inactiveTrackColor = t.accent.copy(alpha = 0.2f),
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("player_scrubber"),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatTimeMs(displayedPosMs),
          style = MaterialTheme.typography.labelMedium,
          color = t.inkSecondary,
        )
        Text(
          text = if (state.player.isBuffering) "Loading…" else formatTimeMs(state.player.durationMs),
          style = MaterialTheme.typography.labelMedium,
          color = t.inkSecondary,
        )
      }

      Spacer(Modifier.height(14.dp))

      // Transport Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onToggleShuffle,
          modifier = Modifier.testTag("player_shuffle_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shuffle,
            contentDescription = "Toggle shuffle",
            tint = if (state.shuffleEnabled) t.accent else t.inkTertiary,
          )
        }
        GlassCircleIconButton(
          icon = Icons.Rounded.SkipPrevious,
          contentDescription = "Previous surah",
          onClick = onPrevious,
          visualSize = 48.dp,
          iconSize = 28.dp,
          modifier = Modifier.testTag("player_prev_button"),
        )
        if (state.player.isBuffering) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .clip(CircleShape)
              .background(t.accent),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(28.dp),
              color = if (t.isDark) Color(0xFF042235) else Color.White,
              strokeWidth = 3.dp,
            )
          }
        } else {
          GlassCircleIconButton(
            icon = if (state.player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (state.player.isPlaying) "Pause recitation" else "Play recitation",
            onClick = onTogglePlayPause,
            highlighted = true,
            visualSize = 68.dp,
            iconSize = 36.dp,
            modifier = Modifier.testTag("player_play_pause_button"),
          )
        }
        GlassCircleIconButton(
          icon = Icons.Rounded.SkipNext,
          contentDescription = "Next surah",
          onClick = onNext,
          visualSize = 48.dp,
          iconSize = 28.dp,
          modifier = Modifier.testTag("player_next_button"),
        )
        IconButton(
          onClick = onCycleRepeat,
          modifier = Modifier.testTag("player_repeat_button"),
        ) {
          Icon(
            imageVector = if (state.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            contentDescription = "Repeat mode: ${state.repeatMode.label}",
            tint = if (state.repeatMode != RepeatMode.OFF) t.accent else t.inkTertiary,
          )
        }
      }

      Spacer(Modifier.height(18.dp))

      // Playback Speed Pills
      val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
      ) {
        items(speeds) { speed ->
          val label = if (speed == 1.0f) "1x" else "${speed}x"
          GlassPillChip(
            label = label,
            selected = state.player.playbackSpeed == speed,
            onClick = { onSetSpeed(speed) },
            modifier = Modifier.testTag("speed_${label}"),
          )
        }
      }

      Spacer(Modifier.height(18.dp))

      // Utility Glass Bar: Ambient Mixer, Add Queue, Save Offline, Sleep Timer status
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PlayerUtilityAction(
            icon = Icons.Rounded.Air,
            label = if (state.ambient.masterEnabled) "Ambient On" else "Ambient",
            active = state.ambient.masterEnabled,
            onClick = onOpenAmbientMixer,
            modifier = Modifier.testTag("player_open_ambient"),
          )
          PlayerUtilityAction(
            icon = Icons.Rounded.PlaylistAdd,
            label = "Queue",
            active = false,
            onClick = onAddToQueue,
            modifier = Modifier.testTag("player_add_queue"),
          )
          PlayerUtilityAction(
            icon = if (isOffline) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
            label = when {
              downloadProgress != null -> "${(downloadProgress * 100).toInt()}%"
              isOffline -> stringResource(R.string.offline_ready)
              else -> stringResource(R.string.save_offline)
            },
            active = isOffline,
            onClick = onDownloadOrDeleteOffline,
            modifier = Modifier.testTag("player_offline_button"),
          )
          val sleepLabel = when {
            state.sleepRemainingSeconds != null -> formatCountdown(state.sleepRemainingSeconds)
            state.sleepTimerOption == SleepTimerOption.END_OF_SURAH -> "End"
            else -> "Timer"
          }
          PlayerUtilityAction(
            icon = Icons.Rounded.Bedtime,
            label = sleepLabel,
            active = state.sleepTimerOption != SleepTimerOption.OFF,
            onClick = onOpenAmbientMixer,
            modifier = Modifier.testTag("player_sleep_button"),
          )
        }
      }
    }
  }
}

@Composable
private fun PlayerUtilityAction(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(role = Role.Button, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (active) t.accent else t.inkSecondary,
      modifier = Modifier.size(21.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (active) t.accent else t.inkSecondary,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbientMixerSheet(
  state: NoorUiState,
  onDismiss: () -> Unit,
  onToggleMaster: (Boolean) -> Unit,
  onRainChange: (Float) -> Unit,
  onBirdsChange: (Float) -> Unit,
  onWindChange: (Float) -> Unit,
  onApplyPreset: (Float, Float, Float, Boolean) -> Unit,
  onSelectSleepTimer: (SleepTimerOption) -> Unit,
) {
  val t = NoorGlass.tokens
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = if (t.isDark) Color(0xFF0B1C2D) else Color(0xFFF3F9FE),
    contentColor = t.inkPrimary,
    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 24.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header + Master Toggle (OFF by default)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.ambient_mixer),
            style = MaterialTheme.typography.headlineSmall,
            color = t.inkPrimary,
          )
          Text(
            text = stringResource(R.string.ambient_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = t.inkSecondary,
          )
        }
        Switch(
          checked = state.ambient.masterEnabled,
          onCheckedChange = onToggleMaster,
          colors = SwitchDefaults.colors(
            checkedThumbColor = if (t.isDark) Color(0xFF042235) else Color.White,
            checkedTrackColor = t.accent,
          ),
          modifier = Modifier.testTag("ambient_master_switch"),
        )
      }

      // Quick Presets
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          GlassPillChip(
            label = "Gentle Rain",
            selected = state.ambient.masterEnabled && state.ambient.rainVolume > 0.5f && state.ambient.birdsVolume < 0.1f,
            onClick = { onApplyPreset(0.68f, 0.0f, 0.22f, true) },
            modifier = Modifier.testTag("preset_rain"),
          )
        }
        item {
          GlassPillChip(
            label = "Fajr Breeze",
            selected = state.ambient.masterEnabled && state.ambient.birdsVolume > 0.35f && state.ambient.windVolume > 0.3f,
            onClick = { onApplyPreset(0.10f, 0.50f, 0.48f, true) },
            modifier = Modifier.testTag("preset_fajr"),
          )
        }
        item {
          GlassPillChip(
            label = "Forest Calm",
            selected = state.ambient.masterEnabled && state.ambient.rainVolume in 0.25f..0.45f && state.ambient.birdsVolume >= 0.4f,
            onClick = { onApplyPreset(0.35f, 0.45f, 0.30f, true) },
            modifier = Modifier.testTag("preset_forest"),
          )
        }
        item {
          GlassPillChip(
            label = "Pure Silence",
            selected = !state.ambient.masterEnabled,
            onClick = { onToggleMaster(false) },
            modifier = Modifier.testTag("preset_off"),
          )
        }
      }

      // Independent Volume Sliders
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          AmbientSliderRow(
            icon = Icons.Rounded.WaterDrop,
            label = stringResource(R.string.ambient_rain),
            value = state.ambient.rainVolume,
            enabled = state.ambient.masterEnabled,
            onValueChange = onRainChange,
            tag = "slider_rain",
          )
          AmbientSliderRow(
            icon = Icons.Rounded.Forest,
            label = stringResource(R.string.ambient_birds),
            value = state.ambient.birdsVolume,
            enabled = state.ambient.masterEnabled,
            onValueChange = onBirdsChange,
            tag = "slider_birds",
          )
          AmbientSliderRow(
            icon = Icons.Rounded.Air,
            label = stringResource(R.string.ambient_wind),
            value = state.ambient.windVolume,
            enabled = state.ambient.masterEnabled,
            onValueChange = onWindChange,
            tag = "slider_wind",
          )
        }
      }

      // Integrated Sleep Timer
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Bedtime,
              contentDescription = null,
              tint = t.accent,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.sleep_timer),
              style = MaterialTheme.typography.titleMedium,
              color = t.inkPrimary,
            )
          }
          if (state.sleepRemainingSeconds != null) {
            Surface(
              shape = CircleShape,
              color = t.accentSoft,
            ) {
              Text(
                text = "Fades in ${formatCountdown(state.sleepRemainingSeconds)}",
                style = MaterialTheme.typography.labelMedium,
                color = t.accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(SleepTimerOption.entries) { option ->
            GlassPillChip(
              label = option.label,
              selected = state.sleepTimerOption == option,
              onClick = { onSelectSleepTimer(option) },
              modifier = Modifier.testTag("sleep_${option.name.lowercase()}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AmbientSliderRow(
  icon: ImageVector,
  label: String,
  value: Float,
  enabled: Boolean,
  onValueChange: (Float) -> Unit,
  tag: String,
) {
  val t = NoorGlass.tokens
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (enabled) t.accent else t.inkTertiary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          color = if (enabled) t.inkPrimary else t.inkSecondary,
        )
      }
      Text(
        text = "${(value * 100).toInt()}%",
        style = MaterialTheme.typography.labelMedium,
        color = if (enabled) t.accent else t.inkTertiary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      enabled = enabled,
      colors = SliderDefaults.colors(
        thumbColor = t.accent,
        activeTrackColor = t.accent,
        inactiveTrackColor = t.accent.copy(alpha = 0.16f),
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag(tag),
    )
  }
}

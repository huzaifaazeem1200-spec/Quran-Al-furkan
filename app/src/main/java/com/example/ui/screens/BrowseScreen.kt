package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.data.QuranCatalog
import com.example.data.Reciter
import com.example.data.RevelationType
import com.example.data.Surah
import com.example.ui.NoorUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.GlassPillChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGlass

@Composable
fun BrowseScreen(
  state: NoorUiState,
  onSelectReciter: (Reciter) -> Unit,
  onToggleFavoriteReciter: (Reciter) -> Unit,
  onPlaySurah: (Surah, Reciter) -> Unit,
  onToggleFavoriteSurah: (Int) -> Unit,
  onAddToQueue: (Surah, Reciter) -> Unit,
  onSearchChange: (String) -> Unit,
  onSelectJuz: (Int?) -> Unit,
  onSelectRevelation: (RevelationType?) -> Unit,
  onClearFilters: () -> Unit,
  onOpenAmbientSheet: () -> Unit,
  onOpenReflectSheet: (com.example.ui.ReflectTab) -> Unit,
  onToggleTheme: () -> Unit,
  contentPadding: PaddingValues,
) {
  val t = NoorGlass.tokens
  val filteredSurahs = remember(state.searchQuery, state.selectedJuz, state.selectedRevelation) {
    val q = state.searchQuery.trim().lowercase()
    QuranCatalog.surahs.filter { surah ->
      val matchesSearch = q.isEmpty() ||
        surah.nameEnglish.lowercase().contains(q) ||
        surah.nameMeaning.lowercase().contains(q) ||
        surah.nameArabic.contains(q) ||
        surah.number.toString() == q ||
        surah.paddedNumber.contains(q)
      val matchesJuz = state.selectedJuz == null || surah.juzRange.contains(state.selectedJuz)
      val matchesRev = state.selectedRevelation == null || surah.revelationType == state.selectedRevelation
      matchesSearch && matchesJuz && matchesRev
    }
  }

  val hasFilters = state.searchQuery.isNotBlank() || state.selectedJuz != null || state.selectedRevelation != null

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Header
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
            text = stringResource(R.string.app_name),
            fontFamily = AmiriFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = t.inkPrimary,
          )
          Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.bodySmall,
            color = t.inkSecondary,
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassPillChip(
            label = if (state.ambient.masterEnabled) "Ambient On" else "Mixer",
            selected = state.ambient.masterEnabled,
            leadingIcon = Icons.Rounded.Air,
            onClick = onOpenAmbientSheet,
            modifier = Modifier.testTag("top_ambient_button"),
          )
          GlassCircleIconButton(
            icon = if (t.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            contentDescription = if (t.isDark) "Switch to daylight glass" else "Switch to midnight glass",
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button"),
          )
        }
      }
    }

    // Compact Read & Reflect hub strip (Ayahs, Duas, Hadiths)
    item {
      GlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("read_reflect_strip"),
        shape = RoundedCornerShape(22.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.padding(end = 8.dp)) {
            Text(
              text = stringResource(R.string.read_reflect_title),
              style = MaterialTheme.typography.titleSmall,
              color = t.inkPrimary,
            )
            Text(
              text = "Ayahs · Duas · Hadiths",
              style = MaterialTheme.typography.labelSmall,
              color = t.inkSecondary,
            )
          }
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            item {
              GlassPillChip(
                label = stringResource(R.string.tab_ayahs_ar),
                selected = false,
                onClick = { onOpenReflectSheet(com.example.ui.ReflectTab.AYAHS) },
                modifier = Modifier.testTag("open_ayahs_chip"),
              )
            }
            item {
              GlassPillChip(
                label = stringResource(R.string.tab_duas_ar),
                selected = false,
                onClick = { onOpenReflectSheet(com.example.ui.ReflectTab.DUAS) },
                modifier = Modifier.testTag("open_duas_chip"),
              )
            }
            item {
              GlassPillChip(
                label = stringResource(R.string.tab_hadiths_ar),
                selected = false,
                onClick = { onOpenReflectSheet(com.example.ui.ReflectTab.HADITHS) },
                modifier = Modifier.testTag("open_hadiths_chip"),
              )
            }
          }
        }
      }
    }

    // Featured Yasir Al-Dosari Hero Card
    item {
      val featured = QuranCatalog.defaultReciter
      val isFeaturedFav = state.favoriteReciterIds.contains(featured.id)
      val isFeaturedSelected = state.selectedReciter.id == featured.id
      FeaturedReciterCard(
        reciter = featured,
        isFavorite = isFeaturedFav,
        isSelected = isFeaturedSelected,
        onPlayClick = {
          val firstSurah = QuranCatalog.surahs.first()
          onPlaySurah(firstSurah, featured)
        },
        onFavoriteClick = { onToggleFavoriteReciter(featured) },
        onSelectClick = { onSelectReciter(featured) },
        modifier = Modifier.padding(horizontal = 20.dp),
      )
    }

    // Reciters Carousel (Active + Coming Soon Placeholder Slots)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.reciters_title),
            style = MaterialTheme.typography.titleLarge,
            color = t.inkPrimary,
          )
          Text(
            text = "Active: ${state.selectedReciter.name}",
            style = MaterialTheme.typography.labelMedium,
            color = t.accent,
          )
        }
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(QuranCatalog.reciters, key = { it.id }) { reciter ->
            ReciterGlassChipCard(
              reciter = reciter,
              selected = state.selectedReciter.id == reciter.id,
              isFavorite = state.favoriteReciterIds.contains(reciter.id),
              onClick = { onSelectReciter(reciter) },
              onFavoriteClick = { onToggleFavoriteReciter(reciter) },
            )
          }
        }
      }
    }

    // Search Bar & Filters
    item {
      Column(
        modifier = Modifier.padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassSearchBar(
          query = state.searchQuery,
          onQueryChange = onSearchChange,
          modifier = Modifier.padding(horizontal = 20.dp),
        )
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          item {
            GlassPillChip(
              label = "All 114",
              selected = state.selectedJuz == null && state.selectedRevelation == null,
              onClick = {
                onSelectJuz(null)
                onSelectRevelation(null)
              },
              modifier = Modifier.testTag("filter_all"),
            )
          }
          item {
            GlassPillChip(
              label = "Makki",
              selected = state.selectedRevelation == RevelationType.MAKKI,
              onClick = { onSelectRevelation(RevelationType.MAKKI) },
              modifier = Modifier.testTag("filter_makki"),
            )
          }
          item {
            GlassPillChip(
              label = "Madani",
              selected = state.selectedRevelation == RevelationType.MADANI,
              onClick = { onSelectRevelation(RevelationType.MADANI) },
              modifier = Modifier.testTag("filter_madani"),
            )
          }
          items((1..30).toList(), key = { "juz_$it" }) { juz ->
            GlassPillChip(
              label = "Juz $juz",
              selected = state.selectedJuz == juz,
              onClick = { onSelectJuz(juz) },
              modifier = Modifier.testTag("filter_juz_$juz"),
            )
          }
        }
      }
    }

    // Section Title + Count
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (state.selectedJuz != null) "Juz ${state.selectedJuz} Surahs" else "Mushaf Order (1–114)",
          style = MaterialTheme.typography.titleLarge,
          color = t.inkPrimary,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "${filteredSurahs.size} surahs",
            style = MaterialTheme.typography.labelMedium,
            color = t.inkSecondary,
          )
          AnimatedVisibility(visible = hasFilters) {
            TextButton(onClick = onClearFilters) {
              Text("Reset", color = t.accent, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }

    // Empty Search State or 114 Surah List
    if (filteredSurahs.isEmpty()) {
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_empty_sanctuary_1797657196722),
              contentDescription = "No matching surahs",
              modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(140.dp)
                .clip(RoundedCornerShape(18.dp)),
              contentScale = ContentScale.Crop,
            )
            Text(
              text = stringResource(R.string.search_empty_title),
              style = MaterialTheme.typography.titleLarge,
              color = t.inkPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = stringResource(R.string.search_empty_body),
              style = MaterialTheme.typography.bodyMedium,
              color = t.inkSecondary,
              textAlign = TextAlign.Center,
            )
            Button(
              onClick = onClearFilters,
              shape = CircleShape,
              colors = ButtonDefaults.buttonColors(containerColor = t.accent),
              modifier = Modifier.testTag("clear_search_filters_button"),
            ) {
              Text("Show All 114 Surahs")
            }
          }
        }
      }
    } else {
      items(filteredSurahs, key = { it.number }) { surah ->
        val isCurrent = state.currentSurah.number == surah.number &&
          state.currentReciter.id == state.selectedReciter.id
        val isPlayingThis = isCurrent && state.player.isPlaying
        val isFav = state.favoriteSurahNumbers.contains(surah.number)
        val isCached = state.cachedTrackKeys.contains("${state.selectedReciter.id}_${surah.number}")
        SurahGlassRow(
          surah = surah,
          isCurrent = isCurrent,
          isPlaying = isPlayingThis,
          isFavorite = isFav,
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

@Composable
private fun FeaturedReciterCard(
  reciter: Reciter,
  isFavorite: Boolean,
  isSelected: Boolean,
  onPlayClick: () -> Unit,
  onFavoriteClick: () -> Unit,
  onSelectClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .height(186.dp)
      .testTag("featured_yasir_card"),
    shape = RoundedCornerShape(28.dp),
    strong = true,
    onClick = onSelectClick,
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_yasir_featured_1797657196261),
      contentDescription = "Featured liquid glass artwork for Yasir Al-Dosari",
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )
    // Soft translucent scrim ensuring crisp readable text over artwork in both light & dark mode
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.horizontalGradient(
            colors = if (t.isDark) {
              listOf(Color(0xE8081828), Color(0xBD0D243A), Color(0x38081828))
            } else {
              listOf(Color(0xEBEDF7FE), Color(0xB8E6F4FD), Color(0x22FFFFFF))
            }
          )
        )
    )
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = t.accent.copy(alpha = if (t.isDark) 0.25f else 0.14f),
          border = androidx.compose.foundation.BorderStroke(1.dp, t.accent.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Verified,
              contentDescription = null,
              tint = t.accent,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = stringResource(R.string.featured_reciter),
              style = MaterialTheme.typography.labelMedium,
              color = t.inkPrimary,
            )
          }
        }
        IconButton(
          onClick = onFavoriteClick,
          modifier = Modifier.testTag("featured_favorite_button"),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove Yasir Al-Dosari from favorites" else "Favorite Yasir Al-Dosari",
            tint = if (isFavorite) t.heartRose else t.inkPrimary,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = reciter.nameArabic,
          fontFamily = AmiriFontFamily,
          fontSize = 22.sp,
          fontWeight = FontWeight.Bold,
          color = t.accent,
        )
        Text(
          text = reciter.name,
          style = MaterialTheme.typography.headlineMedium,
          color = t.inkPrimary,
        )
        Text(
          text = "${reciter.style} · ${reciter.origin}",
          style = MaterialTheme.typography.bodySmall,
          color = t.inkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onPlayClick,
          shape = CircleShape,
          colors = ButtonDefaults.buttonColors(
            containerColor = t.accent,
            contentColor = if (t.isDark) Color(0xFF042235) else Color.White,
          ),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          modifier = Modifier.testTag("featured_play_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = "Play Al-Fatihah",
            style = MaterialTheme.typography.labelLarge,
          )
        }
        if (isSelected) {
          Text(
            text = "Selected",
            style = MaterialTheme.typography.labelMedium,
            color = t.accent,
          )
        }
      }
    }
  }
}

@Composable
private fun ReciterGlassChipCard(
  reciter: Reciter,
  selected: Boolean,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onFavoriteClick: () -> Unit,
) {
  val t = NoorGlass.tokens
  val cardBorder = if (selected) t.accent else t.glassBorder
  GlassCard(
    modifier = Modifier
      .width(172.dp)
      .border(width = if (selected) 1.5.dp else 0.dp, color = cardBorder, shape = RoundedCornerShape(22.dp))
      .testTag("reciter_card_${reciter.id}"),
    shape = RoundedCornerShape(22.dp),
    strong = selected,
    onClick = onClick,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = if (reciter.isPlaceholder) t.glassFillSubtle else t.accentSoft,
        ) {
          Text(
            text = reciter.accentTag.ifEmpty { "Reciter" },
            style = MaterialTheme.typography.labelSmall,
            color = if (reciter.isPlaceholder) t.inkTertiary else t.accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        if (!reciter.isPlaceholder) {
          IconButton(
            onClick = onFavoriteClick,
            modifier = Modifier.testTag("fav_reciter_${reciter.id}"),
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = "Favorite ${reciter.name}",
              tint = if (isFavorite) t.heartRose else t.inkTertiary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
      Text(
        text = reciter.nameArabic,
        fontFamily = AmiriFontFamily,
        fontSize = 18.sp,
        color = if (reciter.isPlaceholder) t.inkTertiary else t.inkPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = reciter.name,
        style = MaterialTheme.typography.titleMedium,
        color = if (reciter.isPlaceholder) t.inkSecondary else t.inkPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = if (reciter.isPlaceholder) stringResource(R.string.reciter_slot_soon) else reciter.origin,
        style = MaterialTheme.typography.bodySmall,
        color = t.inkTertiary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun GlassSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  GlassCard(
    modifier = modifier.fillMaxWidth(),
    shape = CircleShape,
    strong = true,
    elevation = 4.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = t.accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.width(10.dp))
      Box(
        modifier = Modifier
          .weight(1f)
          .padding(vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (query.isEmpty()) {
          Text(
            text = stringResource(R.string.search_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = t.inkTertiary,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = t.inkPrimary),
          cursorBrush = SolidColor(t.accent),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("surah_search_input"),
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.testTag("clear_search_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Clear search",
            tint = t.inkSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      } else {
        Spacer(Modifier.width(12.dp))
      }
    }
  }
}

@Composable
fun SurahGlassRow(
  surah: Surah,
  isCurrent: Boolean,
  isPlaying: Boolean,
  isFavorite: Boolean,
  isOfflineReady: Boolean,
  onClick: () -> Unit,
  onFavoriteClick: () -> Unit,
  onAddQueueClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = NoorGlass.tokens
  GlassCard(
    modifier = modifier
      .fillMaxWidth()
      .then(
        if (isCurrent) {
          Modifier.border(1.2.dp, t.accent.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
        } else {
          Modifier
        }
      )
      .testTag("surah_row_${surah.number}"),
    shape = RoundedCornerShape(22.dp),
    strong = isCurrent,
    elevation = if (isCurrent) 8.dp else 3.dp,
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Surah number glass badge or active resonance bars
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(if (isCurrent) t.accent else t.accentSoft),
        contentAlignment = Alignment.Center,
      ) {
        if (isPlaying) {
          RecitationBars(color = if (t.isDark) Color(0xFF042235) else Color.White)
        } else {
          Text(
            text = surah.number.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = if (isCurrent) {
              if (t.isDark) Color(0xFF042235) else Color.White
            } else {
              t.accent
            },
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
            text = surah.nameEnglish,
            style = MaterialTheme.typography.titleMedium,
            color = if (isCurrent) t.accent else t.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isOfflineReady) {
            Icon(
              imageVector = Icons.Rounded.CloudDone,
              contentDescription = "Available offline",
              tint = t.successTeal,
              modifier = Modifier.size(14.dp),
            )
          }
        }
        Text(
          text = "${surah.nameMeaning} · ${surah.ayahCount} ayahs · ${surah.juzSummary}",
          style = MaterialTheme.typography.bodySmall,
          color = t.inkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Text(
        text = surah.nameArabic,
        fontFamily = AmiriFontFamily,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        color = if (isCurrent) t.accent else t.inkPrimary,
        modifier = Modifier.padding(horizontal = 6.dp),
      )

      IconButton(
        onClick = onFavoriteClick,
        modifier = Modifier.testTag("fav_surah_${surah.number}"),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = if (isFavorite) "Remove ${surah.nameEnglish} from favorites" else "Save ${surah.nameEnglish} to favorites",
          tint = if (isFavorite) t.heartRose else t.inkTertiary,
          modifier = Modifier.size(20.dp),
        )
      }

      IconButton(
        onClick = onAddQueueClick,
        modifier = Modifier.testTag("queue_add_${surah.number}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = "Add ${surah.nameEnglish} to queue",
          tint = t.inkSecondary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun RecitationBars(color: Color, modifier: Modifier = Modifier) {
  val inf = rememberInfiniteTransition(label = "bars")
  val h1 by inf.animateFloat(
    initialValue = 0.35f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(tween(420), AnimRepeatMode.Reverse),
    label = "h1",
  )
  val h2 by inf.animateFloat(
    initialValue = 0.95f,
    targetValue = 0.3f,
    animationSpec = infiniteRepeatable(tween(520), AnimRepeatMode.Reverse),
    label = "h2",
  )
  val h3 by inf.animateFloat(
    initialValue = 0.45f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(tween(380), AnimRepeatMode.Reverse),
    label = "h3",
  )
  Row(
    modifier = modifier.height(18.dp),
    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(Modifier.width(3.dp).height((16 * h1).dp).clip(CircleShape).background(color))
    Box(Modifier.width(3.dp).height((16 * h2).dp).clip(CircleShape).background(color))
    Box(Modifier.width(3.dp).height((16 * h3).dp).clip(CircleShape).background(color))
  }
}

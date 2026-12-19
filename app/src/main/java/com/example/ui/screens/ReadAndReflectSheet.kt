package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AyahVerse
import com.example.data.DuaCategory
import com.example.data.DuaItem
import com.example.data.HadithItem
import com.example.data.QuranCatalog
import com.example.data.ReflectionCatalog
import com.example.data.Surah
import com.example.ui.NoorUiState
import com.example.ui.ReflectTab
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillChip
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadAndReflectSheet(
  state: NoorUiState,
  onDismiss: () -> Unit,
  onSelectTab: (ReflectTab) -> Unit,
  onSelectAyahSurah: (Int) -> Unit,
  onToggleTranslation: () -> Unit,
  onPlaySurah: (Surah) -> Unit,
  onToggleFavoriteDua: (DuaItem) -> Unit,
  onCopied: (String) -> Unit,
) {
  val t = NoorGlass.tokens
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val clipboard = LocalClipboardManager.current

  fun copyText(text: String, label: String) {
    clipboard.setText(AnnotatedString(text))
    onCopied(label)
  }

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
        .navigationBarsPadding()
        .padding(top = 18.dp),
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.read_reflect_title),
            style = MaterialTheme.typography.headlineSmall,
            color = t.inkPrimary,
          )
          Text(
            text = stringResource(R.string.app_name),
            fontFamily = AmiriFontFamily,
            fontSize = 16.sp,
            color = t.accent,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_reflect_sheet"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close Read and Reflect",
            tint = t.inkPrimary,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Minimal 3-way glass segmented chips
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          GlassPillChip(
            label = "${stringResource(R.string.tab_ayahs_ar)}  ${stringResource(R.string.tab_ayahs)}",
            selected = state.activeReflectTab == ReflectTab.AYAHS,
            leadingIcon = Icons.Rounded.AutoStories,
            onClick = { onSelectTab(ReflectTab.AYAHS) },
            modifier = Modifier.testTag("reflect_tab_ayahs"),
          )
        }
        item {
          GlassPillChip(
            label = "${stringResource(R.string.tab_duas_ar)}  ${stringResource(R.string.tab_duas)}",
            selected = state.activeReflectTab == ReflectTab.DUAS,
            leadingIcon = Icons.Rounded.VolunteerActivism,
            onClick = { onSelectTab(ReflectTab.DUAS) },
            modifier = Modifier.testTag("reflect_tab_duas"),
          )
        }
        item {
          GlassPillChip(
            label = "${stringResource(R.string.tab_hadiths_ar)}  ${stringResource(R.string.tab_hadiths)}",
            selected = state.activeReflectTab == ReflectTab.HADITHS,
            leadingIcon = Icons.Rounded.FormatQuote,
            onClick = { onSelectTab(ReflectTab.HADITHS) },
            modifier = Modifier.testTag("reflect_tab_hadiths"),
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      when (state.activeReflectTab) {
        ReflectTab.AYAHS -> AyahsSection(
          selectedSurahNumber = state.selectedAyahSurahNumber,
          showTranslation = state.showAyahTranslation,
          onSelectSurah = onSelectAyahSurah,
          onToggleTranslation = onToggleTranslation,
          onPlaySurah = onPlaySurah,
          onCopyAyah = { verse, surah ->
            val text = "${verse.arabic}\n${verse.translation}\n— ${surah.nameEnglish} ${verse.surahNumber}:${verse.ayahNumber}"
            copyText(text, "Copied ${surah.nameEnglish} ${verse.surahNumber}:${verse.ayahNumber}")
          },
        )
        ReflectTab.DUAS -> DuasSection(
          favoriteDuaIds = state.favoriteDuaIds,
          onToggleFavorite = onToggleFavoriteDua,
          onCopyDua = { dua ->
            val text = "${dua.arabic}\n${dua.transliteration}\n${dua.translation}\n— ${dua.reference}"
            copyText(text, "Copied \"${dua.title}\"")
          },
        )
        ReflectTab.HADITHS -> HadithsSection(
          onCopyHadith = { hadith ->
            val text = "${hadith.arabic}\n${hadith.translation}\n— ${hadith.source}"
            copyText(text, "Copied narration (${hadith.source})")
          },
        )
      }
    }
  }
}

@Composable
private fun AyahsSection(
  selectedSurahNumber: Int,
  showTranslation: Boolean,
  onSelectSurah: (Int) -> Unit,
  onToggleTranslation: () -> Unit,
  onPlaySurah: (Surah) -> Unit,
  onCopyAyah: (AyahVerse, Surah) -> Unit,
) {
  val t = NoorGlass.tokens
  val selectedSurah = QuranCatalog.surahByNumber(selectedSurahNumber)
  val verses = ReflectionCatalog.ayahsBySurah[selectedSurahNumber].orEmpty()

  LazyColumn(
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Curated Surah Selector
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(ReflectionCatalog.curatedAyahSurahNumbers, key = { "ayah_s_$it" }) { number ->
          val surah = QuranCatalog.surahByNumber(number)
          GlassPillChip(
            label = "${surah.number}. ${surah.nameEnglish}",
            selected = selectedSurahNumber == number,
            onClick = { onSelectSurah(number) },
            modifier = Modifier.testTag("ayah_surah_chip_$number"),
          )
        }
      }
    }

    // Active Surah Header + Translation Toggle + Play
    item {
      GlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(22.dp),
        strong = true,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = selectedSurah.nameArabic,
              fontFamily = AmiriFontFamily,
              fontSize = 24.sp,
              fontWeight = FontWeight.Bold,
              color = t.accent,
            )
            Text(
              text = "${selectedSurah.nameEnglish} · ${selectedSurah.nameMeaning}",
              style = MaterialTheme.typography.titleSmall,
              color = t.inkPrimary,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassPillChip(
              label = if (showTranslation) "EN On" else "EN Off",
              selected = showTranslation,
              leadingIcon = Icons.Rounded.Translate,
              onClick = onToggleTranslation,
              modifier = Modifier.testTag("toggle_ayah_translation"),
            )
            IconButton(
              onClick = { onPlaySurah(selectedSurah) },
              modifier = Modifier.testTag("play_ayah_surah"),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Listen to ${selectedSurah.nameEnglish}",
                tint = t.accent,
              )
            }
          }
        }
      }
    }

    if (verses.isEmpty()) {
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.ayahs_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = t.inkPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = stringResource(R.string.ayahs_empty_body),
              style = MaterialTheme.typography.bodySmall,
              color = t.inkSecondary,
              textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(
                onClick = { onPlaySurah(selectedSurah) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                  containerColor = t.accent,
                  contentColor = if (t.isDark) Color(0xFF042235) else Color.White,
                ),
              ) {
                Text("Listen")
              }
              GlassPillChip(
                label = "Al-Fatihah",
                selected = false,
                onClick = { onSelectSurah(1) },
              )
            }
          }
        }
      }
    } else {
      items(verses, key = { "${it.surahNumber}_${it.ayahNumber}" }) { verse ->
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("ayah_card_${verse.surahNumber}_${verse.ayahNumber}"),
          shape = RoundedCornerShape(22.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(shape = CircleShape, color = t.accentSoft) {
                Text(
                  text = "${verse.surahNumber}:${verse.ayahNumber}",
                  style = MaterialTheme.typography.labelMedium,
                  color = t.accent,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              IconButton(
                onClick = { onCopyAyah(verse, selectedSurah) },
                modifier = Modifier.testTag("copy_ayah_${verse.surahNumber}_${verse.ayahNumber}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = "Copy ayah",
                  tint = t.inkTertiary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text(
                text = verse.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                lineHeight = 44.sp,
                color = t.inkPrimary,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
              )
            }
            AnimatedVisibility(visible = showTranslation) {
              Text(
                text = verse.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = t.inkSecondary,
                lineHeight = 22.sp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DuasSection(
  favoriteDuaIds: Set<String>,
  onToggleFavorite: (DuaItem) -> Unit,
  onCopyDua: (DuaItem) -> Unit,
) {
  val t = NoorGlass.tokens
  var filterKey by remember { mutableStateOf("ALL") }

  val filteredDuas = remember(filterKey, favoriteDuaIds) {
    when (filterKey) {
      "ALL" -> ReflectionCatalog.duas
      "SAVED" -> ReflectionCatalog.duas.filter { favoriteDuaIds.contains(it.id) }
      else -> ReflectionCatalog.duas.filter { it.category.name == filterKey }
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        item {
          GlassPillChip(
            label = "All",
            selected = filterKey == "ALL",
            onClick = { filterKey = "ALL" },
          )
        }
        item {
          GlassPillChip(
            label = "Saved",
            selected = filterKey == "SAVED",
            leadingIcon = Icons.Rounded.Favorite,
            onClick = { filterKey = "SAVED" },
            modifier = Modifier.testTag("dua_filter_saved"),
          )
        }
        items(DuaCategory.entries) { category ->
          GlassPillChip(
            label = category.label,
            selected = filterKey == category.name,
            onClick = { filterKey = category.name },
          )
        }
      }
    }

    if (filteredDuas.isEmpty()) {
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(R.string.saved_duas_empty_title),
              style = MaterialTheme.typography.titleMedium,
              color = t.inkPrimary,
              textAlign = TextAlign.Center,
            )
            Text(
              text = stringResource(R.string.saved_duas_empty_body),
              style = MaterialTheme.typography.bodySmall,
              color = t.inkSecondary,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
      items(filteredDuas, key = { it.id }) { dua ->
        val isFav = favoriteDuaIds.contains(dua.id)
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("dua_card_${dua.id}"),
          shape = RoundedCornerShape(22.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = dua.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = t.inkPrimary,
                )
                Text(
                  text = dua.category.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = t.accent,
                )
              }
              Row {
                IconButton(
                  onClick = { onCopyDua(dua) },
                  modifier = Modifier.testTag("copy_dua_${dua.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy ${dua.title}",
                    tint = t.inkTertiary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                IconButton(
                  onClick = { onToggleFavorite(dua) },
                  modifier = Modifier.testTag("fav_dua_${dua.id}"),
                ) {
                  Icon(
                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFav) "Remove saved dua" else "Save dua",
                    tint = if (isFav) t.heartRose else t.inkTertiary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
              Text(
                text = dua.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 22.sp,
                lineHeight = 40.sp,
                color = t.inkPrimary,
                textAlign = TextAlign.Right,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(end = 10.dp),
              )
            }
            Text(
              text = dua.transliteration,
              style = MaterialTheme.typography.bodySmall,
              color = t.accent,
              modifier = Modifier.padding(end = 10.dp),
            )
            Text(
              text = dua.translation,
              style = MaterialTheme.typography.bodyMedium,
              color = t.inkSecondary,
              modifier = Modifier.padding(end = 10.dp),
            )
            Text(
              text = dua.reference,
              style = MaterialTheme.typography.labelSmall,
              color = t.inkTertiary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HadithsSection(
  onCopyHadith: (HadithItem) -> Unit,
) {
  val t = NoorGlass.tokens
  LazyColumn(
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(ReflectionCatalog.hadiths, key = { it.id }) { hadith ->
      GlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hadith_card_${hadith.id}"),
        shape = RoundedCornerShape(22.dp),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(shape = CircleShape, color = t.accentSoft) {
                Text(
                  text = hadith.topic,
                  style = MaterialTheme.typography.labelMedium,
                  color = t.accent,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = hadith.source,
                style = MaterialTheme.typography.labelSmall,
                color = t.inkTertiary,
              )
            }
            IconButton(
              onClick = { onCopyHadith(hadith) },
              modifier = Modifier.testTag("copy_hadith_${hadith.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy hadith",
                tint = t.inkTertiary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
              text = hadith.arabic,
              fontFamily = AmiriFontFamily,
              fontSize = 22.sp,
              lineHeight = 40.sp,
              color = t.inkPrimary,
              textAlign = TextAlign.Right,
              modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            )
          }
          Text(
            text = "“${hadith.translation}”",
            style = MaterialTheme.typography.bodyMedium,
            color = t.inkSecondary,
            lineHeight = 22.sp,
            modifier = Modifier.padding(end = 10.dp),
          )
        }
      }
    }
  }
}

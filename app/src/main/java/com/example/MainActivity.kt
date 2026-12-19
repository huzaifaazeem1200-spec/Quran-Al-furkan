package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.QuranCatalog
import com.example.ui.NoorTab
import com.example.ui.NoorViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.screens.AmbientMixerSheet
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.MiniPlayerBar
import com.example.ui.screens.NowPlayingSheet
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.ReadAndReflectSheet
import com.example.ui.theme.NoorGlass
import com.example.ui.theme.NoorGlassTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: NoorViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val snackbarHostState = remember { SnackbarHostState() }

      LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
          snackbarHostState.showSnackbar(message)
        }
      }

      // Back returns from secondary tabs to Browse
      BackHandler(enabled = state.activeTab != NoorTab.BROWSE) {
        viewModel.selectTab(NoorTab.BROWSE)
      }

      NoorGlassTheme(darkTheme = state.isDarkGlass) {
        val t = NoorGlass.tokens
        LiquidGlassBackdrop {
          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
              if (isWideScreen) {
                NoorNavigationRail(
                  activeTab = state.activeTab,
                  onSelectTab = viewModel::selectTab,
                )
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .statusBarsPadding(),
              ) {
                val listBottomPad = if (isWideScreen) 118.dp else 184.dp
                val contentPadding = PaddingValues(top = 8.dp, bottom = listBottomPad)

                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter),
                ) {
                  Crossfade(targetState = state.activeTab, label = "tabCrossfade") { tab ->
                    when (tab) {
                      NoorTab.BROWSE -> BrowseScreen(
                        state = state,
                        onSelectReciter = viewModel::selectReciter,
                        onToggleFavoriteReciter = viewModel::toggleFavoriteReciter,
                        onPlaySurah = viewModel::playSurah,
                        onToggleFavoriteSurah = viewModel::toggleFavoriteSurah,
                        onAddToQueue = viewModel::addToQueue,
                        onSearchChange = viewModel::updateSearch,
                        onSelectJuz = viewModel::selectJuz,
                        onSelectRevelation = viewModel::selectRevelation,
                        onClearFilters = viewModel::clearFilters,
                        onOpenAmbientSheet = { viewModel.setShowAmbientSheet(true) },
                        onOpenReflectSheet = { tab -> viewModel.openReflectSheet(tab, state.currentSurah.number) },
                        onToggleTheme = viewModel::toggleTheme,
                        contentPadding = contentPadding,
                      )
                      NoorTab.FAVORITES -> FavoritesScreen(
                        state = state,
                        onPlaySurah = viewModel::playSurah,
                        onSelectReciter = { reciter ->
                          viewModel.selectReciter(reciter)
                          viewModel.selectTab(NoorTab.BROWSE)
                        },
                        onToggleFavoriteSurah = viewModel::toggleFavoriteSurah,
                        onToggleFavoriteReciter = viewModel::toggleFavoriteReciter,
                        onAddToQueue = viewModel::addToQueue,
                        onGoToBrowse = { viewModel.selectTab(NoorTab.BROWSE) },
                        contentPadding = contentPadding,
                      )
                      NoorTab.QUEUE -> QueueScreen(
                        state = state,
                        onPlayQueueItem = { item ->
                          viewModel.playSurah(
                            QuranCatalog.surahByNumber(item.surahNumber),
                            QuranCatalog.reciterById(item.reciterId),
                          )
                        },
                        onMoveUp = { id -> viewModel.moveQueueItem(id, -1) },
                        onMoveDown = { id -> viewModel.moveQueueItem(id, +1) },
                        onRemoveItem = viewModel::removeFromQueue,
                        onDownloadItem = viewModel::downloadTrackOffline,
                        onDeleteOffline = viewModel::deleteOfflineCopy,
                        onClearQueue = viewModel::clearQueue,
                        onGoToBrowse = { viewModel.selectTab(NoorTab.BROWSE) },
                        contentPadding = contentPadding,
                      )
                    }
                  }
                }

                // Bottom floating chrome: Snackbar + Persistent Mini-Player + Liquid Glass Nav Bar
                Column(
                  modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                      shape = CircleShape,
                      color = t.inkPrimary.copy(alpha = 0.92f),
                      contentColor = if (t.isDark) Color(0xFF071625) else Color.White,
                      shadowElevation = 6.dp,
                    ) {
                      Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                      )
                    }
                  }

                  MiniPlayerBar(
                    state = state,
                    onExpand = { viewModel.setShowNowPlaying(true) },
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onNext = viewModel::playNext,
                    onOpenAmbient = { viewModel.setShowAmbientSheet(true) },
                  )

                  if (!isWideScreen) {
                    FloatingGlassNavBar(
                      activeTab = state.activeTab,
                      onSelectTab = viewModel::selectTab,
                    )
                  }
                }
              }
            }
          }

          if (state.showNowPlayingSheet) {
            NowPlayingSheet(
              state = state,
              onDismiss = { viewModel.setShowNowPlaying(false) },
              onTogglePlayPause = viewModel::togglePlayPause,
              onPrevious = viewModel::playPrevious,
              onNext = viewModel::playNext,
              onSeekTo = viewModel::seekTo,
              onCycleRepeat = viewModel::cycleRepeatMode,
              onToggleShuffle = viewModel::toggleShuffle,
              onSetSpeed = viewModel::setPlaybackSpeed,
              onToggleFavorite = { viewModel.toggleFavoriteSurah(state.currentSurah.number) },
              onAddToQueue = { viewModel.addToQueue(state.currentSurah, state.currentReciter) },
              onDownloadOrDeleteOffline = {
                val cached = viewModel.isOfflineCached(state.currentReciter.id, state.currentSurah.number)
                if (cached) {
                  viewModel.deleteOfflineCopy(state.currentSurah.number, state.currentReciter.id)
                } else {
                  viewModel.downloadTrackOffline(state.currentSurah, state.currentReciter)
                }
              },
              onOpenAmbientMixer = {
                viewModel.setShowAmbientSheet(true)
              },
              onOpenAyahs = {
                viewModel.openReflectSheet(com.example.ui.ReflectTab.AYAHS, state.currentSurah.number)
              },
              onDismissError = viewModel::dismissError,
            )
          }

          if (state.showAmbientSheet) {
            AmbientMixerSheet(
              state = state,
              onDismiss = { viewModel.setShowAmbientSheet(false) },
              onToggleMaster = viewModel::toggleAmbientMaster,
              onRainChange = viewModel::setRainVolume,
              onBirdsChange = viewModel::setBirdsVolume,
              onWindChange = viewModel::setWindVolume,
              onApplyPreset = viewModel::applyAmbientPreset,
              onSelectSleepTimer = viewModel::setSleepTimer,
            )
          }

          if (state.showReflectSheet) {
            ReadAndReflectSheet(
              state = state,
              onDismiss = viewModel::closeReflectSheet,
              onSelectTab = viewModel::selectReflectTab,
              onSelectAyahSurah = viewModel::selectAyahSurah,
              onToggleTranslation = viewModel::toggleAyahTranslation,
              onPlaySurah = { surah ->
                viewModel.playSurah(surah, state.selectedReciter)
                viewModel.closeReflectSheet()
              },
              onToggleFavoriteDua = { dua -> viewModel.toggleFavoriteDua(dua.id, dua.title) },
              onCopied = viewModel::notifyMessage,
            )
          }
        }
      }
    }
  }
}

private data class NavEntry(
  val tab: NoorTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val navEntries = listOf(
  NavEntry(NoorTab.BROWSE, R.string.nav_browse, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_browse"),
  NavEntry(NoorTab.FAVORITES, R.string.nav_favorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
  NavEntry(NoorTab.QUEUE, R.string.nav_queue, Icons.Rounded.QueueMusic, Icons.Outlined.QueueMusic, "nav_queue"),
)

@Composable
private fun FloatingGlassNavBar(
  activeTab: NoorTab,
  onSelectTab: (NoorTab) -> Unit,
) {
  val t = NoorGlass.tokens
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    strong = true,
    elevation = 10.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      navEntries.forEach { entry ->
        val selected = activeTab == entry.tab
        val fg = if (selected) t.accent else t.inkSecondary
        Surface(
          shape = CircleShape,
          color = if (selected) t.accentSoft else Color.Transparent,
          modifier = Modifier
            .weight(1f)
            .clip(CircleShape)
            .clickable(role = Role.Tab) { onSelectTab(entry.tab) }
            .testTag(entry.tag),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
              contentDescription = stringResource(entry.labelRes),
              tint = fg,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(6.dp))
            Text(
              text = stringResource(entry.labelRes),
              style = MaterialTheme.typography.labelLarge,
              color = fg,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun NoorNavigationRail(
  activeTab: NoorTab,
  onSelectTab: (NoorTab) -> Unit,
) {
  val t = NoorGlass.tokens
  NavigationRail(
    containerColor = t.glassFill,
    contentColor = t.inkPrimary,
    modifier = Modifier
      .fillMaxHeight()
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    Spacer(Modifier.height(16.dp))
    navEntries.forEach { entry ->
      val selected = activeTab == entry.tab
      NavigationRailItem(
        selected = selected,
        onClick = { onSelectTab(entry.tab) },
        icon = {
          Icon(
            imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
            contentDescription = stringResource(entry.labelRes),
          )
        },
        label = { Text(stringResource(entry.labelRes)) },
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = t.accent,
          selectedTextColor = t.accent,
          indicatorColor = t.accentSoft,
          unselectedIconColor = t.inkSecondary,
          unselectedTextColor = t.inkSecondary,
        ),
        modifier = Modifier.testTag(entry.tag),
      )
    }
  }
}

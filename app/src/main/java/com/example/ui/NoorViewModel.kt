package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.audio.PlayerEngineState
import com.example.audio.RecitationPlayerEngine
import com.example.data.NoorDatabase
import com.example.data.NoorRepository
import com.example.data.QueueItemEntity
import com.example.data.QuranCatalog
import com.example.data.Reciter
import com.example.data.RevelationType
import com.example.data.Surah
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class NoorTab { BROWSE, FAVORITES, QUEUE }

enum class ReflectTab { AYAHS, DUAS, HADITHS }

enum class RepeatMode(val label: String) {
  OFF("Off"),
  ALL("All"),
  ONE("One"),
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
  OFF("Off", null),
  MIN_15("15m", 15),
  MIN_30("30m", 30),
  MIN_45("45m", 45),
  MIN_60("60m", 60),
  END_OF_SURAH("End of Surah", -1),
}

data class AmbientMixerState(
  val masterEnabled: Boolean = false,
  val rainVolume: Float = 0.45f,
  val birdsVolume: Float = 0.25f,
  val windVolume: Float = 0.35f,
)

data class NoorUiState(
  val activeTab: NoorTab = NoorTab.BROWSE,
  val isDarkGlass: Boolean = false,
  val selectedReciter: Reciter = QuranCatalog.defaultReciter,
  val currentSurah: Surah = QuranCatalog.surahs.first(),
  val currentReciter: Reciter = QuranCatalog.defaultReciter,
  val searchQuery: String = "",
  val selectedJuz: Int? = null,
  val selectedRevelation: RevelationType? = null,
  val repeatMode: RepeatMode = RepeatMode.OFF,
  val shuffleEnabled: Boolean = false,
  val ambient: AmbientMixerState = AmbientMixerState(),
  val sleepTimerOption: SleepTimerOption = SleepTimerOption.OFF,
  val sleepRemainingSeconds: Int? = null,
  val showNowPlayingSheet: Boolean = false,
  val showAmbientSheet: Boolean = false,
  val showReflectSheet: Boolean = false,
  val activeReflectTab: ReflectTab = ReflectTab.AYAHS,
  val showAyahTranslation: Boolean = true,
  val selectedAyahSurahNumber: Int = 1,
  val favoriteDuaIds: Set<String> = emptySet(),
  val downloadingKeys: Map<String, Float> = emptyMap(),
  val player: PlayerEngineState = PlayerEngineState(),
  val favoriteSurahNumbers: Set<Int> = emptySet(),
  val favoriteReciterIds: Set<String> = emptySet(),
  val queueItems: List<QueueItemEntity> = emptyList(),
  val cachedTrackKeys: Set<String> = emptySet(),
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = application.getSharedPreferences("noorglass_prefs", Context.MODE_PRIVATE)
  private val repository = NoorRepository(NoorDatabase.getInstance(application).noorDao())
  private val ambientEngine = AmbientAudioEngine(viewModelScope)
  private val playerEngine = RecitationPlayerEngine(
    context = application,
    scope = viewModelScope,
    onTrackCompleted = ::handleTrackCompleted,
  )

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  private val _localState = MutableStateFlow(
    NoorUiState(
      isDarkGlass = prefs.getBoolean("dark_glass", false),
      selectedReciter = QuranCatalog.reciterById(prefs.getString("last_reciter", QuranCatalog.defaultReciter.id) ?: QuranCatalog.defaultReciter.id),
      currentReciter = QuranCatalog.reciterById(prefs.getString("last_reciter", QuranCatalog.defaultReciter.id) ?: QuranCatalog.defaultReciter.id),
      currentSurah = QuranCatalog.surahByNumber(prefs.getInt("last_surah", 1)),
      favoriteDuaIds = prefs.getStringSet("favorite_duas", emptySet())?.toSet() ?: emptySet(),
    )
  )

  private val _cachedKeys = MutableStateFlow<Set<String>>(scanOfflineCache())
  private var sleepTimerJob: Job? = null

  private val favoriteSurahSet: StateFlow<Set<Int>> = repository.favoriteSurahs
    .map { list -> list.map { it.surahNumber }.toSet() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  private val favoriteReciterSet: StateFlow<Set<String>> = repository.favoriteReciters
    .map { list -> list.map { it.reciterId }.toSet() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  private val queueFlow: StateFlow<List<QueueItemEntity>> = repository.queue
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  val uiState: StateFlow<NoorUiState> = combine(
    _localState,
    playerEngine.state,
    favoriteSurahSet,
    favoriteReciterSet,
    combine(queueFlow, _cachedKeys) { q, c -> q to c },
  ) { local, player, favSurahs, favReciters, (queue, cached) ->
    local.copy(
      player = player,
      favoriteSurahNumbers = favSurahs,
      favoriteReciterIds = favReciters,
      queueItems = queue,
      cachedTrackKeys = cached,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _localState.value)

  init {
    val savedSpeed = prefs.getFloat("playback_speed", 1.0f)
    playerEngine.setPlaybackSpeed(savedSpeed)
  }

  private fun trackKey(reciterId: String, surahNumber: Int): String = "${reciterId}_$surahNumber"

  private fun scanOfflineCache(): Set<String> {
    val keys = mutableSetOf<String>()
    for (reciter in QuranCatalog.reciters) {
      if (reciter.isPlaceholder) continue
      for (surah in QuranCatalog.surahs) {
        if (playerEngine.isCachedOffline(reciter.id, surah.number)) {
          keys.add(trackKey(reciter.id, surah.number))
        }
      }
    }
    return keys
  }

  fun selectTab(tab: NoorTab) {
    _localState.update { it.copy(activeTab = tab) }
  }

  fun toggleTheme() {
    _localState.update {
      val next = !it.isDarkGlass
      prefs.edit().putBoolean("dark_glass", next).apply()
      it.copy(isDarkGlass = next)
    }
  }

  fun updateSearch(query: String) {
    _localState.update { it.copy(searchQuery = query) }
  }

  fun selectJuz(juz: Int?) {
    _localState.update { it.copy(selectedJuz = if (it.selectedJuz == juz) null else juz) }
  }

  fun selectRevelation(type: RevelationType?) {
    _localState.update { it.copy(selectedRevelation = if (it.selectedRevelation == type) null else type) }
  }

  fun clearFilters() {
    _localState.update { it.copy(searchQuery = "", selectedJuz = null, selectedRevelation = null) }
  }

  fun selectReciter(reciter: Reciter) {
    if (reciter.isPlaceholder) {
      _messages.tryEmit("${reciter.name} is coming soon in a future update.")
      return
    }
    _localState.update { it.copy(selectedReciter = reciter) }
    prefs.edit().putString("last_reciter", reciter.id).apply()
    _messages.tryEmit("Reciter switched to ${reciter.name}")
  }

  fun playSurah(surah: Surah, reciter: Reciter = _localState.value.selectedReciter) {
    if (reciter.isPlaceholder) {
      _messages.tryEmit("Select an active reciter to stream recitation.")
      return
    }
    val url = reciter.audioUrlFor(surah.number) ?: return
    val key = trackKey(reciter.id, surah.number)
    val localFile = playerEngine.localFileFor(reciter.id, surah.number)

    _localState.update {
      it.copy(
        currentSurah = surah,
        currentReciter = reciter,
        selectedReciter = reciter,
      )
    }
    prefs.edit()
      .putInt("last_surah", surah.number)
      .putString("last_reciter", reciter.id)
      .apply()

    playerEngine.playSource(
      sourceKey = key,
      remoteUrl = url,
      localFile = if (localFile.exists()) localFile else null,
      autoPlay = true,
    )
  }

  fun togglePlayPause() {
    val state = _localState.value
    playerEngine.togglePlayPause {
      playSurah(state.currentSurah, state.currentReciter)
    }
  }

  fun seekTo(positionMs: Long) {
    playerEngine.seekTo(positionMs)
  }

  fun setPlaybackSpeed(speed: Float) {
    playerEngine.setPlaybackSpeed(speed)
    prefs.edit().putFloat("playback_speed", speed).apply()
  }

  fun cycleRepeatMode() {
    _localState.update {
      val next = when (it.repeatMode) {
        RepeatMode.OFF -> RepeatMode.ALL
        RepeatMode.ALL -> RepeatMode.ONE
        RepeatMode.ONE -> RepeatMode.OFF
      }
      it.copy(repeatMode = next)
    }
  }

  fun toggleShuffle() {
    _localState.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
  }

  fun playNext() {
    val current = _localState.value
    val queue = queueFlow.value
    if (queue.isNotEmpty()) {
      val idx = queue.indexOfFirst {
        it.surahNumber == current.currentSurah.number && it.reciterId == current.currentReciter.id
      }
      if (idx != -1) {
        val nextIdx = if (current.shuffleEnabled && queue.size > 1) {
          queue.indices.filter { it != idx }.random(Random)
        } else {
          idx + 1
        }
        if (nextIdx < queue.size) {
          val item = queue[nextIdx]
          playSurah(QuranCatalog.surahByNumber(item.surahNumber), QuranCatalog.reciterById(item.reciterId))
          return
        } else if (current.repeatMode == RepeatMode.ALL) {
          val item = queue.first()
          playSurah(QuranCatalog.surahByNumber(item.surahNumber), QuranCatalog.reciterById(item.reciterId))
          return
        }
      }
    }

    val nextSurahNum = if (current.shuffleEnabled) {
      val choices = (1..114).filter { it != current.currentSurah.number }
      choices.random(Random)
    } else if (current.currentSurah.number < 114) {
      current.currentSurah.number + 1
    } else {
      1
    }
    playSurah(QuranCatalog.surahByNumber(nextSurahNum), current.currentReciter)
  }

  fun playPrevious() {
    val currentPos = playerEngine.state.value.positionMs
    if (currentPos > 5_000L) {
      seekTo(0L)
      return
    }
    val current = _localState.value
    val queue = queueFlow.value
    if (queue.isNotEmpty()) {
      val idx = queue.indexOfFirst {
        it.surahNumber == current.currentSurah.number && it.reciterId == current.currentReciter.id
      }
      if (idx > 0) {
        val item = queue[idx - 1]
        playSurah(QuranCatalog.surahByNumber(item.surahNumber), QuranCatalog.reciterById(item.reciterId))
        return
      }
    }
    val prevSurahNum = if (current.currentSurah.number > 1) current.currentSurah.number - 1 else 114
    playSurah(QuranCatalog.surahByNumber(prevSurahNum), current.currentReciter)
  }

  private fun handleTrackCompleted() {
    val current = _localState.value
    if (current.sleepTimerOption == SleepTimerOption.END_OF_SURAH) {
      cancelSleepTimer()
      ambientEngine.update(false, current.ambient.rainVolume, current.ambient.birdsVolume, current.ambient.windVolume)
      _localState.update { it.copy(ambient = it.ambient.copy(masterEnabled = false)) }
      _messages.tryEmit("Sleep timer ended gently after surah.")
      return
    }

    when (current.repeatMode) {
      RepeatMode.ONE -> {
        playerEngine.seekTo(0L)
        playerEngine.resume()
      }
      RepeatMode.ALL -> playNext()
      RepeatMode.OFF -> {
        val queue = queueFlow.value
        val idx = queue.indexOfFirst {
          it.surahNumber == current.currentSurah.number && it.reciterId == current.currentReciter.id
        }
        if (idx != -1 && idx + 1 < queue.size) {
          val nextItem = queue[idx + 1]
          playSurah(QuranCatalog.surahByNumber(nextItem.surahNumber), QuranCatalog.reciterById(nextItem.reciterId))
        } else if (current.currentSurah.number < 114) {
          playNext()
        }
      }
    }
  }

  fun toggleFavoriteSurah(surahNumber: Int) {
    viewModelScope.launch {
      val currentlyFav = favoriteSurahSet.value.contains(surahNumber)
      repository.toggleFavoriteSurah(surahNumber, currentlyFav)
      val name = QuranCatalog.surahByNumber(surahNumber).nameEnglish
      _messages.tryEmit(if (currentlyFav) "Removed $name from favorites" else "Saved $name to favorites")
    }
  }

  fun toggleFavoriteReciter(reciter: Reciter) {
    if (reciter.isPlaceholder) {
      _messages.tryEmit("Placeholder reciter slots can't be favorited yet.")
      return
    }
    viewModelScope.launch {
      val currentlyFav = favoriteReciterSet.value.contains(reciter.id)
      repository.toggleFavoriteReciter(reciter.id, currentlyFav)
      _messages.tryEmit(if (currentlyFav) "Removed ${reciter.name}" else "Saved ${reciter.name} to favorites")
    }
  }

  fun addToQueue(surah: Surah, reciter: Reciter = _localState.value.selectedReciter) {
    if (reciter.isPlaceholder) return
    viewModelScope.launch {
      val local = playerEngine.localFileFor(reciter.id, surah.number)
      val added = repository.addToQueue(
        surahNumber = surah.number,
        reciterId = reciter.id,
        localPathIfExists = if (local.exists() && local.length() > 8_192L) local.absolutePath else null,
      )
      _messages.tryEmit(
        if (added) "Added ${surah.nameEnglish} to listening queue" else "${surah.nameEnglish} is already in your queue"
      )
    }
  }

  fun removeFromQueue(item: QueueItemEntity) {
    viewModelScope.launch {
      repository.removeFromQueue(item.id)
    }
  }

  fun clearQueue() {
    viewModelScope.launch {
      repository.clearQueue()
      _messages.tryEmit("Listening queue cleared")
    }
  }

  fun moveQueueItem(itemId: Long, delta: Int) {
    val currentList = queueFlow.value.toMutableList()
    val index = currentList.indexOfFirst { it.id == itemId }
    if (index == -1) return
    val newIndex = (index + delta).coerceIn(0, currentList.lastIndex)
    if (index == newIndex) return
    val moved = currentList.removeAt(index)
    currentList.add(newIndex, moved)
    viewModelScope.launch {
      repository.reorderQueue(currentList.map { it.id })
    }
  }

  fun downloadTrackOffline(surah: Surah, reciter: Reciter) {
    if (reciter.isPlaceholder) return
    val url = reciter.audioUrlFor(surah.number) ?: return
    val key = trackKey(reciter.id, surah.number)
    if (_localState.value.downloadingKeys.containsKey(key)) return

    if (playerEngine.isCachedOffline(reciter.id, surah.number)) {
      _messages.tryEmit("${surah.nameEnglish} is already saved offline.")
      return
    }

    _localState.update { it.copy(downloadingKeys = it.downloadingKeys + (key to 0.02f)) }
    viewModelScope.launch {
      val result = playerEngine.downloadForOffline(reciter.id, surah.number, url) { pct ->
        _localState.update { state ->
          state.copy(downloadingKeys = state.downloadingKeys + (key to pct))
        }
      }
      _localState.update { it.copy(downloadingKeys = it.downloadingKeys - key) }
      result.onSuccess { file ->
        repository.markDownloaded(surah.number, reciter.id, file.absolutePath)
        _cachedKeys.update { it + key }
        _messages.tryEmit("${surah.nameEnglish} saved for offline listening.")
      }.onFailure {
        _messages.tryEmit("Couldn't save ${surah.nameEnglish} offline. Check connection.")
      }
    }
  }

  fun deleteOfflineCopy(surahNumber: Int, reciterId: String) {
    val key = trackKey(reciterId, surahNumber)
    playerEngine.deleteOfflineFile(reciterId, surahNumber)
    _cachedKeys.update { it - key }
    viewModelScope.launch {
      repository.clearDownload(surahNumber, reciterId)
      _messages.tryEmit("Removed offline copy.")
    }
  }

  fun setShowNowPlaying(show: Boolean) {
    _localState.update { it.copy(showNowPlayingSheet = show) }
  }

  fun setShowAmbientSheet(show: Boolean) {
    _localState.update { it.copy(showAmbientSheet = show) }
  }

  fun openReflectSheet(tab: ReflectTab = ReflectTab.AYAHS, surahNumber: Int? = null) {
    _localState.update {
      it.copy(
        showReflectSheet = true,
        activeReflectTab = tab,
        selectedAyahSurahNumber = surahNumber ?: it.selectedAyahSurahNumber,
      )
    }
  }

  fun closeReflectSheet() {
    _localState.update { it.copy(showReflectSheet = false) }
  }

  fun selectReflectTab(tab: ReflectTab) {
    _localState.update { it.copy(activeReflectTab = tab) }
  }

  fun selectAyahSurah(number: Int) {
    _localState.update { it.copy(selectedAyahSurahNumber = number) }
  }

  fun toggleAyahTranslation() {
    _localState.update { it.copy(showAyahTranslation = !it.showAyahTranslation) }
  }

  fun toggleFavoriteDua(duaId: String, title: String) {
    _localState.update { state ->
      val currentlyFav = state.favoriteDuaIds.contains(duaId)
      val next = if (currentlyFav) state.favoriteDuaIds - duaId else state.favoriteDuaIds + duaId
      prefs.edit().putStringSet("favorite_duas", next).apply()
      _messages.tryEmit(if (currentlyFav) "Removed \"$title\" from saved duas" else "Saved \"$title\"")
      state.copy(favoriteDuaIds = next)
    }
  }

  fun notifyMessage(message: String) {
    _messages.tryEmit(message)
  }

  fun toggleAmbientMaster(enabled: Boolean) {
    _localState.update {
      val updated = it.ambient.copy(masterEnabled = enabled)
      ambientEngine.update(enabled, updated.rainVolume, updated.birdsVolume, updated.windVolume)
      it.copy(ambient = updated)
    }
  }

  fun setRainVolume(value: Float) {
    _localState.update {
      val updated = it.ambient.copy(rainVolume = value.coerceIn(0f, 1f))
      ambientEngine.update(updated.masterEnabled, updated.rainVolume, updated.birdsVolume, updated.windVolume)
      it.copy(ambient = updated)
    }
  }

  fun setBirdsVolume(value: Float) {
    _localState.update {
      val updated = it.ambient.copy(birdsVolume = value.coerceIn(0f, 1f))
      ambientEngine.update(updated.masterEnabled, updated.rainVolume, updated.birdsVolume, updated.windVolume)
      it.copy(ambient = updated)
    }
  }

  fun setWindVolume(value: Float) {
    _localState.update {
      val updated = it.ambient.copy(windVolume = value.coerceIn(0f, 1f))
      ambientEngine.update(updated.masterEnabled, updated.rainVolume, updated.birdsVolume, updated.windVolume)
      it.copy(ambient = updated)
    }
  }

  fun applyAmbientPreset(rain: Float, birds: Float, wind: Float, enableMaster: Boolean = true) {
    _localState.update {
      val updated = it.ambient.copy(
        masterEnabled = enableMaster,
        rainVolume = rain,
        birdsVolume = birds,
        windVolume = wind,
      )
      ambientEngine.update(updated.masterEnabled, updated.rainVolume, updated.birdsVolume, updated.windVolume)
      it.copy(ambient = updated)
    }
  }

  fun setSleepTimer(option: SleepTimerOption) {
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    playerEngine.setVolume(1f)
    val amb = _localState.value.ambient
    if (amb.masterEnabled) {
      ambientEngine.update(true, amb.rainVolume, amb.birdsVolume, amb.windVolume, masterGain = 1f)
    }

    when {
      option == SleepTimerOption.OFF -> {
        _localState.update { it.copy(sleepTimerOption = option, sleepRemainingSeconds = null) }
      }
      option == SleepTimerOption.END_OF_SURAH -> {
        _localState.update { it.copy(sleepTimerOption = option, sleepRemainingSeconds = null) }
        _messages.tryEmit("Sleep timer set for end of surah.")
      }
      option.minutes != null -> {
        val totalSeconds = option.minutes * 60
        _localState.update { it.copy(sleepTimerOption = option, sleepRemainingSeconds = totalSeconds) }
        _messages.tryEmit("Sleep timer set for ${option.label}.")
        sleepTimerJob = viewModelScope.launch {
          var remaining = totalSeconds
          while (remaining > 0) {
            delay(1000L)
            remaining--
            _localState.update { it.copy(sleepRemainingSeconds = remaining) }
            // Smooth 10-second gentle fade-out at end of timer
            if (remaining in 1..10) {
              val gain = remaining / 10f
              playerEngine.setVolume(gain)
              val curAmb = _localState.value.ambient
              if (curAmb.masterEnabled) {
                ambientEngine.update(true, curAmb.rainVolume, curAmb.birdsVolume, curAmb.windVolume, masterGain = gain)
              }
            }
          }
          playerEngine.pause()
          playerEngine.setVolume(1f)
          val curAmb = _localState.value.ambient
          ambientEngine.update(false, curAmb.rainVolume, curAmb.birdsVolume, curAmb.windVolume, masterGain = 1f)
          _localState.update {
            it.copy(
              sleepTimerOption = SleepTimerOption.OFF,
              sleepRemainingSeconds = null,
              ambient = it.ambient.copy(masterEnabled = false),
            )
          }
          _messages.tryEmit("Sleep timer completed. Recitation paused.")
        }
      }
    }
  }

  private fun cancelSleepTimer() {
    sleepTimerJob?.cancel()
    sleepTimerJob = null
    playerEngine.setVolume(1f)
    _localState.update { it.copy(sleepTimerOption = SleepTimerOption.OFF, sleepRemainingSeconds = null) }
  }

  fun dismissError() {
    playerEngine.clearError()
  }

  fun isOfflineCached(reciterId: String, surahNumber: Int): Boolean {
    return _cachedKeys.value.contains(trackKey(reciterId, surahNumber))
  }

  override fun onCleared() {
    super.onCleared()
    sleepTimerJob?.cancel()
    ambientEngine.stop()
    playerEngine.release()
  }
}

fun formatTimeMs(ms: Long): String {
  if (ms <= 0L) return "0:00"
  val totalSec = ms / 1000L
  val hours = totalSec / 3600L
  val mins = (totalSec % 3600L) / 60L
  val secs = totalSec % 60L
  return if (hours > 0) {
    "$hours:${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
  } else {
    "$mins:${secs.toString().padStart(2, '0')}"
  }
}

fun formatCountdown(seconds: Int): String {
  val m = seconds / 60
  val s = seconds % 60
  return "$m:${s.toString().padStart(2, '0')}"
}

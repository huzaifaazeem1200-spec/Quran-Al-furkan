package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class PlayerEngineState(
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val isPrepared: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
  val errorMessage: String? = null,
)

class RecitationPlayerEngine(
  private val context: Context,
  private val scope: CoroutineScope,
  private val onTrackCompleted: () -> Unit,
) {
  private val _state = MutableStateFlow(PlayerEngineState())
  val state: StateFlow<PlayerEngineState> = _state.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var progressJob: Job? = null
  private var currentVolume: Float = 1.0f
  private var activeSourceKey: String? = null

  private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .followRedirects(true)
    .build()

  private val offlineDir: File by lazy {
    File(context.filesDir, "recitations").apply { mkdirs() }
  }

  fun localFileFor(reciterId: String, surahNumber: Int): File {
    val padded = surahNumber.toString().padStart(3, '0')
    return File(offlineDir, "${reciterId}_$padded.mp3")
  }

  fun isCachedOffline(reciterId: String, surahNumber: Int): Boolean {
    val file = localFileFor(reciterId, surahNumber)
    return file.exists() && file.length() > 8_192L
  }

  fun playSource(sourceKey: String, remoteUrl: String, localFile: File? = null, autoPlay: Boolean = true) {
    if (activeSourceKey == sourceKey && _state.value.isPrepared && mediaPlayer != null) {
      if (autoPlay && !_state.value.isPlaying) {
        resume()
      }
      return
    }

    releasePlayerOnly()
    activeSourceKey = sourceKey
    _state.value = _state.value.copy(
      isPlaying = false,
      isBuffering = true,
      isPrepared = false,
      positionMs = 0L,
      durationMs = 0L,
      errorMessage = null,
    )

    val useLocal = localFile != null && localFile.exists() && localFile.length() > 8_192L
    val targetDataSource = if (useLocal) localFile!!.absolutePath else remoteUrl

    val mp = MediaPlayer()
    mediaPlayer = mp
    try {
      mp.setAudioAttributes(
        AudioAttributes.Builder()
          .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .build()
      )
      mp.setDataSource(targetDataSource)
      mp.setVolume(currentVolume, currentVolume)

      mp.setOnPreparedListener { player ->
        if (mediaPlayer !== player) return@setOnPreparedListener
        applySpeedInternal(player, _state.value.playbackSpeed)
        val dur = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
        _state.value = _state.value.copy(
          isBuffering = false,
          isPrepared = true,
          durationMs = dur,
          errorMessage = null,
        )
        if (autoPlay) {
          player.start()
          _state.value = _state.value.copy(isPlaying = true)
          startProgressLoop()
        }
      }

      mp.setOnInfoListener { _, what, _ ->
        when (what) {
          MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
            _state.value = _state.value.copy(isBuffering = true)
          }
          MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
            _state.value = _state.value.copy(isBuffering = false)
          }
        }
        false
      }

      mp.setOnCompletionListener { player ->
        if (mediaPlayer !== player) return@setOnCompletionListener
        stopProgressLoop()
        _state.value = _state.value.copy(
          isPlaying = false,
          positionMs = _state.value.durationMs,
        )
        onTrackCompleted()
      }

      mp.setOnErrorListener { player, _, _ ->
        if (mediaPlayer !== player) return@setOnErrorListener true
        stopProgressLoop()
        _state.value = _state.value.copy(
          isPlaying = false,
          isBuffering = false,
          isPrepared = false,
          errorMessage = if (useLocal) {
            "Offline file could not be played. Try streaming online."
          } else {
            "Unable to stream right now. Check connection or try another reciter."
          },
        )
        true
      }

      mp.prepareAsync()
    } catch (_: Exception) {
      releasePlayerOnly()
      _state.value = _state.value.copy(
        isPlaying = false,
        isBuffering = false,
        isPrepared = false,
        errorMessage = "Could not load recitation audio.",
      )
    }
  }

  fun togglePlayPause(fallbackStart: () -> Unit) {
    val mp = mediaPlayer
    if (mp == null || !_state.value.isPrepared) {
      fallbackStart()
      return
    }
    if (_state.value.isPlaying) {
      pause()
    } else {
      resume()
    }
  }

  fun pause() {
    val mp = mediaPlayer ?: return
    runCatching {
      if (mp.isPlaying) {
        mp.pause()
      }
    }
    stopProgressLoop()
    _state.value = _state.value.copy(isPlaying = false)
  }

  fun resume() {
    val mp = mediaPlayer ?: return
    if (!_state.value.isPrepared) return
    runCatching {
      applySpeedInternal(mp, _state.value.playbackSpeed)
      mp.start()
      _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
      startProgressLoop()
    }
  }

  fun seekTo(positionMs: Long) {
    val mp = mediaPlayer ?: return
    if (!_state.value.isPrepared) return
    val clamped = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L))
    runCatching {
      mp.seekTo(clamped.toInt())
      _state.value = _state.value.copy(positionMs = clamped)
    }
  }

  fun setPlaybackSpeed(speed: Float) {
    val safeSpeed = speed.coerceIn(0.75f, 2.0f)
    _state.value = _state.value.copy(playbackSpeed = safeSpeed)
    val mp = mediaPlayer ?: return
    if (_state.value.isPrepared) {
      applySpeedInternal(mp, safeSpeed)
    }
  }

  fun setVolume(volume: Float) {
    currentVolume = volume.coerceIn(0f, 1f)
    runCatching {
      mediaPlayer?.setVolume(currentVolume, currentVolume)
    }
  }

  fun clearError() {
    _state.value = _state.value.copy(errorMessage = null)
  }

  private fun applySpeedInternal(player: MediaPlayer, speed: Float) {
    runCatching {
      val wasPlaying = player.isPlaying
      val params: PlaybackParams = player.playbackParams ?: PlaybackParams()
      params.speed = speed
      player.playbackParams = params
      if (!wasPlaying && player.isPlaying) {
        player.pause()
      }
    }
  }

  private fun startProgressLoop() {
    stopProgressLoop()
    progressJob = scope.launch {
      while (isActive) {
        val mp = mediaPlayer
        if (mp != null && _state.value.isPrepared) {
          val pos = runCatching { mp.currentPosition.toLong().coerceAtLeast(0L) }.getOrDefault(_state.value.positionMs)
          val dur = runCatching { mp.duration.toLong().coerceAtLeast(0L) }.getOrDefault(_state.value.durationMs)
          _state.value = _state.value.copy(
            positionMs = pos,
            durationMs = if (dur > 0L) dur else _state.value.durationMs,
          )
        }
        delay(250L)
      }
    }
  }

  private fun stopProgressLoop() {
    progressJob?.cancel()
    progressJob = null
  }

  suspend fun downloadForOffline(
    reciterId: String,
    surahNumber: Int,
    remoteUrl: String,
    onProgress: (Float) -> Unit,
  ): Result<File> = withContext(Dispatchers.IO) {
    val destination = localFileFor(reciterId, surahNumber)
    val tempFile = File(offlineDir, "${destination.name}.part")
    try {
      val request = Request.Builder().url(remoteUrl).build()
      httpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          return@withContext Result.failure(IllegalStateException("Server returned HTTP ${response.code}"))
        }
        val body = response.body ?: return@withContext Result.failure(IllegalStateException("Empty audio response"))
        val totalBytes = body.contentLength()
        var downloadedBytes = 0L
        var lastReported = -1
        body.byteStream().use { input ->
          FileOutputStream(tempFile).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
              val read = input.read(buffer)
              if (read == -1) break
              output.write(buffer, 0, read)
              downloadedBytes += read
              if (totalBytes > 0) {
                val pct = ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100)
                if (pct != lastReported) {
                  lastReported = pct
                  onProgress(pct / 100f)
                }
              }
            }
          }
        }
      }
      if (tempFile.length() < 8_192L) {
        tempFile.delete()
        return@withContext Result.failure(IllegalStateException("Incomplete audio download"))
      }
      if (destination.exists()) destination.delete()
      tempFile.renameTo(destination)
      Result.success(destination)
    } catch (e: Exception) {
      tempFile.delete()
      Result.failure(e)
    }
  }

  fun deleteOfflineFile(reciterId: String, surahNumber: Int) {
    runCatching {
      localFileFor(reciterId, surahNumber).delete()
    }
  }

  private fun releasePlayerOnly() {
    stopProgressLoop()
    val old = mediaPlayer
    mediaPlayer = null
    activeSourceKey = null
    if (old != null) {
      runCatching {
        old.setOnPreparedListener(null)
        old.setOnCompletionListener(null)
        old.setOnErrorListener(null)
        old.setOnInfoListener(null)
        old.reset()
        old.release()
      }
    }
  }

  fun release() {
    releasePlayerOnly()
  }
}

package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight real-time procedural ambient audio engine using Android AudioTrack.
 * Synthesizes gentle Rain, soft Birds chirping, and calm breathing Wind independently
 * of recitation playback with zero large bundled audio assets.
 */
class AmbientAudioEngine(private val scope: CoroutineScope) {
  @Volatile private var masterEnabled: Boolean = false
  @Volatile private var masterGain: Float = 1.0f
  @Volatile private var rainVolume: Float = 0.45f
  @Volatile private var birdsVolume: Float = 0.25f
  @Volatile private var windVolume: Float = 0.35f

  private var renderJob: Job? = null

  fun update(
    masterEnabled: Boolean,
    rain: Float,
    birds: Float,
    wind: Float,
    masterGain: Float = 1.0f,
  ) {
    this.masterEnabled = masterEnabled
    this.rainVolume = rain.coerceIn(0f, 1f)
    this.birdsVolume = birds.coerceIn(0f, 1f)
    this.windVolume = wind.coerceIn(0f, 1f)
    this.masterGain = masterGain.coerceIn(0f, 1f)

    if (masterEnabled) {
      startIfNeeded()
    } else {
      stop()
    }
  }

  private fun startIfNeeded() {
    if (renderJob?.isActive == true) return
    renderJob = scope.launch(Dispatchers.Default) {
      val sampleRate = 22_050
      val minBuf = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(4096)

      val track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        )
        .setBufferSizeInBytes(minBuf * 2)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

      val bufferSamples = 2048
      val pcmBuffer = ShortArray(bufferSamples)

      // Rain pink/brown filter states
      var b0 = 0f
      var b1 = 0f
      var b2 = 0f
      var dropEnv = 0f

      // Wind breathing LFO & bandpass-ish states
      var windPhase = 0.0
      var windLow = 0f
      var windLow2 = 0f

      // Gentle birds chirp state
      var birdCooldown = sampleRate * 2
      var birdSampleIdx = 0
      var birdDuration = 0
      var birdBaseFreq = 2600.0
      var birdSweep = 600.0
      var birdPhase = 0.0
      var birdSecondNote = false

      var smoothRain = rainVolume
      var smoothBirds = birdsVolume
      var smoothWind = windVolume
      var smoothMaster = masterGain

      val rng = Random(System.currentTimeMillis())

      try {
        track.play()
        while (isActive && masterEnabled) {
          val targetRain = rainVolume
          val targetBirds = birdsVolume
          val targetWind = windVolume
          val targetMaster = masterGain

          for (i in 0 until bufferSamples) {
            // Smooth parameter transitions to avoid clicks
            smoothRain += (targetRain - smoothRain) * 0.002f
            smoothBirds += (targetBirds - smoothBirds) * 0.002f
            smoothWind += (targetWind - smoothWind) * 0.002f
            smoothMaster += (targetMaster - smoothMaster) * 0.002f

            val white = (rng.nextFloat() * 2f - 1f)

            // 1. Soft Rain: gentle low-passed pink noise + delicate droplet shimmer
            b0 = 0.997f * b0 + white * 0.029f
            b1 = 0.985f * b1 + white * 0.032f
            b2 = 0.950f * b2 + white * 0.048f
            val rainNoise = (b0 + b1 + b2 + white * 0.028f)
            if (rng.nextFloat() < 0.00045f) {
              dropEnv = 0.35f + rng.nextFloat() * 0.25f
            }
            dropEnv *= 0.991f
            val rainSample = (rainNoise * 0.55f + white * dropEnv * 0.14f) * smoothRain

            // 2. Soft Wind: slowly undulating low-mid filtered air
            windPhase += 2.0 * PI * 0.11 / sampleRate
            if (windPhase > 2.0 * PI) windPhase -= 2.0 * PI
            val breezeMod = (0.55 + 0.45 * sin(windPhase) * 0.7 + 0.22 * sin(windPhase * 2.3)).toFloat()
            val windAlpha = (0.015f + 0.032f * breezeMod)
            windLow += windAlpha * (white - windLow)
            windLow2 += windAlpha * 1.4f * (windLow - windLow2)
            val windSample = windLow2 * 1.8f * breezeMod * smoothWind

            // 3. Soft Distant Birds: sparse gentle melodic chirps
            var birdSample = 0f
            if (smoothBirds > 0.01f) {
              if (birdDuration <= 0) {
                birdCooldown--
                if (birdCooldown <= 0) {
                  birdDuration = (sampleRate * (0.14 + rng.nextDouble() * 0.18)).toInt()
                  birdSampleIdx = 0
                  birdBaseFreq = 2150.0 + rng.nextDouble() * 1450.0
                  birdSweep = if (rng.nextBoolean()) 480.0 + rng.nextDouble() * 520.0 else -(360.0 + rng.nextDouble() * 380.0)
                  birdSecondNote = rng.nextFloat() < 0.45f
                  birdCooldown = (sampleRate * (if (birdSecondNote) 0.14 else (1.8 + rng.nextDouble() * 3.8))).toInt()
                }
              } else {
                val p = birdSampleIdx.toDouble() / birdDuration.toDouble()
                val env = sin(PI * p).toFloat() * sin(PI * p).toFloat()
                val vibrato = sin(2.0 * PI * 22.0 * birdSampleIdx / sampleRate) * 45.0
                val freq = (birdBaseFreq + birdSweep * p + vibrato).coerceAtLeast(1200.0)
                birdPhase += 2.0 * PI * freq / sampleRate
                birdSample = (sin(birdPhase).toFloat() * env * 0.11f) * smoothBirds
                birdSampleIdx++
                if (birdSampleIdx >= birdDuration) {
                  birdDuration = 0
                }
              }
            }

            val mixed = (rainSample * 0.58f + windSample * 0.52f + birdSample * 0.90f) * smoothMaster * 0.65f
            val clamped = mixed.coerceIn(-0.98f, 0.98f)
            pcmBuffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
          }

          track.write(pcmBuffer, 0, bufferSamples)
        }
      } catch (_: Exception) {
        // Ignore unexpected AudioTrack errors cleanly
      } finally {
        runCatching {
          track.pause()
          track.flush()
          track.release()
        }
      }
    }
  }

  fun stop() {
    masterEnabled = false
    renderJob?.cancel()
    renderJob = null
  }
}

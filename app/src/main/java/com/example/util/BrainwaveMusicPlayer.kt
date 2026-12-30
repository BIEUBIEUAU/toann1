package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

enum class BrainwaveTrack(
    val key: String,
    val label: String,
    val emoji: String,
    val description: String,
    val bpm: Int,
    val melodyMidi: IntArray,
    val bassMidi: IntArray,
    val timbre: String,
) {
    SUNNY_GARDEN(
        key = "sunny_garden",
        label = "Vườn Nắng Mai",
        emoji = "🌻",
        description = "Vui tươi, nhẹ nhàng như buổi sáng",
        bpm = 120,
        // C major cheerful xylophone tune (16 eighth-note beats)
        melodyMidi = intArrayOf(60, 64, 67, 72, 69, 67, 64, 67, 65, 69, 72, 69, 67, 64, 62, 60),
        bassMidi = intArrayOf(48, 0, 55, 0, 45, 0, 52, 0, 41, 0, 48, 0, 43, 0, 55, 0),
        timbre = "marimba",
    ),
    PENGUIN_DANCE(
        key = "penguin_dance",
        label = "Điệu Nhảy Cánh Cụt",
        emoji = "🐧",
        description = "Rộn ràng, đáng yêu, tràn năng lượng",
        bpm = 132,
        // F major bouncy playful melody
        melodyMidi = intArrayOf(65, 69, 72, 69, 74, 72, 69, 65, 67, 70, 74, 70, 72, 69, 67, 65),
        bassMidi = intArrayOf(53, 0, 53, 0, 50, 0, 50, 0, 46, 0, 46, 0, 48, 0, 53, 0),
        timbre = "bounce",
    ),
    STAR_BELLS(
        key = "star_bells",
        label = "Chuông Sao Lung Linh",
        emoji = "✨",
        description = "Trong trẻo như hộp nhạc cổ tích",
        bpm = 108,
        // G major twinkling music box melody
        melodyMidi = intArrayOf(67, 71, 74, 79, 76, 74, 71, 69, 67, 72, 76, 72, 74, 71, 69, 67),
        bassMidi = intArrayOf(55, 0, 0, 0, 52, 0, 0, 0, 48, 0, 0, 0, 50, 0, 0, 0),
        timbre = "bell",
    ),
    RAINBOW_TRAIN(
        key = "rainbow_train",
        label = "Chuyến Tàu Cầu Vồng",
        emoji = "🚂",
        description = "Nhịp nhanh vui vẻ, bé thích mê",
        bpm = 140,
        // D major happy train rhythm
        melodyMidi = intArrayOf(62, 66, 69, 66, 69, 74, 71, 69, 67, 71, 74, 71, 69, 66, 64, 62),
        bassMidi = intArrayOf(50, 57, 50, 57, 47, 54, 47, 54, 43, 50, 43, 50, 45, 52, 50, 0),
        timbre = "marimba",
    ),
    CANDY_CLOUD(
        key = "candy_cloud",
        label = "Đám Mây Kẹo Ngọt",
        emoji = "🍬",
        description = "Ngọt ngào, êm tai khi làm toán",
        bpm = 114,
        // C pentatonic sweet kalimba tune
        melodyMidi = intArrayOf(72, 69, 67, 64, 67, 69, 72, 74, 76, 74, 72, 69, 67, 64, 62, 64),
        bassMidi = intArrayOf(48, 0, 55, 0, 45, 0, 52, 0, 41, 0, 48, 0, 43, 0, 55, 0),
        timbre = "kalimba",
    );

    companion object {
        fun fromKey(key: String?): BrainwaveTrack =
            entries.firstOrNull { it.key == key } ?: SUNNY_GARDEN
    }
}

/**
 * Generates cheerful, kid-friendly stereo melodies (marimba, music-box bell, kalimba)
 * completely offline using AudioTrack MODE_STATIC.
 */
class BrainwaveMusicPlayer {
    private var audioTrack: AudioTrack? = null
    private var currentTrack: BrainwaveTrack? = null
    private var isPlayingState: Boolean = false

    fun update(
        enabled: Boolean,
        track: BrainwaveTrack,
        isForeground: Boolean,
        volumePercent: Int = 70,
        ducked: Boolean = false,
    ) {
        val shouldPlay = enabled && isForeground && volumePercent > 0
        if (!shouldPlay) {
            pauseAndRelease()
            return
        }
        val effectiveVol = ((volumePercent.coerceIn(0, 100) / 100f) * if (ducked) 0.30f else 1.0f)
            .coerceIn(0f, 1f)
        if (isPlayingState && currentTrack == track && audioTrack != null) {
            runCatching { audioTrack?.setVolume(effectiveVol) }
            return
        }
        startTrack(track, effectiveVol)
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69.0) / 12.0)

    private fun startTrack(track: BrainwaveTrack, initialVolume: Float) {
        pauseAndRelease()
        runCatching {
            val sampleRate = 22_050
            val steps = track.melodyMidi.size // 16 steps
            val stepSec = 60.0 / track.bpm.toDouble() / 2.0 // Eighth-note step
            val totalSec = steps * stepSec
            val frameCount = (sampleRate * totalSec).toInt()
            val mixL = DoubleArray(frameCount)
            val mixR = DoubleArray(frameCount)
            val twoPi = 2.0 * PI

            // Render melody notes with warm kid-friendly envelopes
            for (step in 0 until steps) {
                val startFrame = (step * stepSec * sampleRate).toInt()
                val noteLenFrames = (stepSec * 1.65 * sampleRate).toInt()
                val mNote = track.melodyMidi[step]
                if (mNote > 0) {
                    val freq = midiToFreq(mNote)
                    val pan = if (step % 2 == 0) 0.56 else 0.44
                    for (j in 0 until noteLenFrames) {
                        val idx = (startFrame + j) % frameCount
                        val t = j.toDouble() / sampleRate
                        val attack = (t / 0.008).coerceAtMost(1.0)
                        val wave = when (track.timbre) {
                            "bell" -> {
                                val env = exp(-t * 4.8) * attack
                                (0.68 * sin(twoPi * freq * t) +
                                    0.24 * sin(twoPi * freq * 2.0 * t) +
                                    0.08 * sin(twoPi * freq * 3.0 * t)) * env * 0.45
                            }

                            "kalimba" -> {
                                val env = exp(-t * 5.6) * attack
                                (0.76 * sin(twoPi * freq * t) +
                                    0.18 * sin(twoPi * freq * 2.0 * t)) * env * 0.48
                            }

                            "bounce" -> {
                                val env = exp(-t * 7.2) * attack
                                (0.72 * sin(twoPi * freq * t) +
                                    0.22 * sin(twoPi * freq * 2.0 * t) +
                                    0.06 * sin(twoPi * freq * 4.0 * t)) * env * 0.48
                            }

                            else -> { // marimba
                                val env = exp(-t * 6.0) * attack
                                (0.78 * sin(twoPi * freq * t) +
                                    0.16 * sin(twoPi * freq * 3.0 * t) +
                                    0.06 * sin(twoPi * freq * 4.0 * t)) * env * 0.48
                            }
                        }
                        mixL[idx] += wave * (0.65 + pan * 0.35)
                        mixR[idx] += wave * (0.65 + (1.0 - pan) * 0.35)
                    }
                }

                // Soft warm bass accompaniment
                val bNote = track.bassMidi[step]
                if (bNote > 0) {
                    val bFreq = midiToFreq(bNote)
                    val bLen = (stepSec * 2.2 * sampleRate).toInt()
                    for (j in 0 until bLen) {
                        val idx = (startFrame + j) % frameCount
                        val t = j.toDouble() / sampleRate
                        val attack = (t / 0.015).coerceAtMost(1.0)
                        val env = exp(-t * 3.8) * attack
                        val bass = sin(twoPi * bFreq * t) * env * 0.25
                        mixL[idx] += bass
                        mixR[idx] += bass
                    }
                }
            }

            val pcm = ShortArray(frameCount * 2)
            // Keep gentle cozy volume behind Vietnamese voice
            val masterGain = 0.32 * Short.MAX_VALUE
            for (i in 0 until frameCount) {
                val sampleL = (mixL[i] * masterGain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                val sampleR = (mixR[i] * masterGain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                pcm[i * 2] = sampleL.toShort()
                pcm[i * 2 + 1] = sampleR.toShort()
            }

            val newTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .build(),
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            newTrack.write(pcm, 0, pcm.size)
            newTrack.setLoopPoints(0, frameCount, -1)
            newTrack.setVolume(initialVolume)
            newTrack.play()

            audioTrack = newTrack
            currentTrack = track
            isPlayingState = true
        }.onFailure {
            audioTrack = null
            currentTrack = null
            isPlayingState = false
        }
    }

    private fun pauseAndRelease() {
        runCatching {
            audioTrack?.let { tr ->
                if (tr.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    tr.pause()
                    tr.stop()
                }
                tr.release()
            }
        }
        audioTrack = null
        currentTrack = null
        isPlayingState = false
    }

    fun release() {
        pauseAndRelease()
    }
}

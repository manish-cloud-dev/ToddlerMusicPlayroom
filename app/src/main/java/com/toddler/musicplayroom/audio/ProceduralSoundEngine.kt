package com.toddler.musicplayroom.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ProceduralSoundEngine : SoundEngine {

    private val sampleRate = 24000
    // C4, D4, E4, G4, A4, C5 (C Major Pentatonic)
    private val pentatonicFreqs = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25)

    private val xyloBuffers = Array(6) { i -> synthesizeNote(pentatonicFreqs[i], isPiano = false) }
    private val pianoBuffers = Array(6) { i -> synthesizeNote(pentatonicFreqs[i], isPiano = true) }
    private val animalBuffers = AnimalType.entries.associateWith { synthesizeAnimal(it) }

    private val oneShotExecutor = Executors.newCachedThreadPool()
    private val activeOneShots = ConcurrentHashMap.newKeySet<AudioTrack>()

    // 5-voice real-time synth state (used in Part 2)
    internal data class SynthVoice(
        @Volatile var freq: Double,
        @Volatile var vibratoMix: Double,
        var phase: Double = 0.0,
        var lfoPhase: Double = 0.0
    )

    internal val synthVoices = ConcurrentHashMap<Int, SynthVoice>()
    @Volatile internal var isRunning = true
    private var synthThread: Thread? = null

    init {
        startSynthMixerThread()
    }

    override fun playPentatonicNote(noteIndex: Int, isPiano: Boolean) {
        val idx = noteIndex.coerceIn(0, 5)
        val pcm = if (isPiano) pianoBuffers[idx] else xyloBuffers[idx]
        playStaticBuffer(pcm)
    }

    override fun playAnimalSound(animal: AnimalType) {
        animalBuffers[animal]?.let { playStaticBuffer(it) }
    }

    private fun playStaticBuffer(pcm: ShortArray) {
        oneShotExecutor.execute {
            if (!isRunning) return@execute
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                activeOneShots.add(track)
                track.play()

                Thread.sleep((pcm.size * 1000L) / sampleRate + 40L)
                activeOneShots.remove(track)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Safe guard against rapid lifecycle teardown
            }
        }
    }

    private fun synthesizeNote(freq: Double, isPiano: Boolean): ShortArray {
        val durationSec = if (isPiano) 0.65 else 0.55
        val count = (sampleRate * durationSec).toInt()
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * (if (isPiano) 5.5 else 7.0)) * (1.0 - exp(-t * 400.0))
            val fundamental = sin(2.0 * PI * freq * t)
            val overtone = if (isPiano) {
                0.35 * sin(2.0 * PI * freq * 2.0 * t) + 0.15 * sin(2.0 * PI * freq * 3.0 * t)
            } else {
                0.45 * sin(2.0 * PI * freq * 4.0 * t) * exp(-t * 18.0)
            }
            ((fundamental + overtone) * env * 14000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeAnimal(type: AnimalType): ShortArray {
        val durationSec = 0.45
        val count = (sampleRate * durationSec).toInt()
        var phase = 0.0
        val rng = Random(type.ordinal)
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 4.5) * (1.0 - exp(-t * 180.0))
            val sample = when (type) {
                AnimalType.LION -> { // Deep gravelly roar
                    val f = 135.0 - 45.0 * t
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) + 0.5 * sin(phase * 2.0) + 0.35 * (rng.nextDouble() * 2 - 1))
                }
                AnimalType.FROG -> { // Bouncy ribbit pitch sweep
                    val f = 220.0 + 380.0 * sin(PI * (t / durationSec))
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * (0.6 + 0.4 * sin(2.0 * PI * 32.0 * t))
                }
                AnimalType.DUCK -> { // Nasal quack formant
                    val f = 310.0 - 70.0 * t
                    phase += 2.0 * PI * f / sampleRate
                    (sin(phase) + 0.7 * sin(phase * 3.0) + 0.5 * sin(phase * 5.0)) * 0.6
                }
                AnimalType.COW -> { // Warm low moo
                    val f = 155.0 + 25.0 * sin(PI * t * 2.0)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) + 0.4 * sin(phase * 2.0)
                }
                AnimalType.MONKEY -> { // Playful double chirp
                    val pulse = if (t < 0.2) t / 0.2 else (t - 0.22) / 0.23
                    val f = 520.0 + 340.0 * sin(PI * pulse.coerceIn(0.0, 1.0))
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase) * if (t in 0.19..0.22) 0.1 else 1.0
                }
                AnimalType.BIRD -> { // High sweet tweet
                    val f = 1350.0 + 450.0 * sin(2.0 * PI * 14.0 * t)
                    phase += 2.0 * PI * f / sampleRate
                    sin(phase)
                }
            }
            (sample * env * 13000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

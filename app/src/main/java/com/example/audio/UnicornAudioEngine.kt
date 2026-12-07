package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Real-time procedural PCM audio synthesizer modeled after the 162.7cc 4-stroke single-cylinder
 * Honda Unicorn engine, plus mixed Indian dual-tone horn, suspension thuds, and arcade chimes.
 */
class UnicornAudioEngine : EngineSoundPlayer {

    companion object {
        private const val TAG = "UnicornAudioEngine"
        private const val SAMPLE_RATE = 22050
        private const val CHUNK_SAMPLES = 512
        private const val TWO_PI = (2.0 * PI)
    }

    private data class EngineParams(
        val rpm: Float = 1250f,
        val throttleOpen: Boolean = false,
        val speedKmh: Float = 0f
    )

    private val isEnabled = AtomicBoolean(true)
    private val isRunning = AtomicBoolean(false)
    private val params = AtomicReference(EngineParams())

    // One-shot effect timers (in samples remaining), written from UI/game thread, read by audio thread
    @Volatile private var hornSamplesLeft: Int = 0
    @Volatile private var starSamplesLeft: Int = 0
    @Volatile private var chaiSamplesLeft: Int = 0
    @Volatile private var thudSamplesLeft: Int = 0
    @Volatile private var shiftDipSamplesLeft: Int = 0
    @Volatile private var wheelieSamplesLeft: Int = 0
    @Volatile private var indicatorTickSamplesLeft: Int = 0

    private var workerThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    override fun setEnabled(enabled: Boolean) {
        isEnabled.set(enabled)
        if (!enabled) {
            stopEngine()
        }
    }

    override fun startEngine() {
        if (!isEnabled.get()) return
        if (isRunning.getAndSet(true)) return

        val thread = Thread({ runAudioLoop() }, "UnicornAudioSynth")
        thread.priority = Thread.MAX_PRIORITY
        workerThread = thread
        thread.start()
    }

    override fun stopEngine() {
        if (!isRunning.getAndSet(false)) return
        workerThread?.interrupt()
        workerThread = null
        releaseTrack()
    }

    override fun updateEngineState(rpm: Float, throttleOpen: Boolean, speedKmh: Float) {
        params.set(
            EngineParams(
                rpm = rpm.coerceIn(1100f, 8800f),
                throttleOpen = throttleOpen,
                speedKmh = speedKmh.coerceIn(0f, 130f)
            )
        )
    }

    override fun playHorn() {
        if (!isEnabled.get()) return
        hornSamplesLeft = (SAMPLE_RATE * 0.36f).toInt()
    }

    override fun playStarChime() {
        if (!isEnabled.get()) return
        starSamplesLeft = (SAMPLE_RATE * 0.24f).toInt()
    }

    override fun playChaiPowerup() {
        if (!isEnabled.get()) return
        chaiSamplesLeft = (SAMPLE_RATE * 0.42f).toInt()
    }

    override fun playSpeedBreakerThud() {
        if (!isEnabled.get()) return
        thudSamplesLeft = (SAMPLE_RATE * 0.14f).toInt()
    }

    override fun playGearShiftTick() {
        if (!isEnabled.get()) return
        shiftDipSamplesLeft = (SAMPLE_RATE * 0.08f).toInt()
    }

    override fun playWheelieFanfare() {
        if (!isEnabled.get()) return
        wheelieSamplesLeft = (SAMPLE_RATE * 0.34f).toInt()
    }

    override fun playIndicatorTick() {
        if (!isEnabled.get()) return
        indicatorTickSamplesLeft = (SAMPLE_RATE * 0.025f).toInt()
    }

    override fun release() {
        stopEngine()
    }

    private fun runAudioLoop() {
        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 4)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack initialization failed: ${e.message}")
            isRunning.set(false)
            return
        }

        audioTrack = track
        try {
            track.play()
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack play failed: ${e.message}")
            isRunning.set(false)
            releaseTrack()
            return
        }

        val buffer = ShortArray(CHUNK_SAMPLES)
        var crankPhase = 0.0
        var mufflerPhase = 0.0
        var hornPhaseA = 0.0
        var hornPhaseB = 0.0
        var sfxPhase = 0.0
        var smoothedRpm = 1250.0
        var smoothedLoad = 0.15
        var lfsr = 0xACE1

        while (isRunning.get() && isEnabled.get()) {
            val current = params.get()
            val targetRpm = current.rpm.toDouble()
            val targetLoad = if (current.throttleOpen) 0.92 else 0.22

            for (i in 0 until CHUNK_SAMPLES) {
                smoothedRpm += (targetRpm - smoothedRpm) * 0.0045
                smoothedLoad += (targetLoad - smoothedLoad) * 0.008

                // 4-stroke single cylinder firing frequency = RPM / 120 Hz
                val firingHz = (smoothedRpm / 120.0).coerceIn(9.0, 75.0)
                crankPhase += TWO_PI * firingHz / SAMPLE_RATE
                if (crankPhase >= TWO_PI) crankPhase -= TWO_PI

                // Muffler cavity resonance climbs gently with RPM for authentic Unicorn purr
                val mufflerHz = 78.0 + (smoothedRpm - 1200.0) * 0.022
                mufflerPhase += TWO_PI * mufflerHz / SAMPLE_RATE
                if (mufflerPhase >= TWO_PI) mufflerPhase -= TWO_PI

                // Smooth 4-stroke combustion pulse + harmonics
                val fundamental = sin(crankPhase)
                val secondHarmonic = sin(crankPhase * 2.0) * 0.58
                val thirdHarmonic = sin(crankPhase * 3.0) * (0.24 + 0.18 * smoothedLoad)
                val fourthHarmonic = sin(crankPhase * 4.0) * (0.12 + 0.16 * smoothedLoad)
                val combustionEnvelope = 0.55 + 0.45 * sin(crankPhase)
                val exhaustResonance = sin(mufflerPhase) * combustionEnvelope * 0.52

                // Subtle white noise burst for air-intake & exhaust breath
                val bit = ((lfsr shr 0) xor (lfsr shr 2) xor (lfsr shr 3) xor (lfsr shr 5)) and 1
                lfsr = (lfsr shr 1) or (bit shl 15)
                val noise = ((lfsr and 0xFFFF) / 32768.0 - 1.0) * (0.04 + 0.06 * smoothedLoad)

                // Soft-clip saturation for warm motorcycle exhaust tone
                var engineSample = tanh(
                    (fundamental * 0.5 + secondHarmonic + thirdHarmonic + fourthHarmonic +
                        exhaustResonance + noise) * (0.85 + 0.35 * smoothedLoad)
                ) * (0.19 + 0.13 * smoothedLoad)

                // Brief ignition cut dip during gear upshift
                val shiftLeft = shiftDipSamplesLeft
                if (shiftLeft > 0) {
                    shiftDipSamplesLeft = shiftLeft - 1
                    engineSample *= 0.35
                }

                var mix = engineSample

                // Classic Indian dual-tone "Peep-Peep!" bike horn (415Hz + 523Hz double beep)
                val hLeft = hornSamplesLeft
                if (hLeft > 0) {
                    hornSamplesLeft = hLeft - 1
                    val totalHorn = (SAMPLE_RATE * 0.36f).toInt()
                    val elapsedRatio = 1.0 - (hLeft.toDouble() / totalHorn)
                    val beepGate = if (elapsedRatio < 0.42 || elapsedRatio > 0.55) 1.0 else 0.0
                    hornPhaseA += TWO_PI * 415.0 / SAMPLE_RATE
                    hornPhaseB += TWO_PI * 523.25 / SAMPLE_RATE
                    val reedHorn = tanh((sin(hornPhaseA) + sin(hornPhaseB) * 0.85) * 1.9)
                    mix += reedHorn * 0.34 * beepGate
                }

                // Bright Star pickup chime (ascending triad)
                val sLeft = starSamplesLeft
                if (sLeft > 0) {
                    starSamplesLeft = sLeft - 1
                    val total = (SAMPLE_RATE * 0.24f).toInt()
                    val progress = 1.0 - (sLeft.toDouble() / total)
                    val freq = when {
                        progress < 0.33 -> 1046.5 // C6
                        progress < 0.66 -> 1318.5 // E6
                        else -> 1568.0 // G6
                    }
                    sfxPhase += TWO_PI * freq / SAMPLE_RATE
                    val env = (1.0 - progress).coerceIn(0.0, 1.0)
                    mix += sin(sfxPhase) * 0.28 * env
                }

                // Irani Chai boost fanfare
                val cLeft = chaiSamplesLeft
                if (cLeft > 0) {
                    chaiSamplesLeft = cLeft - 1
                    val total = (SAMPLE_RATE * 0.42f).toInt()
                    val progress = 1.0 - (cLeft.toDouble() / total)
                    val freq = 587.33 + progress * 587.33
                    sfxPhase += TWO_PI * freq / SAMPLE_RATE
                    val env = sin(progress * PI)
                    mix += (sin(sfxPhase) * 0.22 + sin(sfxPhase * 1.5) * 0.12) * env
                }

                // Wheelie fanfare double bell
                val wLeft = wheelieSamplesLeft
                if (wLeft > 0) {
                    wheelieSamplesLeft = wLeft - 1
                    val total = (SAMPLE_RATE * 0.34f).toInt()
                    val progress = 1.0 - (wLeft.toDouble() / total)
                    val freq = if (progress < 0.45) 880.0 else 1174.66
                    sfxPhase += TWO_PI * freq / SAMPLE_RATE
                    mix += sin(sfxPhase) * 0.26 * (1.0 - progress)
                }

                // Suspension speed-breaker thump
                val tLeft = thudSamplesLeft
                if (tLeft > 0) {
                    thudSamplesLeft = tLeft - 1
                    val total = (SAMPLE_RATE * 0.14f).toInt()
                    val progress = 1.0 - (tLeft.toDouble() / total)
                    val freq = 85.0 - progress * 42.0
                    sfxPhase += TWO_PI * freq / SAMPLE_RATE
                    mix += sin(sfxPhase) * 0.36 * (1.0 - progress)
                }

                // Crisp mechanical turn-indicator relay tick
                val indLeft = indicatorTickSamplesLeft
                if (indLeft > 0) {
                    indicatorTickSamplesLeft = indLeft - 1
                    val total = (SAMPLE_RATE * 0.025f).toInt()
                    val progress = 1.0 - (indLeft.toDouble() / total)
                    sfxPhase += TWO_PI * 1650.0 / SAMPLE_RATE
                    mix += sin(sfxPhase) * 0.14 * (1.0 - progress)
                }

                val clamped = (mix * 32767.0).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[i] = clamped.toShort()
            }

            try {
                val written = track.write(buffer, 0, CHUNK_SAMPLES)
                if (written < 0) break
            } catch (_: Exception) {
                break
            }
        }

        releaseTrack()
    }

    private fun releaseTrack() {
        val t = audioTrack
        audioTrack = null
        if (t != null) {
            try {
                if (t.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    t.stop()
                }
                t.release()
            } catch (_: Exception) {
                // Ignore cleanup error if already released
            }
        }
    }
}

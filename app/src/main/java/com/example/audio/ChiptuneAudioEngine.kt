package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.ElementType
import com.example.model.WeaponStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class ChiptuneTrack {
    TITLE,
    OVERWORLD,
    BATTLE,
    BOSS,
    BOSS_PHASE2,
    VICTORY
}

enum class SfxType {
    CURSOR,
    HIT,
    SWORD_SLASH,
    HEAVY_SLAM,
    DUAL_STRIKE,
    RANGED_SHOT,
    CRIT,
    MAGIC,
    FIRE,
    ICE,
    LIGHTNING,
    WIND,
    EARTH,
    HOLY,
    DARK,
    HEAL,
    BUFF,
    LIMIT_BREAK,
    SUMMON_ROAR,
    BOSS_ROAR,
    LEVEL_UP,
    FORGE,
    QUEST_COMPLETE
}

/**
 * Multi-Voice Symphonic PCM Synthesizer (Strings + Brass + Crystal Harp + Timpani/Snare Percussion)
 * running natively on Android AudioTrack at 22.05 kHz.
 * Produces rich orchestral fantasy loops and bespoke weapon/magic/summon/limit SFX with zero external files.
 */
class ChiptuneAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    var isMuted: Boolean = false
        private set

    @Volatile
    var currentTrack: ChiptuneTrack = ChiptuneTrack.TITLE
        private set

    @Volatile
    private var isPausedByLifecycle: Boolean = false

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            stopMusicInternal()
        } else if (!isPausedByLifecycle) {
            startLoop(currentTrack)
        }
    }

    fun onLifecyclePause() {
        isPausedByLifecycle = true
        stopMusicInternal()
    }

    fun onLifecycleResume() {
        isPausedByLifecycle = false
        if (!isMuted) {
            startLoop(currentTrack)
        }
    }

    fun playTrack(track: ChiptuneTrack) {
        if (currentTrack == track && musicJob?.isActive == true) return
        currentTrack = track
        if (!isMuted && !isPausedByLifecycle) {
            startLoop(track)
        }
    }

    fun playElementSfx(element: ElementType) {
        val sfx = when (element) {
            ElementType.FIRE -> SfxType.FIRE
            ElementType.ICE -> SfxType.ICE
            ElementType.LIGHTNING -> SfxType.LIGHTNING
            ElementType.WIND -> SfxType.WIND
            ElementType.EARTH -> SfxType.EARTH
            ElementType.HOLY -> SfxType.HOLY
            ElementType.DARK, ElementType.ASTRAL -> SfxType.DARK
            ElementType.NONE -> SfxType.SWORD_SLASH
        }
        playSfx(sfx)
    }

    fun playWeaponSfx(style: WeaponStyle, isCrit: Boolean = false) {
        val base = when (style) {
            WeaponStyle.SWORD -> SfxType.SWORD_SLASH
            WeaponStyle.HEAVY -> SfxType.HEAVY_SLAM
            WeaponStyle.DUAL -> SfxType.DUAL_STRIKE
            WeaponStyle.RANGED -> SfxType.RANGED_SHOT
            WeaponStyle.STAFF -> SfxType.MAGIC
        }
        playSfx(base)
        if (isCrit) {
            scope.launch {
                delay(75L)
                playSfx(SfxType.CRIT)
            }
        }
    }

    fun playSfx(sfx: SfxType) {
        if (isMuted || isPausedByLifecycle) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationMs = when (sfx) {
                    SfxType.CURSOR -> 45
                    SfxType.SWORD_SLASH, SfxType.HIT -> 160
                    SfxType.DUAL_STRIKE -> 240
                    SfxType.HEAVY_SLAM -> 300
                    SfxType.RANGED_SHOT -> 200
                    SfxType.CRIT -> 280
                    SfxType.FIRE -> 380
                    SfxType.ICE -> 360
                    SfxType.LIGHTNING -> 340
                    SfxType.WIND -> 340
                    SfxType.EARTH -> 400
                    SfxType.HOLY -> 420
                    SfxType.DARK -> 400
                    SfxType.HEAL, SfxType.BUFF -> 340
                    SfxType.MAGIC -> 280
                    SfxType.LIMIT_BREAK -> 620
                    SfxType.SUMMON_ROAR -> 720
                    SfxType.BOSS_ROAR -> 580
                    SfxType.LEVEL_UP, SfxType.QUEST_COMPLETE -> 520
                    SfxType.FORGE -> 340
                }
                val totalSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(totalSamples)
                val rng = Random(sfx.ordinal * 131 + 17)

                for (i in 0 until totalSamples) {
                    val u = i.toDouble() / totalSamples.toDouble()
                    val t = i.toDouble() / sampleRate
                    val sample: Double = when (sfx) {
                        SfxType.CURSOR -> {
                            chime(1046.5, t) * exp(-u * 6.0) * 0.28
                        }
                        SfxType.HIT, SfxType.SWORD_SLASH -> {
                            val whoosh = (rng.nextDouble() * 2.0 - 1.0) * exp(-u * 8.0) * 0.45
                            val metallic = chime(980.0 - 420.0 * u, t) * exp(-u * 7.0) * 0.35
                            whoosh + metallic
                        }
                        SfxType.HEAVY_SLAM -> {
                            val thump = sin(2.0 * PI * (150.0 * exp(-u * 3.0) + 42.0) * t) * exp(-u * 4.0) * 0.65
                            val crunch = (rng.nextDouble() * 2.0 - 1.0) * exp(-u * 9.0) * 0.45
                            thump + crunch
                        }
                        SfxType.DUAL_STRIKE -> {
                            val hit2 = if (u > 0.48) (u - 0.48) / 0.52 else u / 0.48
                            val slash = (rng.nextDouble() * 2.0 - 1.0) * exp(-hit2 * 7.5) * 0.38
                            val edge = brass(820.0 - 240.0 * hit2, t) * exp(-hit2 * 6.0) * 0.30
                            slash + edge
                        }
                        SfxType.RANGED_SHOT -> {
                            val freq = 1420.0 - 950.0 * u
                            strings(freq, t) * exp(-u * 5.0) * 0.36
                        }
                        SfxType.CRIT -> {
                            val pingA = chime(1174.66, t) * exp(-u * 4.5) * 0.45
                            val pingB = chime(1760.0, t) * exp(-((u - 0.15).coerceAtLeast(0.0)) * 5.0) * 0.40
                            val impact = sin(2.0 * PI * (180.0 * exp(-u * 4.0) + 55.0) * t) * exp(-u * 6.0) * 0.45
                            pingA + pingB + impact
                        }
                        SfxType.FIRE -> {
                            val roarNoise = (rng.nextDouble() * 2.0 - 1.0) * sin(PI * u) * 0.55
                            val subFlame = brass(110.0 + 90.0 * sin(u * PI), t) * exp(-u * 3.0) * 0.35
                            roarNoise + subFlame
                        }
                        SfxType.ICE -> {
                            val crystal1 = chime(1567.98, t) * exp(-u * 4.0) * 0.32
                            val crystal2 = chime(2093.0, t) * exp(-((u - 0.2).coerceAtLeast(0.0)) * 4.5) * 0.32
                            val shatter = (rng.nextDouble() * 2.0 - 1.0) * exp(-((u - 0.45).coerceAtLeast(0.0)) * 9.0) * 0.30
                            crystal1 + crystal2 + shatter
                        }
                        SfxType.LIGHTNING -> {
                            val crackle = (rng.nextDouble() * 2.0 - 1.0) * exp(-u * 4.2) * 0.55
                            val zap = brass(1320.0 * exp(-u * 2.2) + 180.0, t) * exp(-u * 3.5) * 0.42
                            crackle + zap
                        }
                        SfxType.WIND -> {
                            val gale = (rng.nextDouble() * 2.0 - 1.0) * sin(PI * u) * 0.42
                            val whistle = strings(440.0 + 520.0 * sin(PI * u), t) * exp(-u * 2.5) * 0.34
                            gale + whistle
                        }
                        SfxType.EARTH -> {
                            val rumble = sin(2.0 * PI * (95.0 - 45.0 * u) * t) * exp(-u * 2.2) * 0.65
                            val crumble = (rng.nextDouble() * 2.0 - 1.0) * (1.0 - u) * 0.38
                            rumble + crumble
                        }
                        SfxType.HOLY -> {
                            val chord = chime(523.25, t) * 0.25 + chime(659.25, t) * 0.22 + chime(783.99, t) * 0.22 + chime(1046.5, t) * 0.24
                            chord * sin(PI * u).coerceAtLeast(0.15) * exp(-u * 1.8)
                        }
                        SfxType.DARK -> {
                            val voidSweep = brass(260.0 - 190.0 * u, t) * exp(-u * 2.2) * 0.45
                            val hiss = (rng.nextDouble() * 2.0 - 1.0) * sin(PI * u) * 0.30
                            voidSweep + hiss
                        }
                        SfxType.HEAL, SfxType.BUFF -> {
                            val step = (u * 4.0).toInt().coerceIn(0, 3)
                            val notes = if (sfx == SfxType.HEAL) doubleArrayOf(523.25, 659.25, 783.99, 1046.5) else doubleArrayOf(440.0, 554.37, 659.25, 880.0)
                            chime(notes[step], t) * exp(-((u * 4.0) % 1.0) * 3.0) * 0.42
                        }
                        SfxType.MAGIC -> {
                            val note = 523.25 + u * 660.0
                            (chime(note, t) + strings(note * 0.5, t) * 0.5) * exp(-u * 3.0) * 0.36
                        }
                        SfxType.LIMIT_BREAK -> {
                            val fanfare = brass(440.0 + u * 440.0, t) * 0.36 + strings(659.25, t) * 0.28 + chime(1318.5, t) * 0.25
                            val impact = if (u > 0.55) sin(2.0 * PI * 90.0 * t) * exp(-(u - 0.55) * 6.0) * 0.5 else 0.0
                            (fanfare * (1.0 - 0.35 * u)) + impact
                        }
                        SfxType.SUMMON_ROAR -> {
                            val swell = strings(130.81 + u * 130.0, t) * 0.35 + brass(196.0 + u * 196.0, t) * 0.35
                            val roar = (rng.nextDouble() * 2.0 - 1.0) * sin(PI * u) * 0.35 + chime(1046.5, t) * exp(-((u - 0.5).coerceAtLeast(0.0)) * 4.0) * 0.3
                            (swell + roar) * 0.85
                        }
                        SfxType.BOSS_ROAR -> {
                            val bass = brass(92.5 * exp(-u * 0.7) + 45.0, t) * 0.55
                            val choir = strings(233.08, t) * 0.28 + (rng.nextDouble() * 2.0 - 1.0) * sin(PI * u) * 0.28
                            (bass + choir) * exp(-u * 1.4)
                        }
                        SfxType.FORGE -> {
                            val anvil = chime(880.0, t) * exp(-u * 4.5) * 0.45 + chime(1318.5, t) * exp(-u * 6.0) * 0.35
                            anvil + (rng.nextDouble() * 2.0 - 1.0) * exp(-u * 12.0) * 0.30
                        }
                        SfxType.LEVEL_UP, SfxType.QUEST_COMPLETE -> {
                            val arp = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
                            val idx = (u * 4.0).toInt().coerceIn(0, 3)
                            (brass(arp[idx], t) * 0.32 + chime(arp[idx] * 2.0, t) * 0.25) * exp(-u * 1.5)
                        }
                    }
                    buffer[i] = (sample.coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(buffer.size * 2)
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                delay(durationMs + 45L)
                track.stop()
                track.release()
            }
        }
    }

    private fun startLoop(track: ChiptuneTrack) {
        stopMusicInternal()
        musicJob = scope.launch {
            val sampleRate = 22050
            val pattern = buildOrchestralPattern(track)
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(8192)

            val player = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            audioTrack = player
            runCatching { player.play() }

            var stepIndex = 0
            val rng = Random(77)
            while (isActive && !isMuted && !isPausedByLifecycle) {
                val step = pattern[stepIndex % pattern.size]
                val samples = (sampleRate * step.durationMs) / 1000
                val pcm = ShortArray(samples)
                for (i in 0 until samples) {
                    val u = i.toDouble() / samples.toDouble()
                    val t = i.toDouble() / sampleRate

                    // Smooth ADSR envelope for sustained string/brass feel
                    val attack = (u / 0.14).coerceIn(0.0, 1.0)
                    val release = ((1.0 - u) / 0.18).coerceIn(0.0, 1.0)
                    val env = attack * release

                    val lead = if (step.leadHz > 0.0) {
                        when (step.voice) {
                            Voice.STRINGS -> strings(step.leadHz, t) * 0.15 * env
                            Voice.BRASS -> brass(step.leadHz, t) * 0.14 * env
                            Voice.CHIME -> chime(step.leadHz, t) * exp(-u * 3.5) * 0.18
                        }
                    } else 0.0

                    val harmony = if (step.harmonyHz > 0.0) {
                        strings(step.harmonyHz, t) * 0.09 * env
                    } else 0.0

                    val bass = if (step.bassHz > 0.0) {
                        bassTone(step.bassHz, t) * 0.16 * (1.0 - u * 0.25)
                    } else 0.0

                    val arp = if (step.arpHz > 0.0) {
                        chime(step.arpHz, t) * exp(-u * 4.0) * 0.08
                    } else 0.0

                    val drum = when (step.drum) {
                        DrumHit.TIMPANI -> sin(2.0 * PI * (110.0 * exp(-u * 6.0) + 46.0) * t) * exp(-u * 7.5) * 0.24
                        DrumHit.SNARE -> (rng.nextDouble() * 2.0 - 1.0) * exp(-u * 14.0) * 0.13
                        DrumHit.NONE -> 0.0
                    }

                    val mixed = (lead + harmony + bass + arp + drum).coerceIn(-0.92, 0.92)
                    pcm[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                }
                val written = runCatching { player.write(pcm, 0, pcm.size) }.getOrDefault(-1)
                if (written < 0) break
                stepIndex++
            }
            runCatching {
                player.pause()
                player.flush()
                player.release()
            }
        }
    }

    private fun stopMusicInternal() {
        musicJob?.cancel()
        musicJob = null
        val old = audioTrack
        audioTrack = null
        runCatching {
            old?.pause()
            old?.flush()
            old?.release()
        }
    }

    fun release() {
        stopMusicInternal()
    }

    // Warm dual-detuned symphonic ensemble strings with slow vibrato
    private fun strings(hz: Double, t: Double): Double {
        val vib = 1.0 + 0.004 * sin(2.0 * PI * 5.2 * t)
        val f1 = 2.0 * PI * hz * vib * t
        val f2 = 2.0 * PI * (hz * 1.003) * t
        val v1 = sin(f1) * 0.60 + sin(f1 * 2.0) * 0.25 + sin(f1 * 3.0) * 0.12
        val v2 = sin(f2) * 0.55 + sin(f2 * 2.0) * 0.20
        return (v1 + v2) * 0.55
    }

    // Rich orchestral French horn / brass blend
    private fun brass(hz: Double, t: Double): Double {
        val p = 2.0 * PI * hz * t
        return sin(p) * 0.50 + sin(p * 2.0) * 0.30 + sin(p * 3.0) * 0.16 + sin(p * 4.0) * 0.08
    }

    // Deep contrabass / cello foundation
    private fun bassTone(hz: Double, t: Double): Double {
        val p = 2.0 * PI * hz * t
        return sin(p) * 0.72 + sin(p * 2.0) * 0.22 + sin(p * 0.5) * 0.18
    }

    // Crystal celesta / harp harmonic bell
    private fun chime(hz: Double, t: Double): Double {
        val p = 2.0 * PI * hz * t
        return sin(p + 0.35 * sin(p * 2.0)) * 0.75 + sin(p * 3.0) * 0.20
    }

    private enum class Voice { STRINGS, BRASS, CHIME }
    private enum class DrumHit { NONE, TIMPANI, SNARE }

    private data class OrchestralStep(
        val leadHz: Double,
        val harmonyHz: Double,
        val bassHz: Double,
        val arpHz: Double,
        val durationMs: Int,
        val voice: Voice = Voice.STRINGS,
        val drum: DrumHit = DrumHit.NONE
    )

    private fun buildOrchestralPattern(track: ChiptuneTrack): List<OrchestralStep> = when (track) {
        // Crystal Harp Prelude over sweeping sustained Strings
        ChiptuneTrack.TITLE -> {
            val cArp = listOf(261.63, 329.63, 392.0, 523.25, 659.25, 783.99, 659.25, 523.25)
            val aArp = listOf(220.0, 261.63, 329.63, 440.0, 523.25, 659.25, 523.25, 440.0)
            val fArp = listOf(174.61, 220.0, 261.63, 349.23, 440.0, 523.25, 440.0, 349.23)
            val gArp = listOf(196.0, 246.94, 293.66, 392.0, 493.88, 587.33, 493.88, 392.0)
            cArp.mapIndexed { idx, hz -> OrchestralStep(hz, 329.63, 130.81, hz * 2, 185, Voice.CHIME, if (idx == 0) DrumHit.TIMPANI else DrumHit.NONE) } +
                aArp.mapIndexed { idx, hz -> OrchestralStep(hz, 261.63, 110.0, hz * 2, 185, Voice.CHIME, if (idx == 0) DrumHit.TIMPANI else DrumHit.NONE) } +
                fArp.mapIndexed { idx, hz -> OrchestralStep(hz, 220.0, 87.31, hz * 2, 185, Voice.STRINGS, if (idx == 0) DrumHit.TIMPANI else DrumHit.NONE) } +
                gArp.mapIndexed { idx, hz -> OrchestralStep(hz, 246.94, 98.0, hz * 2, 185, Voice.STRINGS, if (idx == 0) DrumHit.TIMPANI else DrumHit.NONE) }
        }
        // Symphonic Overworld Adventure March (Strings + Brass Horn + Timpani)
        ChiptuneTrack.OVERWORLD -> listOf(
            OrchestralStep(392.0, 261.63, 130.81, 523.25, 220, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 329.63, 130.81, 659.25, 220, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(587.33, 392.0, 196.0, 783.99, 220, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(659.25, 392.0, 196.0, 523.25, 440, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(587.33, 349.23, 174.61, 440.0, 220, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 349.23, 174.61, 523.25, 220, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(440.0, 261.63, 130.81, 329.63, 220, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(392.0, 246.94, 98.0, 392.0, 440, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(329.63, 220.0, 110.0, 440.0, 220, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(392.0, 261.63, 110.0, 523.25, 220, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(440.0, 261.63, 174.61, 523.25, 220, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(523.25, 349.23, 174.61, 659.25, 440, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(493.88, 293.66, 196.0, 587.33, 220, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(440.0, 246.94, 196.0, 493.88, 220, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(392.0, 261.63, 130.81, 523.25, 440, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(0.0, 196.0, 130.81, 392.0, 220, Voice.CHIME, DrumHit.NONE)
        )
        // Energetic JRPG Symphonic Battle Theme
        ChiptuneTrack.BATTLE -> listOf(
            OrchestralStep(440.0, 220.0, 110.0, 329.63, 145, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(493.88, 261.63, 110.0, 329.63, 145, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(523.25, 329.63, 164.81, 440.0, 145, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(659.25, 329.63, 110.0, 440.0, 145, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(587.33, 293.66, 146.83, 392.0, 145, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 261.63, 146.83, 349.23, 145, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(493.88, 246.94, 123.47, 329.63, 145, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(440.0, 220.0, 123.47, 293.66, 145, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(392.0, 196.0, 98.0, 293.66, 145, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(440.0, 246.94, 98.0, 329.63, 145, Voice.BRASS, DrumHit.NONE),
            OrchestralStep(493.88, 293.66, 146.83, 392.0, 145, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(587.33, 349.23, 146.83, 440.0, 145, Voice.BRASS, DrumHit.NONE),
            OrchestralStep(659.25, 329.63, 164.81, 523.25, 290, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(783.99, 392.0, 164.81, 587.33, 290, Voice.STRINGS, DrumHit.SNARE)
        )
        // Dramatic Minor-Key Orchestral Boss Confrontation
        ChiptuneTrack.BOSS -> listOf(
            OrchestralStep(329.63, 196.0, 82.41, 246.94, 130, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(349.23, 220.0, 82.41, 261.63, 130, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(392.0, 246.94, 98.0, 293.66, 130, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 329.63, 82.41, 392.0, 130, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(493.88, 293.66, 110.0, 349.23, 130, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(440.0, 261.63, 110.0, 329.63, 130, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(392.0, 220.0, 92.5, 293.66, 130, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(349.23, 196.0, 92.5, 246.94, 130, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(329.63, 164.81, 82.41, 493.88, 260, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(659.25, 329.63, 82.41, 523.25, 260, Voice.STRINGS, DrumHit.SNARE)
        )
        // High-Octave Phase-2 Enraged Boss Theme (Urgent double-time overdrive!)
        ChiptuneTrack.BOSS_PHASE2 -> listOf(
            OrchestralStep(659.25, 329.63, 82.41, 987.77, 105, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(698.46, 349.23, 82.41, 1046.5, 105, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(783.99, 392.0, 98.0, 1174.66, 105, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(880.0, 440.0, 98.0, 1318.5, 105, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(783.99, 392.0, 110.0, 1046.5, 105, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(698.46, 349.23, 110.0, 987.77, 105, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(659.25, 329.63, 92.5, 880.0, 105, Voice.STRINGS, DrumHit.TIMPANI),
            OrchestralStep(587.33, 293.66, 92.5, 783.99, 105, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(523.25, 261.63, 82.41, 1046.5, 210, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(987.77, 493.88, 82.41, 1318.5, 210, Voice.CHIME, DrumHit.SNARE)
        )
        // Triumphant Brass & String Victory Fanfare
        ChiptuneTrack.VICTORY -> listOf(
            OrchestralStep(523.25, 261.63, 130.81, 523.25, 135, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 261.63, 130.81, 659.25, 135, Voice.BRASS, DrumHit.SNARE),
            OrchestralStep(523.25, 261.63, 130.81, 783.99, 135, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(523.25, 329.63, 130.81, 1046.5, 340, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(415.30, 261.63, 103.83, 830.61, 270, Voice.STRINGS, DrumHit.NONE),
            OrchestralStep(466.16, 293.66, 116.54, 932.33, 270, Voice.STRINGS, DrumHit.SNARE),
            OrchestralStep(523.25, 392.0, 130.81, 1046.5, 185, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(466.16, 329.63, 116.54, 932.33, 135, Voice.BRASS, DrumHit.NONE),
            OrchestralStep(523.25, 392.0, 130.81, 1046.5, 540, Voice.BRASS, DrumHit.TIMPANI),
            OrchestralStep(0.0, 261.63, 130.81, 783.99, 420, Voice.CHIME, DrumHit.NONE)
        )
    }
}

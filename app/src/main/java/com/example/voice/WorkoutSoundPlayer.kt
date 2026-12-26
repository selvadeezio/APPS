package com.example.voice

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight, zero-permission on-device sound chime engine for workout timers,
 * rest intervals, stopwatch laps, and completion alerts.
 */
class WorkoutSoundPlayer {

    private var toneGenerator: ToneGenerator? = createGenerator()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sequenceJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    private fun createGenerator(): ToneGenerator? {
        return try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (_: Throwable) {
            null
        }
    }

    private fun playTone(tone: Int, durationMs: Int) {
        if (!soundEnabled) return
        val gen = toneGenerator ?: createGenerator().also { toneGenerator = it } ?: return
        try {
            gen.startTone(tone, durationMs)
        } catch (_: Throwable) {
            // Safely ignore audio failures on restricted devices/emulators
        }
    }

    fun playCountdownTick() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 110)
    }

    fun playLap() {
        playTone(ToneGenerator.TONE_PROP_ACK, 70)
    }

    fun playSetComplete() {
        if (!soundEnabled) return
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            playTone(ToneGenerator.TONE_PROP_BEEP2, 140)
            delay(170L)
            playTone(ToneGenerator.TONE_PROP_BEEP2, 180)
        }
    }

    fun playRestComplete() {
        if (!soundEnabled) return
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            playTone(ToneGenerator.TONE_SUP_PIP, 130)
            delay(150L)
            playTone(ToneGenerator.TONE_PROP_PROMPT, 260)
        }
    }

    fun playWorkoutComplete() {
        if (!soundEnabled) return
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            playTone(ToneGenerator.TONE_PROP_BEEP, 120)
            delay(145L)
            playTone(ToneGenerator.TONE_PROP_BEEP2, 140)
            delay(165L)
            playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 360)
        }
    }

    fun release() {
        sequenceJob?.cancel()
        scope.cancel()
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        }
        toneGenerator = null
    }
}

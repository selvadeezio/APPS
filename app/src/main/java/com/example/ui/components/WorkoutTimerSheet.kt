package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime
import java.util.Locale

enum class TimerToolMode(val label: String) {
    COUNTDOWN("Set Timer"),
    STOPWATCH("Stopwatch")
}

enum class IntervalPhase(val label: String) {
    READY("READY"),
    WORK("WORK"),
    REST("REST"),
    COMPLETE("DONE")
}

data class StopwatchLap(
    val number: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class WorkoutTimerState(
    val mode: TimerToolMode = TimerToolMode.COUNTDOWN,
    // Countdown config
    val workSeconds: Int = 45,
    val restSeconds: Int = 30,
    val totalRounds: Int = 4,
    // Countdown live state
    val phase: IntervalPhase = IntervalPhase.READY,
    val currentRound: Int = 1,
    val remainingSeconds: Int = 45,
    val isRunning: Boolean = false,
    // Stopwatch live state
    val stopwatchMillis: Long = 0L,
    val isStopwatchRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList(),
    // Feedback settings
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    val activePhaseTotalSeconds: Int
        get() = when (phase) {
            IntervalPhase.REST -> restSeconds.coerceAtLeast(1)
            else -> workSeconds.coerceAtLeast(1)
        }

    val countdownProgress: Float
        get() = when (phase) {
            IntervalPhase.READY -> 1f
            IntervalPhase.COMPLETE -> 0f
            else -> (remainingSeconds.toFloat() / activePhaseTotalSeconds.toFloat()).coerceIn(0f, 1f)
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutTimerSheet(
    state: WorkoutTimerState,
    onDismiss: () -> Unit,
    onSelectMode: (TimerToolMode) -> Unit,
    onUpdateWorkSeconds: (Int) -> Unit,
    onUpdateRestSeconds: (Int) -> Unit,
    onUpdateRounds: (Int) -> Unit,
    onStartPauseCountdown: () -> Unit,
    onResetCountdown: () -> Unit,
    onSkipPhase: () -> Unit,
    onStartPauseStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onRecordLap: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ObsidianInk,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = VoltLime)
                    Text("Set Timer & Stopwatch", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("timer_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = if (state.soundEnabled) "Mute completion chimes" else "Enable completion chimes",
                            tint = if (state.soundEnabled) VoltLime else Color.Gray
                        )
                    }
                    IconButton(
                        onClick = onToggleHaptics,
                        modifier = Modifier.testTag("timer_haptic_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = if (state.hapticsEnabled) "Disable vibration" else "Enable vibration",
                            tint = if (state.hapticsEnabled) SkyHydrate else Color.Gray
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close timer", tint = Color.White)
                    }
                }
            }

            // Segmented mode toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CharcoalSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TimerToolMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) VoltLime else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectMode(mode) }
                                .testTag("timer_mode_${mode.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) ObsidianInk else Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(targetState = state.mode, label = "timer_tool_mode") { mode ->
                if (mode == TimerToolMode.COUNTDOWN) {
                    CountdownPanel(
                        state = state,
                        onUpdateWorkSeconds = onUpdateWorkSeconds,
                        onUpdateRestSeconds = onUpdateRestSeconds,
                        onUpdateRounds = onUpdateRounds,
                        onStartPause = {
                            if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onStartPauseCountdown()
                        },
                        onReset = onResetCountdown,
                        onSkipPhase = {
                            if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSkipPhase()
                        }
                    )
                } else {
                    StopwatchPanel(
                        state = state,
                        onStartPause = {
                            if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onStartPauseStopwatch()
                        },
                        onReset = onResetStopwatch,
                        onRecordLap = {
                            if (state.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRecordLap()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownPanel(
    state: WorkoutTimerState,
    onUpdateWorkSeconds: (Int) -> Unit,
    onUpdateRestSeconds: (Int) -> Unit,
    onUpdateRounds: (Int) -> Unit,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onSkipPhase: () -> Unit
) {
    val ringColor = when (state.phase) {
        IntervalPhase.WORK -> VoltLime
        IntervalPhase.REST -> SkyHydrate
        IntervalPhase.COMPLETE -> EmeraldAction
        IntervalPhase.READY -> VoltLime.copy(alpha = 0.75f)
    }

    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val formattedClock = String.format(Locale.US, "%02d:%02d", mins, secs)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Circular countdown gauge
        Box(modifier = Modifier.size(214.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                drawArc(
                    color = CharcoalElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * state.countdownProgress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ringColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (state.phase == IntervalPhase.COMPLETE) {
                            "ALL SETS DONE"
                        } else {
                            "${state.phase.label} • SET ${state.currentRound}/${state.totalRounds}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ringColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formattedClock,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    modifier = Modifier.testTag("countdown_clock_text")
                )
                Text(
                    text = when {
                        state.phase == IntervalPhase.COMPLETE -> "Completion chime played"
                        state.isRunning && state.phase == IntervalPhase.WORK -> "Stay strong"
                        state.isRunning && state.phase == IntervalPhase.REST -> "Recover & breathe"
                        state.phase == IntervalPhase.READY -> "Tap Start to begin"
                        else -> "Paused"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        // Primary controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = CharcoalElevated) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("countdown_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset countdown", tint = Color.White)
                }
            }

            Button(
                onClick = onStartPause,
                colors = ButtonDefaults.buttonColors(containerColor = ringColor, contentColor = ObsidianInk),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("countdown_start_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        state.isRunning -> "Pause"
                        state.phase == IntervalPhase.COMPLETE -> "Restart"
                        state.phase == IntervalPhase.READY -> "Start"
                        else -> "Resume"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Surface(shape = CircleShape, color = CharcoalElevated) {
                IconButton(
                    onClick = onSkipPhase,
                    enabled = state.phase != IntervalPhase.READY && state.phase != IntervalPhase.COMPLETE,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("countdown_skip_button")
                ) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = "Skip to next phase",
                        tint = if (state.phase != IntervalPhase.READY && state.phase != IntervalPhase.COMPLETE) {
                            VoltLime
                        } else Color.Gray
                    )
                }
            }
        }

        // Quick Work Presets
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Work Presets", style = MaterialTheme.typography.labelSmall, color = VoltLime)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(30, 45, 60, 90, 120)) { sec ->
                    val label = if (sec >= 60 && sec % 60 == 0) "${sec / 60}m" else "${sec}s"
                    FilterChip(
                        selected = state.workSeconds == sec,
                        onClick = { onUpdateWorkSeconds(sec) },
                        label = { Text(label) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    )
                }
            }
        }

        // Fine-tune steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DurationStepperCard(
                label = "Work",
                valueText = formatCompactDuration(state.workSeconds),
                accent = VoltLime,
                onMinus = { onUpdateWorkSeconds((state.workSeconds - 5).coerceAtLeast(10)) },
                onPlus = { onUpdateWorkSeconds((state.workSeconds + 5).coerceAtMost(600)) },
                modifier = Modifier.weight(1f)
            )
            DurationStepperCard(
                label = "Rest",
                valueText = formatCompactDuration(state.restSeconds),
                accent = SkyHydrate,
                onMinus = { onUpdateRestSeconds((state.restSeconds - 5).coerceAtLeast(0)) },
                onPlus = { onUpdateRestSeconds((state.restSeconds + 5).coerceAtMost(300)) },
                modifier = Modifier.weight(1f)
            )
            DurationStepperCard(
                label = "Sets",
                valueText = "${state.totalRounds}",
                accent = CoralBurn,
                onMinus = { onUpdateRounds((state.totalRounds - 1).coerceAtLeast(1)) },
                onPlus = { onUpdateRounds((state.totalRounds + 1).coerceAtMost(12)) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DurationStepperCard(
    label: String,
    valueText: String,
    accent: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, CharcoalElevated)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                ),
                color = Color.White
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onMinus) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onPlus) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = accent, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StopwatchPanel(
    state: WorkoutTimerState,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onRecordLap: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.size(214.dp), contentAlignment = Alignment.Center) {
            val sweep = ((state.stopwatchMillis % 60_000L).toFloat() / 60_000f) * 360f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                drawArc(
                    color = CharcoalElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (state.isStopwatchRunning) EmeraldAction else SkyHydrate,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (state.isStopwatchRunning) "RUNNING" else "STOPWATCH",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (state.isStopwatchRunning) VoltLime else SkyHydrate
                )
                Text(
                    text = formatStopwatchMillis(state.stopwatchMillis),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    modifier = Modifier.testTag("stopwatch_clock_text")
                )
                Text(
                    text = "${state.laps.size} lap${if (state.laps.size == 1) "" else "s"} recorded",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }

        // Stopwatch Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = CharcoalElevated) {
                IconButton(
                    onClick = onReset,
                    enabled = state.stopwatchMillis > 0L || state.laps.isNotEmpty(),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("stopwatch_reset_button")
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = "Reset stopwatch",
                        tint = if (state.stopwatchMillis > 0L) Color.White else Color.Gray
                    )
                }
            }

            Button(
                onClick = onStartPause,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isStopwatchRunning) CoralBurn else VoltLime,
                    contentColor = if (state.isStopwatchRunning) Color.White else ObsidianInk
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("stopwatch_start_pause_button")
            ) {
                Icon(
                    imageVector = if (state.isStopwatchRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isStopwatchRunning) "Pause" else if (state.stopwatchMillis > 0L) "Resume" else "Start",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            OutlinedButton(
                onClick = onRecordLap,
                enabled = state.isStopwatchRunning || state.stopwatchMillis > 0L,
                border = BorderStroke(1.dp, VoltLime.copy(alpha = if (state.stopwatchMillis > 0L) 0.7f else 0.25f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = VoltLime),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("stopwatch_lap_button")
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lap")
            }
        }

        // Lap Splits List
        if (state.laps.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CharcoalSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("LAP", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                        Text("SPLIT", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                        Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f))
                    }
                    state.laps.reversed().take(8).forEach { lap ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "#${lap.number}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = VoltLime
                            )
                            Text(
                                text = "+${formatStopwatchMillis(lap.splitMillis)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = Color.White
                            )
                            Text(
                                text = formatStopwatchMillis(lap.totalMillis),
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatCompactDuration(seconds: Int): String {
    return if (seconds >= 60 && seconds % 60 == 0) {
        "${seconds / 60}m"
    } else if (seconds >= 60) {
        "${seconds / 60}:${String.format(Locale.US, "%02d", seconds % 60)}"
    } else {
        "${seconds}s"
    }
}

fun formatStopwatchMillis(millis: Long): String {
    val totalHundredths = (millis / 10L).coerceAtLeast(0L)
    val hundredths = totalHundredths % 100L
    val totalSeconds = totalHundredths / 100L
    val seconds = totalSeconds % 60L
    val minutes = totalSeconds / 60L
    return String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
}

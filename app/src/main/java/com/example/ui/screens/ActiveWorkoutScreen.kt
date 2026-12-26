package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkoutPlayerState
import com.example.ui.components.ExerciseAnimationCanvas
import com.example.ui.components.VoiceWaveIndicator
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.MidnightCanvas
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime

@Composable
fun ActiveWorkoutScreen(
    playerState: WorkoutPlayerState,
    voiceEnabled: Boolean,
    isSpeaking: Boolean,
    lastVoiceCue: String,
    hapticsEnabled: Boolean,
    onToggleVoiceMute: () -> Unit,
    onReplayVoiceCue: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleAnimationPause: () -> Unit,
    onCycleAnimationSpeed: () -> Unit,
    onCompleteSet: () -> Unit,
    onAddRestSeconds: (Int) -> Unit,
    onPreviousExercise: () -> Unit,
    onJumpToExercise: (Int) -> Unit,
    onOpenTimer: () -> Unit,
    onExit: (logPartial: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (playerState.isFinished) onExit(false) else showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Finish workout early?") },
            text = {
                Text(
                    if (playerState.completedSetsCount > 0)
                        "Save your progress (${playerState.caloriesBurnedSoFar} kcal burned so far) to update today's calorie target?"
                    else "Leave this session without saving?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    showExitConfirm = false
                    onExit(true)
                }) {
                    Text(if (playerState.completedSetsCount > 0) "Save & Exit" else "Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Keep Going") }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MidnightCanvas,
        contentColor = Color.White
    ) {
        if (playerState.isFinished) {
            WorkoutCompleteView(
                playerState = playerState,
                onDone = { onExit(false) }
            )
            return@Surface
        }

        val exercise = playerState.currentExercise
        val minutes = playerState.elapsedWorkoutSeconds / 60
        val seconds = playerState.elapsedWorkoutSeconds % 60

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Exit, Workout progress, Voice Coach status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier.testTag("player_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close workout", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = playerState.workout.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${String.format("%02d:%02d", minutes, seconds)} • ${playerState.caloriesBurnedSoFar} kcal burned",
                        style = MaterialTheme.typography.labelSmall,
                        color = VoltLime
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenTimer,
                        modifier = Modifier.testTag("player_open_timer")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Open set timer and stopwatch",
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    IconButton(
                        onClick = onToggleVoiceMute,
                        modifier = Modifier.testTag("player_voice_mute")
                    ) {
                        Icon(
                            imageVector = if (voiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VolumeOff,
                            contentDescription = if (voiceEnabled) "Mute voice guide" else "Enable voice guide",
                            tint = if (voiceEnabled) VoltLime else Color.Gray
                        )
                    }
                }
            }

            // Overall progress bar
            LinearProgressIndicator(
                progress = { playerState.overallProgress },
                color = VoltLime,
                trackColor = CharcoalElevated,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            // Interactive Exercise Jump Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(playerState.workout.exercises) { idx, ex ->
                    val isCurrent = idx == playerState.currentExerciseIndex
                    val isDone = idx < playerState.currentExerciseIndex
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when {
                            isCurrent -> VoltLime
                            isDone -> EmeraldAction.copy(alpha = 0.28f)
                            else -> CharcoalElevated
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onJumpToExercise(idx) }
                            .testTag("player_jump_pill_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(
                                text = "${idx + 1}. ${ex.name.split(" ").first()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    isCurrent -> ObsidianInk
                                    isDone -> VoltLime
                                    else -> Color.White.copy(alpha = 0.72f)
                                }
                            )
                        }
                    }
                }
            }

            // Scrollable middle content so compact heights stay comfortable
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Voice Coach Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, if (isSpeaking) VoltLime.copy(alpha = 0.55f) else CharcoalElevated),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VoiceWaveIndicator(isSpeaking = isSpeaking, tint = VoltLime)
                        Text(
                            text = if (lastVoiceCue.isNotBlank()) lastVoiceCue else exercise.voiceIntro,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onReplayVoiceCue,
                            modifier = Modifier.testTag("player_replay_cue")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = "Replay voice cue", tint = VoltLime, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                AnimatedContent(
                    targetState = playerState.isResting,
                    label = "player_mode"
                ) { resting ->
                    if (resting) {
                        val upcoming = if (playerState.currentSet < exercise.sets) exercise else playerState.nextExercise
                        RestIntervalView(
                            remainingSeconds = playerState.remainingSeconds,
                            totalRestSeconds = playerState.totalRestSeconds,
                            upcomingName = upcoming?.name ?: "Finish",
                            upcomingSubtitle = if (playerState.currentSet < exercise.sets) {
                                "Set ${playerState.currentSet + 1} of ${exercise.sets} • ${exercise.repsOrSeconds}"
                            } else {
                                upcoming?.let { "${it.sets} sets × ${it.repsOrSeconds}" } ?: ""
                            },
                            upcomingAnimType = upcoming?.animationType ?: exercise.animationType,
                            upcomingEquipment = upcoming?.equipment ?: exercise.equipment,
                            onAddRest = { onAddRestSeconds(15) }
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Main GIF-style Animated Exercise Model
                            ExerciseAnimationCanvas(
                                animationType = exercise.animationType,
                                equipment = exercise.equipment,
                                isPlaying = !playerState.isAnimationPaused && !playerState.isPaused,
                                speed = playerState.animationSpeed,
                                tempoLabel = exercise.tempoLabel,
                                onTogglePlay = onToggleAnimationPause,
                                onCycleSpeed = onCycleAnimationSpeed,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            )

                            // Exercise Name & Set Counter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "EXERCISE ${playerState.currentExerciseIndex + 1} OF ${playerState.workout.exercises.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VoltLime
                                    )
                                    Text(
                                        text = exercise.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = "${exercise.equipment.label} • ${exercise.breathingCue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CharcoalElevated
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "SET ${playerState.currentSet}/${exercise.sets}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VoltLime
                                        )
                                        Text(
                                            text = if (exercise.isTimed) "${playerState.remainingSeconds}s" else exercise.repsOrSeconds,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            // Form cue reminder chips
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CharcoalSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Form Tip: ${exercise.formCues.first()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Transport controls footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CharcoalElevated
                ) {
                    IconButton(
                        onClick = onPreviousExercise,
                        enabled = playerState.currentExerciseIndex > 0,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("player_prev_button")
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous exercise",
                            tint = if (playerState.currentExerciseIndex > 0) Color.White else Color.Gray
                        )
                    }
                }

                Surface(shape = CircleShape, color = CharcoalElevated) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("player_pause_button")
                    ) {
                        Icon(
                            imageVector = if (playerState.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (playerState.isPaused) "Resume timer" else "Pause timer",
                            tint = VoltLime
                        )
                    }
                }

                Button(
                    onClick = {
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onCompleteSet()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = ObsidianInk
                    ),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("player_complete_set_button")
                ) {
                    Icon(
                        imageVector = if (playerState.isResting) Icons.Rounded.SkipNext else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (playerState.isResting) "Skip Rest" else "Complete Set",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun RestIntervalView(
    remainingSeconds: Int,
    totalRestSeconds: Int,
    upcomingName: String,
    upcomingSubtitle: String,
    upcomingAnimType: com.example.data.model.AnimationType,
    upcomingEquipment: com.example.data.model.EquipmentType,
    onAddRest: () -> Unit
) {
    val progress = (remainingSeconds.toFloat() / totalRestSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "RECOVERY REST",
            style = MaterialTheme.typography.labelMedium,
            color = VoltLime
        )

        Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                drawArc(
                    color = CharcoalElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = VoltLime,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${remainingSeconds}s",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
                Text(
                    text = "Catch your breath",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        OutlinedButton(
            onClick = onAddRest,
            border = BorderStroke(1.dp, VoltLime.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = VoltLime),
            modifier = Modifier
                .height(48.dp)
                .testTag("rest_add_15s_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add 15s Rest")
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CharcoalSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExerciseAnimationCanvas(
                    animationType = upcomingAnimType,
                    equipment = upcomingEquipment,
                    compact = true,
                    modifier = Modifier.size(72.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("UP NEXT", style = MaterialTheme.typography.labelSmall, color = VoltLime)
                    Text(upcomingName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(upcomingSubtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun WorkoutCompleteView(
    playerState: WorkoutPlayerState,
    onDone: () -> Unit
) {
    val mins = (playerState.elapsedWorkoutSeconds / 60).coerceAtLeast(1)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(VoltLime.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Workout complete",
                tint = VoltLime,
                modifier = Modifier.size(50.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Session Crushed!",
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${playerState.workout.title} completed. Your daily calorie target has been boosted automatically.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.78f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompleteStatTile(Icons.Rounded.LocalFireDepartment, "${playerState.caloriesBurnedSoFar}", "kcal burned", CoralBurn, Modifier.weight(1f))
            CompleteStatTile(Icons.Rounded.CheckCircle, "${playerState.completedSetsCount}", "sets done", VoltLime, Modifier.weight(1f))
            CompleteStatTile(Icons.Rounded.PlayArrow, "${mins}m", "active time", EmeraldAction, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(34.dp))
        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(containerColor = VoltLime, contentColor = ObsidianInk),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("workout_complete_done_button")
        ) {
            Text("Back to Dashboard", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun CompleteStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
        }
    }
}

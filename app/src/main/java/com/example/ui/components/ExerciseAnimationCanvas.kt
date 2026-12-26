package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimationType
import com.example.data.model.EquipmentType
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Looping, GIF-style articulated athletic model visualizer showing crisp biomechanics,
 * active muscle highlight glows, and equipment props at 60fps.
 */
@Composable
fun ExerciseAnimationCanvas(
    animationType: AnimationType,
    equipment: EquipmentType,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    speed: Float = 1.0f,
    tempoLabel: String? = null,
    compact: Boolean = false,
    onTogglePlay: (() -> Unit)? = null,
    onCycleSpeed: (() -> Unit)? = null
) {
    val cycleMs = (2400f / speed.coerceIn(0.4f, 2f)).toInt()
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_loop")
    val animatedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "exercise_phase"
    )
    var pausedPhase by remember { mutableFloatStateOf(0.35f) }
    val phase = if (isPlaying) {
        pausedPhase = animatedPhase
        animatedPhase
    } else {
        pausedPhase
    }

    // Smooth wave 0 -> 1 -> 0 for eccentric/concentric tempo
    val wave = ((1f - cos(phase * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2128), ObsidianInk)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle studio grid & floor reflection
            val gridStep = if (compact) w / 4f else w / 8f
            val gridColor = Color.White.copy(alpha = 0.045f)
            var gx = gridStep
            while (gx < w) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = gridStep
            while (gy < h * 0.85f) {
                drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // Ambient spotlight behind model
            val glowColor = if (wave > 0.6f) CoralBurn.copy(alpha = 0.16f) else VoltLime.copy(alpha = 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = minOf(w, h) * 0.55f
                ),
                center = Offset(w * 0.5f, h * 0.48f),
                radius = minOf(w, h) * 0.55f
            )

            // Studio floor line
            val floorY = h * 0.84f
            drawLine(
                color = VoltLime.copy(alpha = 0.25f),
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = if (compact) 2f else 3f,
                cap = StrokeCap.Round
            )

            // Draw Yoga Mat if applicable
            if (equipment == EquipmentType.MAT || animationType in listOf(
                    AnimationType.PUSH_UP, AnimationType.PLANK,
                    AnimationType.GLUTE_BRIDGE, AnimationType.CRUNCH, AnimationType.STRETCH
                )
            ) {
                drawRoundRect(
                    color = Color(0xFF2E3840),
                    topLeft = Offset(w * 0.14f, floorY - (if (compact) 3f else 6f)),
                    size = Size(w * 0.72f, if (compact) 5f else 9f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }

            // Scale factor for clean articulated mannequin
            val unit = minOf(w, h) * (if (compact) 0.86f else 0.76f)
            val cx = w * 0.5f
            val strokeBase = unit * 0.072f
            val limbColor = Color(0xFFF1F5F0)
            val limbShadow = Color(0xFF9EAAB5)
            val accentColor = if (wave > 0.65f) CoralBurn else VoltLime

            when (animationType) {
                AnimationType.SQUAT -> drawSquat(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.PUSH_UP -> drawPushUp(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.LUNGE -> drawLunge(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.PLANK -> drawPlank(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor)
                AnimationType.DEADLIFT -> drawDeadlift(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.SHOULDER_PRESS -> drawShoulderPress(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.ROW -> drawRow(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.BICEP_CURL -> drawBicepCurl(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.JUMPING_JACK -> drawJumpingJack(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor, equipment)
                AnimationType.GLUTE_BRIDGE -> drawGluteBridge(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor)
                AnimationType.PULL_UP -> drawPullUp(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor)
                AnimationType.STRETCH -> drawStretch(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor)
                AnimationType.BURPEE -> drawBurpee(cx, floorY, unit, phase, strokeBase, limbColor, limbShadow, accentColor)
                AnimationType.CRUNCH -> drawCrunch(cx, floorY, unit, wave, strokeBase, limbColor, limbShadow, accentColor)
            }

            // Motion guidance vector & breathing pace ring in full demonstration mode
            if (!compact) {
                drawMotionGuideArrows(
                    animationType = animationType,
                    cx = cx,
                    floorY = floorY,
                    u = unit,
                    phase = phase,
                    wave = wave
                )
            }

            // Motion progress ribbon along bottom edge in full mode
            if (!compact) {
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(w * 0.08f, h * 0.94f),
                    end = Offset(w * 0.92f, h * 0.94f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = VoltLime,
                    start = Offset(w * 0.08f, h * 0.94f),
                    end = Offset(w * (0.08f + 0.84f * phase), h * 0.94f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Top-left live GIF badge + phase label
        if (!compact) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) VoltLime else CoralBurn)
                        )
                        Text(
                            text = if (isPlaying) "MODEL LOOP" else "PAUSED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
                if (!tempoLabel.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VoltLime.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = tempoLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltLime,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom-left live rep phase coaching badge (Inhale / Peak Hold / Exhale)
            val livePhaseLabel = when {
                phase < 0.36f -> "1 • LOWER / SETUP (INHALE)"
                phase < 0.56f -> "2 • PEAK HOLD (BRACE)"
                else -> "3 • DRIVE / RETURN (EXHALE)"
            }
            val livePhaseColor = if (phase in 0.36f..0.56f) CoralBurn else VoltLime
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.60f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 18.dp)
            ) {
                Text(
                    text = livePhaseLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = livePhaseColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            // Tiny dot indicator on thumbnails
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(VoltLime)
            )
        }

        // Top-right playback & speed controls (accessible 48dp hit targets when interactive)
        if (!compact && (onTogglePlay != null || onCycleSpeed != null)) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onCycleSpeed != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCycleSpeed)
                            .testTag("anim_speed_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = CharcoalSurface.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = "Animation speed",
                                    tint = VoltLime,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${speed}x",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
                if (onTogglePlay != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePlay)
                            .testTag("anim_play_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CharcoalSurface.copy(alpha = 0.88f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause model animation" else "Play model animation",
                                tint = VoltLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ------------------------- DRAWING HELPERS -------------------------

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun DrawScope.drawBone(
    start: Offset,
    end: Offset,
    width: Float,
    color: Color
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawJoint(center: Offset, radius: Float, color: Color) {
    drawCircle(color = color, radius = radius, center = center)
}

private fun DrawScope.drawHead(center: Offset, radius: Float, color: Color, visorColor: Color) {
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(
        color = visorColor.copy(alpha = 0.9f),
        radius = radius * 0.25f,
        center = Offset(center.x + radius * 0.48f, center.y - radius * 0.08f)
    )
}

private fun DrawScope.drawDumbbell(center: Offset, size: Float, color: Color = VoltLime) {
    drawLine(
        color = Color(0xFFBDC6D0),
        start = Offset(center.x - size * 0.85f, center.y),
        end = Offset(center.x + size * 0.85f, center.y),
        strokeWidth = size * 0.28f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - size * 1.15f, center.y - size * 0.6f),
        size = Size(size * 0.42f, size * 1.2f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x + size * 0.73f, center.y - size * 0.6f),
        size = Size(size * 0.42f, size * 1.2f),
        cornerRadius = CornerRadius(4f, 4f)
    )
}

private fun DrawScope.drawBarbellPlate(center: Offset, radius: Float, color: Color = VoltLime) {
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(color = ObsidianInk, radius = radius * 0.56f, center = center)
    drawCircle(color = Color(0xFFDDE4EB), radius = radius * 0.22f, center = center)
}

private fun DrawScope.drawKettlebell(hand: Offset, radius: Float) {
    val handleCenter = Offset(hand.x, hand.y + radius * 0.45f)
    drawCircle(
        color = Color(0xFFDDE4EB),
        radius = radius * 0.65f,
        center = handleCenter,
        style = Stroke(width = radius * 0.28f)
    )
    drawCircle(
        color = VoltLime,
        radius = radius,
        center = Offset(hand.x, hand.y + radius * 1.35f)
    )
    drawCircle(
        color = ObsidianInk.copy(alpha = 0.28f),
        radius = radius * 0.42f,
        center = Offset(hand.x, hand.y + radius * 1.35f)
    )
}

private fun DrawScope.drawSquat(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val foot = Offset(cx, floorY - s * 0.4f)
    val hip = Offset(lerp(cx - u * 0.04f, cx - u * 0.26f, t), lerp(floorY - u * 0.44f, floorY - u * 0.23f, t))
    val knee = Offset(lerp(cx + u * 0.03f, cx + u * 0.14f, t), lerp(floorY - u * 0.23f, floorY - u * 0.18f, t))
    val shoulder = Offset(lerp(cx - u * 0.01f, cx - u * 0.03f, t), lerp(floorY - u * 0.72f, floorY - u * 0.48f, t))
    val head = Offset(shoulder.x + u * 0.02f, shoulder.y - u * 0.105f)
    val isBarbell = eq == EquipmentType.BARBELL || eq == EquipmentType.SQUAT_RACK
    val hand = if (isBarbell) {
        Offset(shoulder.x - u * 0.02f, shoulder.y + u * 0.01f)
    } else if (eq == EquipmentType.KETTLEBELL || eq == EquipmentType.DUMBBELLS) {
        Offset(shoulder.x + u * 0.16f, shoulder.y + u * 0.08f)
    } else {
        Offset(lerp(cx + u * 0.08f, cx + u * 0.30f, t), lerp(shoulder.y + u * 0.20f, shoulder.y + u * 0.01f, t))
    }
    val elbow = Offset((shoulder.x + hand.x) * 0.5f, (shoulder.y + hand.y) * 0.5f + u * 0.05f)

    // Back limb echo
    drawBone(hip, knee + Offset(-u * 0.03f, 0f), s * 0.9f, back)
    drawBone(knee + Offset(-u * 0.03f, 0f), foot + Offset(-u * 0.04f, 0f), s * 0.85f, back)

    // Active muscle glow on quads & glutes
    drawCircle(accent.copy(alpha = 0.28f * t + 0.1f), radius = s * 1.9f, center = hip)
    drawBone(hip, knee, s * 1.15f, if (t > 0.35f) accent else body)
    drawBone(knee, foot, s * 0.95f, body)
    drawBone(hip, shoulder, s * 1.32f, body)
    drawBone(shoulder, elbow, s * 0.85f, body)
    drawBone(elbow, hand, s * 0.75f, body)
    drawJoint(hip, s * 0.55f, accent)
    drawJoint(knee, s * 0.42f, body)
    drawHead(head, u * 0.078f, body, accent)

    when {
        isBarbell -> drawBarbellPlate(Offset(shoulder.x - u * 0.03f, shoulder.y - u * 0.01f), u * 0.092f, accent)
        eq == EquipmentType.KETTLEBELL -> drawKettlebell(hand, u * 0.055f)
        eq == EquipmentType.DUMBBELLS -> drawDumbbell(hand, u * 0.06f, accent)
    }
}

private fun DrawScope.drawPushUp(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val foot = Offset(cx - u * 0.38f, floorY - s * 0.5f)
    val hand = Offset(cx + u * 0.28f, floorY - s * 0.5f)
    val shoulder = Offset(cx + u * 0.24f, lerp(floorY - u * 0.30f, floorY - u * 0.12f, t))
    val hip = Offset(lerp(foot.x, shoulder.x, 0.46f), lerp(foot.y, shoulder.y, 0.46f))
    val elbow = Offset(lerp(cx + u * 0.22f, cx + u * 0.16f, t), (hand.y + shoulder.y) * 0.5f)
    val head = Offset(shoulder.x + u * 0.12f, shoulder.y - u * 0.02f)

    if (eq == EquipmentType.DUMBBELLS || eq == EquipmentType.BARBELL || eq == EquipmentType.BENCH) {
        // Weighted chest press / barbell bench press visualization
        val isBench = eq == EquipmentType.BARBELL || eq == EquipmentType.BENCH
        val backY = floorY - (if (isBench) u * 0.22f else u * 0.08f)
        if (isBench) {
            drawRoundRect(
                color = Color(0xFF39434D),
                topLeft = Offset(cx - u * 0.38f, backY + s * 0.4f),
                size = Size(u * 0.56f, u * 0.06f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawLine(Color(0xFF39434D), Offset(cx - u * 0.30f, backY + s * 0.8f), Offset(cx - u * 0.30f, floorY), strokeWidth = 8f)
            drawLine(Color(0xFF39434D), Offset(cx + u * 0.10f, backY + s * 0.8f), Offset(cx + u * 0.10f, floorY), strokeWidth = 8f)
        }
        val hipFloor = Offset(cx - u * 0.08f, backY)
        val kneeFloor = Offset(cx + u * 0.16f, backY - u * 0.04f)
        val footFloor = Offset(cx + u * 0.26f, floorY - s * 0.4f)
        val shFloor = Offset(cx - u * 0.28f, backY)
        val hdFloor = Offset(cx - u * 0.41f, backY - u * 0.02f)
        val pressY = lerp(backY - u * 0.10f, backY - u * 0.38f, t)
        val handPress = Offset(shFloor.x + u * 0.04f, pressY)
        drawBone(hipFloor, kneeFloor, s, body)
        drawBone(kneeFloor, footFloor, s * 0.9f, body)
        drawBone(hipFloor, shFloor, s * 1.35f, if (t > 0.4f) accent else body)
        drawBone(shFloor, handPress, s * 0.85f, body)
        drawHead(hdFloor, u * 0.072f, body, accent)
        if (eq == EquipmentType.BARBELL) {
            drawBarbellPlate(handPress, u * 0.095f, accent)
        } else {
            drawDumbbell(handPress, u * 0.07f, accent)
        }
        return
    }

    drawCircle(accent.copy(alpha = 0.25f * t + 0.08f), radius = s * 1.8f, center = shoulder)
    drawBone(foot, hip, s * 0.95f, body)
    drawBone(hip, shoulder, s * 1.3f, body)
    drawBone(shoulder, elbow, s * 0.82f, if (t > 0.4f) accent else back)
    drawBone(elbow, hand, s * 0.78f, body)
    drawJoint(shoulder, s * 0.45f, accent)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawLunge(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val frontFoot = Offset(cx + u * 0.18f, floorY - s * 0.4f)
    val backFoot = Offset(lerp(cx - u * 0.04f, cx - u * 0.30f, t), floorY - s * 0.4f)
    val hip = Offset(cx - u * 0.02f, lerp(floorY - u * 0.44f, floorY - u * 0.25f, t))
    val frontKnee = Offset(lerp(cx + u * 0.08f, cx + u * 0.19f, t), lerp(floorY - u * 0.22f, floorY - u * 0.20f, t))
    val backKnee = Offset(lerp(cx - u * 0.03f, cx - u * 0.12f, t), lerp(floorY - u * 0.22f, floorY - u * 0.08f, t))
    val shoulder = Offset(cx - u * 0.02f, hip.y - u * 0.28f)
    val head = Offset(shoulder.x, shoulder.y - u * 0.105f)
    val hand = Offset(shoulder.x + u * 0.02f, hip.y + u * 0.03f)

    // Back leg
    drawBone(hip, backKnee, s * 0.98f, back)
    drawBone(backKnee, backFoot, s * 0.86f, back)

    // Front leg highlighted
    drawCircle(accent.copy(alpha = 0.25f * t + 0.08f), radius = s * 1.9f, center = frontKnee)
    drawBone(hip, frontKnee, s * 1.12f, if (t > 0.3f) accent else body)
    drawBone(frontKnee, frontFoot, s * 0.95f, body)
    drawBone(hip, shoulder, s * 1.3f, body)
    drawBone(shoulder, hand, s * 0.78f, body)
    drawJoint(hip, s * 0.5f, accent)
    drawHead(head, u * 0.075f, body, accent)

    if (eq == EquipmentType.DUMBBELLS) {
        drawDumbbell(hand, u * 0.06f, accent)
    }
}

private fun DrawScope.drawPlank(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    val breathe = (t - 0.5f) * u * 0.015f
    val foot = Offset(cx - u * 0.38f, floorY - s * 0.5f)
    val elbow = Offset(cx + u * 0.24f, floorY - s * 0.5f)
    val hand = Offset(cx + u * 0.36f, floorY - s * 0.5f)
    val shoulder = Offset(cx + u * 0.22f, floorY - u * 0.24f + breathe)
    val hip = Offset(cx - u * 0.06f, floorY - u * 0.22f + breathe * 1.2f)
    val head = Offset(shoulder.x + u * 0.12f, shoulder.y - u * 0.02f)

    // Core glow pulse
    drawCircle(accent.copy(alpha = 0.25f + 0.15f * t), radius = s * 2.2f, center = hip)
    drawBone(foot, hip, s * 0.96f, body)
    drawBone(hip, shoulder, s * 1.35f, accent)
    drawBone(shoulder, elbow, s * 0.85f, back)
    drawBone(elbow, hand, s * 0.78f, body)
    drawJoint(hip, s * 0.45f, body)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawDeadlift(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val foot = Offset(cx, floorY - s * 0.4f)
    val knee = Offset(lerp(cx + u * 0.02f, cx - u * 0.02f, t), floorY - u * 0.22f)
    val hip = Offset(lerp(cx, cx - u * 0.20f, t), lerp(floorY - u * 0.45f, floorY - u * 0.39f, t))
    val shoulder = Offset(lerp(cx + u * 0.01f, cx + u * 0.15f, t), lerp(floorY - u * 0.74f, floorY - u * 0.51f, t))
    val head = Offset(lerp(shoulder.x, shoulder.x + u * 0.10f, t), lerp(shoulder.y - u * 0.10f, shoulder.y - u * 0.05f, t))
    val hand = Offset(lerp(cx + u * 0.03f, cx + u * 0.14f, t), lerp(floorY - u * 0.44f, floorY - u * 0.21f, t))

    drawCircle(accent.copy(alpha = 0.26f * t + 0.08f), radius = s * 2.0f, center = hip)
    drawBone(foot, knee, s * 0.95f, body)
    drawBone(knee, hip, s * 1.15f, if (t > 0.35f) accent else back)
    drawBone(hip, shoulder, s * 1.32f, body)
    drawBone(shoulder, hand, s * 0.78f, body)
    drawJoint(hip, s * 0.5f, accent)
    drawHead(head, u * 0.075f, body, accent)

    if (eq == EquipmentType.BARBELL) {
        drawBarbellPlate(hand, u * 0.095f, accent)
    } else if (eq == EquipmentType.DUMBBELLS || eq == EquipmentType.KETTLEBELL) {
        drawDumbbell(hand, u * 0.068f, accent)
    }
}

private fun DrawScope.drawShoulderPress(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val footL = Offset(cx - u * 0.09f, floorY - s * 0.4f)
    val footR = Offset(cx + u * 0.09f, floorY - s * 0.4f)
    val hip = Offset(cx, floorY - u * 0.42f)
    val shoulder = Offset(cx, floorY - u * 0.70f)
    val head = Offset(cx, shoulder.y - u * 0.105f)

    val handOffsetY = lerp(u * 0.06f, -u * 0.24f, t)
    val handOffsetX = lerp(u * 0.17f, u * 0.11f, t)
    val elbowOffsetY = lerp(u * 0.02f, -u * 0.12f, t)
    val elbowOffsetX = lerp(u * 0.19f, u * 0.13f, t)

    val handL = Offset(cx - handOffsetX, shoulder.y + handOffsetY)
    val handR = Offset(cx + handOffsetX, shoulder.y + handOffsetY)
    val elL = Offset(cx - elbowOffsetX, shoulder.y + elbowOffsetY)
    val elR = Offset(cx + elbowOffsetX, shoulder.y + elbowOffsetY)

    drawCircle(accent.copy(alpha = 0.26f * t + 0.08f), radius = s * 1.9f, center = shoulder)
    drawBone(hip, footL, s * 0.95f, body)
    drawBone(hip, footR, s * 0.95f, body)
    drawBone(hip, shoulder, s * 1.4f, body)
    drawBone(shoulder, elL, s * 0.85f, if (t > 0.4f) accent else back)
    drawBone(elL, handL, s * 0.75f, body)
    drawBone(shoulder, elR, s * 0.85f, if (t > 0.4f) accent else back)
    drawBone(elR, handR, s * 0.75f, body)
    drawHead(head, u * 0.075f, body, accent)

    if (eq == EquipmentType.DUMBBELLS) {
        drawDumbbell(handL, u * 0.055f, accent)
        drawDumbbell(handR, u * 0.055f, accent)
    }
}

private fun DrawScope.drawRow(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val foot = Offset(cx - u * 0.05f, floorY - s * 0.4f)
    val knee = Offset(cx + u * 0.02f, floorY - u * 0.22f)
    val hip = Offset(cx - u * 0.16f, floorY - u * 0.39f)
    val shoulder = Offset(cx + u * 0.16f, floorY - u * 0.56f)
    val head = Offset(shoulder.x + u * 0.11f, shoulder.y - u * 0.06f)

    val hand = Offset(lerp(cx + u * 0.18f, cx + u * 0.02f, t), lerp(floorY - u * 0.26f, floorY - u * 0.42f, t))
    val elbow = Offset(lerp(cx + u * 0.18f, cx + u * 0.06f, t), lerp(floorY - u * 0.40f, floorY - u * 0.62f, t))

    drawCircle(accent.copy(alpha = 0.25f * t + 0.08f), radius = s * 1.9f, center = shoulder)
    drawBone(foot, knee, s * 0.95f, body)
    drawBone(knee, hip, s * 1.15f, body)
    drawBone(hip, shoulder, s * 1.35f, body)
    drawBone(shoulder, elbow, s * 0.85f, accent)
    drawBone(elbow, hand, s * 0.78f, back)
    drawHead(head, u * 0.074f, body, accent)

    when (eq) {
        EquipmentType.RESISTANCE_BAND, EquipmentType.CABLE_MACHINE ->
            drawLine(accent, Offset(cx + u * 0.38f, floorY - u * 0.42f), hand, strokeWidth = if (eq == EquipmentType.CABLE_MACHINE) 4f else 6f, cap = StrokeCap.Round)
        EquipmentType.BARBELL -> drawBarbellPlate(hand, u * 0.088f, accent)
        EquipmentType.DUMBBELLS -> drawDumbbell(hand, u * 0.065f, accent)
        else -> Unit
    }
}

private fun DrawScope.drawBicepCurl(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val foot = Offset(cx, floorY - s * 0.4f)
    val hip = Offset(cx, floorY - u * 0.42f)
    val shoulder = Offset(cx, floorY - u * 0.70f)
    val elbow = Offset(cx + u * 0.04f, floorY - u * 0.50f)
    val angle = lerp(PI.toFloat() * 0.45f, -PI.toFloat() * 0.35f, t)
    val foreLen = u * 0.21f
    val hand = Offset(elbow.x + cos(angle) * foreLen, elbow.y + sin(angle) * foreLen)
    val head = Offset(cx, shoulder.y - u * 0.105f)

    drawBone(hip, foot, s * 1.0f, body)
    drawBone(hip, shoulder, s * 1.35f, body)
    drawBone(shoulder, elbow, s * 0.88f, if (t > 0.35f) accent else back)
    drawBone(elbow, hand, s * 0.78f, accent)
    drawJoint(elbow, s * 0.42f, body)
    drawHead(head, u * 0.076f, body, accent)
    if (eq == EquipmentType.DUMBBELLS || eq == EquipmentType.RESISTANCE_BAND) {
        drawDumbbell(hand, u * 0.058f, accent)
    }
}

private fun DrawScope.drawJumpingJack(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color, eq: EquipmentType
) {
    val lift = t * u * 0.08f
    val hip = Offset(cx, floorY - u * 0.41f - lift)
    val shoulder = Offset(cx, hip.y - u * 0.28f)
    val head = Offset(cx, shoulder.y - u * 0.105f)
    val spreadLeg = lerp(u * 0.05f, u * 0.22f, t)
    val footL = Offset(cx - spreadLeg, floorY - s * 0.4f - lift)
    val footR = Offset(cx + spreadLeg, floorY - s * 0.4f - lift)

    val armAngle = lerp(PI.toFloat() * 0.42f, -PI.toFloat() * 0.36f, t)
    val armLen = u * 0.28f
    val handL = Offset(shoulder.x - cos(armAngle) * armLen, shoulder.y + sin(armAngle) * armLen)
    val handR = Offset(shoulder.x + cos(armAngle) * armLen, shoulder.y + sin(armAngle) * armLen)

    drawBone(hip, footL, s * 0.92f, body)
    drawBone(hip, footR, s * 0.92f, body)
    drawBone(hip, shoulder, s * 1.38f, body)
    drawBone(shoulder, handL, s * 0.78f, if (t > 0.5f) accent else back)
    drawBone(shoulder, handR, s * 0.78f, if (t > 0.5f) accent else back)
    drawHead(head, u * 0.075f, body, accent)

    if (eq == EquipmentType.JUMP_ROPE) {
        val ropePath = Path().apply {
            moveTo(handL.x, handL.y)
            quadraticTo(cx, lerp(floorY - u * 0.02f, shoulder.y - u * 0.22f, t), handR.x, handR.y)
        }
        drawPath(ropePath, color = VoltLime, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawGluteBridge(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    val sh = Offset(cx - u * 0.24f, floorY - s * 0.8f)
    val head = Offset(cx - u * 0.36f, floorY - s * 0.9f)
    val hip = Offset(cx - u * 0.02f, lerp(floorY - s * 0.8f, floorY - u * 0.24f, t))
    val knee = Offset(cx + u * 0.20f, floorY - u * 0.25f)
    val foot = Offset(cx + u * 0.32f, floorY - s * 0.4f)

    drawCircle(accent.copy(alpha = 0.28f * t + 0.08f), radius = s * 2.0f, center = hip)
    drawBone(sh, hip, s * 1.28f, body)
    drawBone(hip, knee, s * 1.1f, if (t > 0.4f) accent else back)
    drawBone(knee, foot, s * 0.95f, body)
    drawJoint(hip, s * 0.5f, accent)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawPullUp(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    val barY = floorY - u * 0.86f
    drawLine(Color(0xFF9EAAB5), Offset(cx - u * 0.38f, barY), Offset(cx + u * 0.38f, barY), strokeWidth = 8f, cap = StrokeCap.Round)
    val handL = Offset(cx - u * 0.17f, barY)
    val handR = Offset(cx + u * 0.17f, barY)

    val shY = lerp(barY + u * 0.26f, barY + u * 0.09f, t)
    val shoulder = Offset(cx, shY)
    val elL = Offset(cx - lerp(u * 0.15f, u * 0.24f, t), lerp(barY + u * 0.14f, barY + u * 0.16f, t))
    val elR = Offset(cx + lerp(u * 0.15f, u * 0.24f, t), elL.y)
    val hip = Offset(cx, shY + u * 0.26f)
    val footL = Offset(cx - u * 0.06f, hip.y + u * 0.28f)
    val footR = Offset(cx + u * 0.06f, hip.y + u * 0.28f)
    val head = Offset(cx, shY - u * 0.095f)

    drawBone(handL, elL, s * 0.78f, body)
    drawBone(elL, shoulder, s * 0.84f, accent)
    drawBone(handR, elR, s * 0.78f, body)
    drawBone(elR, shoulder, s * 0.84f, accent)
    drawBone(shoulder, hip, s * 1.38f, body)
    drawBone(hip, footL, s * 0.9f, back)
    drawBone(hip, footR, s * 0.9f, body)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawStretch(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    val foot = Offset(cx - u * 0.30f, floorY - s * 0.5f)
    val hand = Offset(cx + u * 0.28f, floorY - s * 0.5f)
    val hip = Offset(cx - u * 0.02f, lerp(floorY - u * 0.42f, floorY - u * 0.22f, t))
    val shoulder = Offset(lerp(cx + u * 0.16f, cx + u * 0.18f, t), lerp(floorY - u * 0.22f, floorY - u * 0.20f, t))
    val head = Offset(shoulder.x + u * 0.06f, shoulder.y - u * 0.06f)

    drawCircle(accent.copy(alpha = 0.2f + 0.1f * t), radius = s * 2.2f, center = hip)
    drawBone(foot, hip, s * 0.96f, body)
    drawBone(hip, shoulder, s * 1.25f, accent)
    drawBone(shoulder, hand, s * 0.82f, back)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawCrunch(
    cx: Float, floorY: Float, u: Float, t: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    val hip = Offset(cx - u * 0.04f, floorY - s * 0.8f)
    val shoulder = Offset(lerp(cx - u * 0.30f, cx - u * 0.16f, t), lerp(floorY - s * 0.9f, floorY - u * 0.22f, t))
    val head = Offset(shoulder.x - u * 0.08f, shoulder.y - u * 0.06f)
    val kneeR = Offset(lerp(cx + u * 0.14f, cx + u * 0.02f, t), lerp(floorY - u * 0.20f, floorY - u * 0.28f, t))
    val kneeL = Offset(lerp(cx + u * 0.02f, cx + u * 0.18f, t), lerp(floorY - u * 0.28f, floorY - u * 0.18f, t))
    val footR = Offset(kneeR.x + u * 0.16f, kneeR.y + u * 0.08f)
    val footL = Offset(kneeL.x + u * 0.18f, kneeL.y + u * 0.04f)

    drawCircle(accent.copy(alpha = 0.28f * t + 0.1f), radius = s * 2.0f, center = hip)
    drawBone(hip, kneeL, s * 0.95f, back)
    drawBone(kneeL, footL, s * 0.84f, back)
    drawBone(hip, kneeR, s * 1.05f, accent)
    drawBone(kneeR, footR, s * 0.9f, body)
    drawBone(hip, shoulder, s * 1.3f, body)
    drawHead(head, u * 0.072f, body, accent)
}

private fun DrawScope.drawBurpee(
    cx: Float, floorY: Float, u: Float, phase: Float, s: Float,
    body: Color, back: Color, accent: Color
) {
    // 0..0.35 plank, 0.35..0.65 crouch, 0.65..1.0 jump reach
    when {
        phase < 0.35f -> drawPlank(cx, floorY, u, phase / 0.35f, s, body, back, accent)
        phase < 0.65f -> drawSquat(cx, floorY, u, 1f - (phase - 0.35f) / 0.30f, s, body, back, accent, EquipmentType.NONE)
        else -> {
            val jt = (phase - 0.65f) / 0.35f
            val jump = sin(jt * PI.toFloat()) * u * 0.14f
            val hip = Offset(cx, floorY - u * 0.42f - jump)
            val shoulder = Offset(cx, hip.y - u * 0.28f)
            val head = Offset(cx, shoulder.y - u * 0.10f)
            val handL = Offset(cx - u * 0.10f, shoulder.y - u * 0.26f)
            val handR = Offset(cx + u * 0.10f, shoulder.y - u * 0.26f)
            drawBone(hip, Offset(cx - u * 0.06f, floorY - s * 0.4f - jump), s * 0.95f, body)
            drawBone(hip, Offset(cx + u * 0.06f, floorY - s * 0.4f - jump), s * 0.95f, body)
            drawBone(hip, shoulder, s * 1.35f, accent)
            drawBone(shoulder, handL, s * 0.78f, accent)
            drawBone(shoulder, handR, s * 0.78f, accent)
            drawHead(head, u * 0.075f, body, accent)
        }
    }
}

private fun DrawScope.drawMotionGuideArrows(
    animationType: AnimationType,
    cx: Float,
    floorY: Float,
    u: Float,
    phase: Float,
    wave: Float
) {
    val goingPeak = phase < 0.5f
    val arrowColor = (if (goingPeak) VoltLime else CoralBurn).copy(alpha = 0.68f)
    val guideX = cx + u * 0.36f

    // Subtle concentric breathing halo near upper center
    val haloRadius = u * (0.14f + wave * 0.06f)
    drawCircle(
        color = arrowColor.copy(alpha = 0.12f),
        radius = haloRadius,
        center = Offset(cx, floorY - u * 0.48f),
        style = Stroke(width = 2.5f)
    )

    // Direction cue arrow matching primary plane of movement
    val isVertical = animationType in setOf(
        AnimationType.SQUAT,
        AnimationType.PUSH_UP,
        AnimationType.LUNGE,
        AnimationType.DEADLIFT,
        AnimationType.SHOULDER_PRESS,
        AnimationType.GLUTE_BRIDGE,
        AnimationType.PULL_UP,
        AnimationType.BURPEE
    )

    if (isVertical) {
        val topY = floorY - u * 0.62f
        val botY = floorY - u * 0.28f
        drawLine(
            color = arrowColor.copy(alpha = 0.45f),
            start = Offset(guideX, topY),
            end = Offset(guideX, botY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        val tipY = if (goingPeak) botY else topY
        val dir = if (goingPeak) -1f else 1f
        val head = Path().apply {
            moveTo(guideX - 8f, tipY + dir * 10f)
            lineTo(guideX, tipY)
            lineTo(guideX + 8f, tipY + dir * 10f)
        }
        drawPath(head, color = arrowColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else {
        val leftX = cx - u * 0.22f
        val rightX = cx + u * 0.22f
        val arcY = floorY - u * 0.72f
        drawLine(
            color = arrowColor.copy(alpha = 0.45f),
            start = Offset(leftX, arcY),
            end = Offset(rightX, arcY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        val tipX = if (goingPeak) rightX else leftX
        val dir = if (goingPeak) -1f else 1f
        val head = Path().apply {
            moveTo(tipX + dir * 10f, arcY - 7f)
            lineTo(tipX, arcY)
            lineTo(tipX + dir * 10f, arcY + 7f)
        }
        drawPath(head, color = arrowColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

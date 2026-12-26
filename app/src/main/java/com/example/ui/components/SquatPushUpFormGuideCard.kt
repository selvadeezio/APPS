package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SpotlightMovement(
    val label: String,
    val subtitle: String,
    val targetAngleLabel: String,
    val checklist: List<String>
) {
    SQUAT(
        label = "Squat",
        subtitle = "Neutral spine • Hip-hinge path • 90° knee depth",
        targetAngleLabel = "Knee Angle",
        checklist = listOf(
            "Chest proud, spine follows the dotted neutral line",
            "Hips travel down & back along the curved target path",
            "Heels grounded; knees track in line with toes"
        )
    ),
    PUSH_UP(
        label = "Push-Up",
        subtitle = "Straight plank line • Vertical chest path • 45° elbows",
        targetAngleLabel = "Elbow Angle",
        checklist = listOf(
            "Head, hips & heels locked straight on the plank line",
            "Chest lowers vertically toward the target hover zone",
            "Glutes squeezed tight with controlled 2-second press"
        )
    )
}

/**
 * Dedicated interactive Compose Canvas form guide demonstrating proper posture,
 * dotted movement trajectory paths, reference alignment lines, and live joint-angle arcs
 * for Squats and Push-Ups.
 */
@Composable
fun SquatPushUpFormGuideCard(
    onOpenFullLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var movement by remember { mutableStateOf(SpotlightMovement.SQUAT) }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var showPaths by remember { mutableStateOf(true) }

    val cycleMs = (2800f / speed.coerceIn(0.4f, 1.8f)).toInt()
    val infiniteTransition = rememberInfiniteTransition(label = "form_spotlight_loop")
    val animatedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spotlight_phase"
    )
    var pausedPhase by remember { mutableFloatStateOf(0.46f) }
    val phase = if (isPlaying) {
        pausedPhase = animatedPhase
        animatedPhase
    } else {
        pausedPhase
    }
    val wave = ((1f - cos(phase * 2f * PI.toFloat())) * 0.5f).coerceIn(0f, 1f)

    val phaseIndex = when {
        phase < 0.16f -> 0 // Setup
        phase < 0.45f -> 1 // Lower
        phase < 0.58f -> 2 // Hold
        else -> 3          // Drive
    }
    val phaseLabels = listOf("Setup", "Lower", "Hold", "Drive")
    val liveAngleDeg = when (movement) {
        SpotlightMovement.SQUAT -> (172f - wave * 82f).roundToInt()
        SpotlightMovement.PUSH_UP -> (170f - wave * 80f).roundToInt()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("squat_pushup_form_guide_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE FORM & PATH GUIDE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAction
                    )
                    Text(
                        text = "Posture Mechanics",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                TextButton(
                    onClick = onOpenFullLibrary,
                    modifier = Modifier.testTag("form_guide_open_library_button")
                ) {
                    Text("All Guides")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Squat / Push-Up Switcher + Path Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SpotlightMovement.entries.forEach { option ->
                            val selected = option == movement
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) ObsidianInk else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { movement = option }
                                    .testTag("form_guide_tab_${option.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) VoltLime else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Movement Path Toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (showPaths) EmeraldAction.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (showPaths) EmeraldAction.copy(alpha = 0.45f) else Color.Transparent
                    ),
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showPaths = !showPaths }
                        .testTag("form_guide_toggle_paths")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = if (showPaths) "Hide movement paths" else "Show movement paths",
                            tint = if (showPaths) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Animated Compose Canvas Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF141B22), ObsidianInk)
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawStageGridAndFloor(this)
                    when (movement) {
                        SpotlightMovement.SQUAT -> drawAnnotatedSquat(
                            scope = this,
                            wave = wave,
                            phase = phase,
                            showPaths = showPaths
                        )
                        SpotlightMovement.PUSH_UP -> drawAnnotatedPushUp(
                            scope = this,
                            wave = wave,
                            phase = phase,
                            showPaths = showPaths
                        )
                    }
                }

                // Live Phase + Angle Badge (Top-Left)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = VoltLime
                    ) {
                        Text(
                            text = phaseLabels[phaseIndex].uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.58f),
                        border = BorderStroke(1.dp, SkyHydrate.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "${movement.targetAngleLabel}: $liveAngleDeg°",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SkyHydrate,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Legend Badge (Top-Right)
                if (showPaths) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(VoltLime)
                            )
                            Text(
                                text = "Path",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(SkyHydrate)
                            )
                            Text(
                                text = "Align",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Play/Pause & Speed Controls (Bottom-Right)
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                speed = when {
                                    speed < 0.7f -> 1.0f
                                    speed < 1.2f -> 1.5f
                                    else -> 0.5f
                                }
                            }
                            .testTag("form_guide_speed_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = "Cycle animation speed",
                                tint = VoltLime,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${speed}x",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = VoltLime,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { isPlaying = !isPlaying }
                            .testTag("form_guide_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause form animation" else "Play form animation",
                                tint = ObsidianInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Active muscle indicator (Bottom-Left)
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = CoralBurn.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, CoralBurn.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (movement == SpotlightMovement.SQUAT) "Target: Quads & Glutes" else "Target: Chest, Core & Arms",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Phase Progress Strip
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    phaseLabels.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (idx == phaseIndex) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (idx == phaseIndex) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { phase.coerceIn(0f, 1f) },
                    color = EmeraldAction,
                    trackColor = EmeraldAction.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            // Posture Checklist
            AnimatedContent(targetState = movement, label = "form_guide_checklist") { current ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = current.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    current.checklist.forEach { cue ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldAction,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun drawStageGridAndFloor(scope: DrawScope) = with(scope) {
    val w = size.width
    val h = size.height
    val gridColor = Color.White.copy(alpha = 0.045f)
    val step = w / 10f
    var gx = step
    while (gx < w) {
        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h * 0.84f), strokeWidth = 1f)
        gx += step
    }
    var gy = step
    while (gy < h * 0.84f) {
        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
        gy += step
    }
    val floorY = h * 0.84f
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, VoltLime.copy(alpha = 0.45f), Color.Transparent)
        ),
        start = Offset(w * 0.08f, floorY),
        end = Offset(w * 0.92f, floorY),
        strokeWidth = 3f
    )
}

private fun drawAnnotatedSquat(
    scope: DrawScope,
    wave: Float,
    phase: Float,
    showPaths: Boolean
) = with(scope) {
    val w = size.width
    val h = size.height
    val floorY = h * 0.84f
    val ankle = Offset(w * 0.50f, floorY - h * 0.03f)

    // Hip moves down and back along an authentic squat arc
    val hipStart = Offset(w * 0.49f, floorY - h * 0.36f)
    val hipEnd = Offset(w * 0.36f, floorY - h * 0.21f)
    val hip = Offset(
        x = hipStart.x + (hipEnd.x - hipStart.x) * wave,
        y = hipStart.y + (hipEnd.y - hipStart.y) * wave
    )

    // Knee tracks forward smoothly over middle toes
    val kneeStart = Offset(w * 0.50f, floorY - h * 0.20f)
    val kneeEnd = Offset(w * 0.56f, floorY - h * 0.205f)
    val knee = Offset(
        x = kneeStart.x + (kneeEnd.x - kneeStart.x) * wave,
        y = kneeStart.y + (kneeEnd.y - kneeStart.y) * wave
    )

    // Shoulder leans gently forward while keeping spine straight
    val shoulder = Offset(
        x = hip.x + w * 0.02f + wave * w * 0.115f,
        y = hip.y - h * 0.23f + wave * h * 0.035f
    )
    val head = Offset(shoulder.x + w * 0.008f + wave * w * 0.02f, shoulder.y - h * 0.085f)
    val hand = Offset(shoulder.x + w * 0.02f + wave * w * 0.125f, shoulder.y + h * 0.08f - wave * h * 0.075f)
    val elbow = Offset(
        x = (shoulder.x + hand.x) * 0.5f,
        y = (shoulder.y + hand.y) * 0.5f + h * 0.02f * (1f - wave)
    )
    val toe = Offset(ankle.x + w * 0.06f, floorY - h * 0.015f)
    val heel = Offset(ankle.x - w * 0.02f, floorY - h * 0.015f)

    val dashedPath = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
    val dashedFine = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

    if (showPaths) {
        // Horizontal parallel-depth guide line
        drawLine(
            color = EmeraldAction.copy(alpha = 0.5f),
            start = Offset(w * 0.20f, hipEnd.y),
            end = Offset(w * 0.72f, hipEnd.y),
            strokeWidth = 2f,
            pathEffect = dashedFine
        )

        // Vertical knee-over-toe tracking guide
        drawLine(
            color = SkyHydrate.copy(alpha = 0.42f),
            start = Offset(toe.x, floorY),
            end = Offset(toe.x, floorY - h * 0.50f),
            strokeWidth = 2f,
            pathEffect = dashedFine
        )

        // Dotted hip movement trajectory path
        val hipTrail = Path().apply {
            moveTo(hipStart.x, hipStart.y)
            quadraticTo(w * 0.40f, hipStart.y + h * 0.04f, hipEnd.x, hipEnd.y)
        }
        drawPath(
            path = hipTrail,
            color = VoltLime.copy(alpha = 0.72f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round, pathEffect = dashedPath)
        )
        drawCircle(VoltLime.copy(alpha = 0.45f), radius = 6f, center = hipStart)
        drawCircle(VoltLime, radius = 6f, center = hipEnd)

        // Directional arrow alongside descent / ascent
        val goingDown = phase < 0.5f
        val arrowX = w * 0.27f
        val arrowY1 = if (goingDown) h * 0.42f else h * 0.58f
        val arrowY2 = if (goingDown) h * 0.60f else h * 0.40f
        drawGuideArrow(Offset(arrowX, arrowY1), Offset(arrowX, arrowY2), VoltLime)

        // Neutral spine alignment reference line extended past shoulder & hip
        val spineDx = shoulder.x - hip.x
        val spineDy = shoulder.y - hip.y
        drawLine(
            color = SkyHydrate.copy(alpha = 0.7f),
            start = Offset(hip.x - spineDx * 0.15f, hip.y - spineDy * 0.15f),
            end = Offset(shoulder.x + spineDx * 0.35f, shoulder.y + spineDy * 0.35f),
            strokeWidth = 2.5f,
            pathEffect = dashedPath
        )

        // Knee angle arc indicator
        drawJointAngleArc(
            vertex = knee,
            a = hip,
            b = ankle,
            radius = minOf(w, h) * 0.085f,
            color = SkyHydrate
        )
    }

    // Active muscle glow (Quads & Glutes intensify at peak depth)
    val glowAlpha = 0.22f + wave * 0.34f
    val quadMid = Offset((hip.x + knee.x) * 0.5f, (hip.y + knee.y) * 0.5f)
    drawCircle(CoralBurn.copy(alpha = glowAlpha), radius = h * 0.075f, center = quadMid)
    drawCircle(CoralBurn.copy(alpha = glowAlpha * 0.85f), radius = h * 0.06f, center = hip)

    // Subtle breathing halo on head
    val haloRadius = h * (0.058f + sin(phase * 2f * PI.toFloat()) * 0.008f)
    drawCircle(VoltLime.copy(alpha = 0.16f), radius = haloRadius, center = head)

    // Athlete shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.36f, floorY - 5f),
        size = Size(w * 0.28f, 12f)
    )

    // Back limb (subtle depth)
    val limbStroke = h * 0.048f
    drawBone(heel, toe, Color(0xFFDDE5EC), limbStroke * 0.55f)
    drawBone(ankle, knee, Color(0xFFDDE5EC), limbStroke * 0.85f)
    drawBone(knee, hip, Color(0xFFF3F6F9), limbStroke * 0.98f)
    drawBone(hip, shoulder, VoltLime, limbStroke * 1.1f)
    drawBone(shoulder, elbow, Color(0xFFDDE5EC), limbStroke * 0.72f)
    drawBone(elbow, hand, Color(0xFFF3F6F9), limbStroke * 0.65f)

    // Joints & Head
    listOf(ankle, knee, hip, shoulder).forEach { jt ->
        drawCircle(ObsidianInk, radius = limbStroke * 0.36f, center = jt)
        drawCircle(Color.White, radius = limbStroke * 0.18f, center = jt)
    }
    drawCircle(Color.White, radius = h * 0.042f, center = head)
    drawCircle(ObsidianInk, radius = h * 0.012f, center = Offset(head.x + h * 0.018f, head.y - h * 0.004f))
}

private fun drawAnnotatedPushUp(
    scope: DrawScope,
    wave: Float,
    phase: Float,
    showPaths: Boolean
) = with(scope) {
    val w = size.width
    val h = size.height
    val floorY = h * 0.84f

    val foot = Offset(w * 0.20f, floorY - h * 0.03f)
    val hand = Offset(w * 0.70f, floorY - h * 0.025f)

    // Pivot smoothly from toes keeping head-hip-heel dead straight
    val shoulderTop = Offset(w * 0.68f, floorY - h * 0.38f)
    val shoulderBottom = Offset(w * 0.69f, floorY - h * 0.155f)
    val shoulder = Offset(
        x = shoulderTop.x + (shoulderBottom.x - shoulderTop.x) * wave,
        y = shoulderTop.y + (shoulderBottom.y - shoulderTop.y) * wave
    )

    // Compute hip & knee along the exact straight plank line
    val hip = Offset(
        x = foot.x + (shoulder.x - foot.x) * 0.52f,
        y = foot.y + (shoulder.y - foot.y) * 0.52f
    )
    val knee = Offset(
        x = foot.x + (shoulder.x - foot.x) * 0.26f,
        y = foot.y + (shoulder.y - foot.y) * 0.26f
    )
    val dirX = shoulder.x - foot.x
    val dirY = shoulder.y - foot.y
    val len = kotlin.math.hypot(dirX, dirY).coerceAtLeast(1f)
    val head = Offset(
        x = shoulder.x + (dirX / len) * h * 0.095f,
        y = shoulder.y + (dirY / len) * h * 0.095f
    )
    val elbow = Offset(
        x = (shoulder.x + hand.x) * 0.5f - wave * w * 0.085f,
        y = (shoulder.y + hand.y) * 0.5f - wave * h * 0.025f
    )

    val dashedPath = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
    val dashedFine = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

    if (showPaths) {
        // Straight head-to-heel plank reference line
        drawLine(
            color = SkyHydrate.copy(alpha = 0.72f),
            start = Offset(foot.x - w * 0.03f, foot.y + (shoulder.y - foot.y) * -0.06f),
            end = Offset(head.x + w * 0.04f, head.y + (shoulder.y - foot.y) * 0.08f),
            strokeWidth = 2.5f,
            pathEffect = dashedPath
        )

        // Vertical chest travel path
        drawLine(
            color = VoltLime.copy(alpha = 0.78f),
            start = shoulderTop,
            end = shoulderBottom,
            strokeWidth = 3.5f,
            pathEffect = dashedPath
        )
        drawCircle(VoltLime.copy(alpha = 0.45f), radius = 6f, center = shoulderTop)
        drawCircle(VoltLime, radius = 6f, center = shoulderBottom)

        // Floor chest hover target marker
        drawLine(
            color = EmeraldAction.copy(alpha = 0.55f),
            start = Offset(w * 0.56f, shoulderBottom.y),
            end = Offset(w * 0.84f, shoulderBottom.y),
            strokeWidth = 2f,
            pathEffect = dashedFine
        )

        // Directional arrow on right
        val goingDown = phase < 0.5f
        val ax = w * 0.82f
        val ay1 = if (goingDown) shoulderTop.y else shoulderBottom.y
        val ay2 = if (goingDown) shoulderBottom.y else shoulderTop.y
        drawGuideArrow(Offset(ax, ay1), Offset(ax, ay2), VoltLime)

        // Elbow angle arc indicator
        drawJointAngleArc(
            vertex = elbow,
            a = shoulder,
            b = hand,
            radius = minOf(w, h) * 0.08f,
            color = SkyHydrate
        )
    }

    // Active muscle glow (Chest, Core & Triceps)
    val glowAlpha = 0.22f + wave * 0.34f
    drawCircle(CoralBurn.copy(alpha = glowAlpha), radius = h * 0.072f, center = shoulder)
    drawCircle(CoralBurn.copy(alpha = glowAlpha * 0.75f), radius = h * 0.055f, center = hip)

    // Breathing halo
    val haloRadius = h * (0.055f + sin(phase * 2f * PI.toFloat()) * 0.008f)
    drawCircle(VoltLime.copy(alpha = 0.16f), radius = haloRadius, center = head)

    // Floor shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.18f, floorY - 5f),
        size = Size(w * 0.56f, 12f)
    )

    val limbStroke = h * 0.046f
    drawBone(foot, knee, Color(0xFFDDE5EC), limbStroke * 0.8f)
    drawBone(knee, hip, Color(0xFFF3F6F9), limbStroke * 0.9f)
    drawBone(hip, shoulder, VoltLime, limbStroke * 1.08f)
    drawBone(shoulder, elbow, Color(0xFFDDE5EC), limbStroke * 0.76f)
    drawBone(elbow, hand, Color(0xFFF3F6F9), limbStroke * 0.68f)

    listOf(foot, hip, shoulder, elbow).forEach { jt ->
        drawCircle(ObsidianInk, radius = limbStroke * 0.35f, center = jt)
        drawCircle(Color.White, radius = limbStroke * 0.17f, center = jt)
    }
    drawCircle(Color.White, radius = h * 0.041f, center = head)
    drawCircle(ObsidianInk, radius = h * 0.011f, center = Offset(head.x + h * 0.012f, head.y + h * 0.015f))
}

private fun DrawScope.drawBone(start: Offset, end: Offset, color: Color, strokeWidth: Float) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawGuideArrow(start: Offset, end: Offset, color: Color) {
    drawLine(color = color, start = start, end = end, strokeWidth = 4f, cap = StrokeCap.Round)
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLen = 14f
    val p1 = Offset(
        x = end.x - headLen * cos(angle - 0.5f),
        y = end.y - headLen * sin(angle - 0.5f)
    )
    val p2 = Offset(
        x = end.x - headLen * cos(angle + 0.5f),
        y = end.y - headLen * sin(angle + 0.5f)
    )
    drawLine(color = color, start = end, end = p1, strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(color = color, start = end, end = p2, strokeWidth = 4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawJointAngleArc(
    vertex: Offset,
    a: Offset,
    b: Offset,
    radius: Float,
    color: Color
) {
    val angA = Math.toDegrees(atan2((a.y - vertex.y).toDouble(), (a.x - vertex.x).toDouble())).toFloat()
    val angB = Math.toDegrees(atan2((b.y - vertex.y).toDouble(), (b.x - vertex.x).toDouble())).toFloat()
    var sweep = angB - angA
    while (sweep > 180f) sweep -= 360f
    while (sweep < -180f) sweep += 360f
    drawArc(
        color = color.copy(alpha = 0.85f),
        startAngle = angA,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(vertex.x - radius, vertex.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
    )
}

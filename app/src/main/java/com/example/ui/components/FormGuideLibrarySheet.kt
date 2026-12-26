package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AnimationType
import com.example.data.model.EquipmentType
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.VoltLime

private data class FormGuideMovement(
    val type: AnimationType,
    val title: String,
    val primaryMuscles: String,
    val tempoLabel: String,
    val breathingCue: String,
    val supportedEquipment: List<EquipmentType>,
    val phases: List<Pair<String, String>>,
    val doPoints: List<String>,
    val avoidPoints: List<String>
)

private val keyFormGuides = listOf(
    FormGuideMovement(
        type = AnimationType.SQUAT,
        title = "Squat",
        primaryMuscles = "Quads • Glutes • Core",
        tempoLabel = "LOWER • HOLD • DRIVE",
        breathingCue = "Inhale on the way down, brace at the bottom, exhale standing tall.",
        supportedEquipment = listOf(EquipmentType.NONE, EquipmentType.DUMBBELLS, EquipmentType.BARBELL),
        phases = listOf(
            "1. Setup" to "Feet shoulder-width apart, toes turned slightly out, chest proud.",
            "2. Peak" to "Hips sit back and down until thighs are parallel, knees track over toes.",
            "3. Drive" to "Push evenly through mid-foot and heel, squeezing glutes at lockout."
        ),
        doPoints = listOf("Keep neutral spine throughout", "Distribute weight across full foot"),
        avoidPoints = listOf("Knees caving inward", "Lifting heels off the floor")
    ),
    FormGuideMovement(
        type = AnimationType.PUSH_UP,
        title = "Push-Up",
        primaryMuscles = "Chest • Triceps • Front Delts",
        tempoLabel = "LOWER • BRACE • PRESS",
        breathingCue = "Inhale lowering chest toward floor, exhale driving strongly up.",
        supportedEquipment = listOf(EquipmentType.NONE, EquipmentType.DUMBBELLS, EquipmentType.BENCH),
        phases = listOf(
            "1. Setup" to "Hands slightly wider than shoulders, straight line from head to heels.",
            "2. Peak" to "Lower chest with elbows tucked ~45° from torso until hovering above mat.",
            "3. Drive" to "Press palms away from the floor without shrugging shoulders."
        ),
        doPoints = listOf("Squeeze glutes & abs tight", "Look slightly ahead of fingertips"),
        avoidPoints = listOf("Hips sagging toward floor", "Flaring elbows straight out 90°")
    ),
    FormGuideMovement(
        type = AnimationType.DEADLIFT,
        title = "Hip Hinge / Deadlift",
        primaryMuscles = "Hamstrings • Glutes • Back",
        tempoLabel = "HINGE • TENSION • LOCK",
        breathingCue = "Inhale & brace before hinging, exhale forcefully locking hips out.",
        supportedEquipment = listOf(EquipmentType.NONE, EquipmentType.DUMBBELLS, EquipmentType.BARBELL),
        phases = listOf(
            "1. Setup" to "Soft bend in knees, lats engaged pulling shoulders back and down.",
            "2. Peak" to "Push hips straight back while sliding weight close along the legs.",
            "3. Drive" to "Drive hips forward to stand tall without hyperextending lower back."
        ),
        doPoints = listOf("Keep weight tight against shins", "Maintain flat neutral back"),
        avoidPoints = listOf("Rounding upper or lower spine", "Jerking the bar off the floor")
    ),
    FormGuideMovement(
        type = AnimationType.LUNGE,
        title = "Reverse Lunge",
        primaryMuscles = "Quads • Glutes • Balance",
        tempoLabel = "STEP • DROP • DRIVE",
        breathingCue = "Inhale stepping back into 90/90 angles, exhale driving front foot up.",
        supportedEquipment = listOf(EquipmentType.NONE, EquipmentType.DUMBBELLS),
        phases = listOf(
            "1. Setup" to "Stand tall with core engaged and hips facing squarely forward.",
            "2. Peak" to "Step softly backward, front knee over ankle, back knee hovering above mat.",
            "3. Drive" to "Press through the front heel to return smoothly to standing."
        ),
        doPoints = listOf("Keep front torso tall", "Track knee directly over toes"),
        avoidPoints = listOf("Slamming back knee down", "Leaning excessively onto front knee")
    ),
    FormGuideMovement(
        type = AnimationType.PLANK,
        title = "Forearm Plank",
        primaryMuscles = "Core • Shoulders • Glutes",
        tempoLabel = "BRACE • BREATHE • HOLD",
        breathingCue = "Steady rhythmic nasal inhales and controlled slow exhales.",
        supportedEquipment = listOf(EquipmentType.MAT),
        phases = listOf(
            "1. Setup" to "Elbows stacked directly under shoulders, forearms parallel.",
            "2. Peak" to "Tuck pelvis slightly under, pull ribs toward hips, hold solid line.",
            "3. Reset" to "Lower knees gently to rest while keeping neck relaxed."
        ),
        doPoints = listOf("Push floor away through shoulders", "Keep thighs & glutes active"),
        avoidPoints = listOf("Holding breath", "Piking hips high or arching low back")
    ),
    FormGuideMovement(
        type = AnimationType.SHOULDER_PRESS,
        title = "Overhead Press",
        primaryMuscles = "Shoulders • Triceps • Core",
        tempoLabel = "BRACE • PRESS • LOWER",
        breathingCue = "Exhale driving weights overhead, inhale lowering smoothly to ears.",
        supportedEquipment = listOf(EquipmentType.NONE, EquipmentType.DUMBBELLS),
        phases = listOf(
            "1. Setup" to "Elbows slightly forward of shoulders, ribs stacked over hips.",
            "2. Peak" to "Press upward in a smooth arc until biceps align near ears.",
            "3. Control" to "Lower under tension back to shoulder start height."
        ),
        doPoints = listOf("Keep core and glutes braced", "Finish with stacked wrists"),
        avoidPoints = listOf("Arching lower back backward", "Shrugging shoulders up")
    ),
    FormGuideMovement(
        type = AnimationType.ROW,
        title = "Bent-Over Row",
        primaryMuscles = "Lats • Mid Back • Biceps",
        tempoLabel = "HINGE • PULL • SQUEEZE",
        breathingCue = "Exhale pulling elbows back toward hips, inhale extending slowly.",
        supportedEquipment = listOf(EquipmentType.DUMBBELLS, EquipmentType.RESISTANCE_BAND, EquipmentType.BARBELL),
        phases = listOf(
            "1. Setup" to "Hinge ~45° forward with flat back and arms hanging straight.",
            "2. Peak" to "Draw elbows past torso, squeezing shoulder blades together.",
            "3. Control" to "Release arms fully without twisting the spine."
        ),
        doPoints = listOf("Lead with elbows, not hands", "Keep neck aligned with spine"),
        avoidPoints = listOf("Using momentum to yank weight", "Rounding upper back")
    ),
    FormGuideMovement(
        type = AnimationType.GLUTE_BRIDGE,
        title = "Glute Bridge",
        primaryMuscles = "Glutes • Hamstrings • Core",
        tempoLabel = "TUCK • LIFT • SQUEEZE",
        breathingCue = "Exhale lifting hips to bridge, inhale lowering vertebra by vertebra.",
        supportedEquipment = listOf(EquipmentType.MAT),
        phases = listOf(
            "1. Setup" to "Lie on back, knees bent, heels close enough to brush fingertips.",
            "2. Peak" to "Drive through heels forming a straight line knees → hips → shoulders.",
            "3. Control" to "Lower gently without arching lower back off the mat."
        ),
        doPoints = listOf("Slightly tuck tailbone at top", "Press evenly through both heels"),
        avoidPoints = listOf("Over-arching lower back", "Pushing through toes only")
    ),
    FormGuideMovement(
        type = AnimationType.BURPEE,
        title = "Athletic Burpee",
        primaryMuscles = "Full Body • Cardio",
        tempoLabel = "PLANK • SNAP • JUMP",
        breathingCue = "Exhale stepping/jumping back and again on the vertical reach.",
        supportedEquipment = listOf(EquipmentType.NONE),
        phases = listOf(
            "1. Drop" to "Hinge down, plant palms shoulder-width, jump feet back to strong plank.",
            "2. Snap" to "Hop feet forward toward hands landing flat and balanced.",
            "3. Jump" to "Explode upward reaching overhead, then land softly into next rep."
        ),
        doPoints = listOf("Land quietly with soft knees", "Brace core in plank phase"),
        avoidPoints = listOf("Letting hips crash in plank", "Landing stiff-legged")
    ),
    FormGuideMovement(
        type = AnimationType.CRUNCH,
        title = "Bicycle Crunch",
        primaryMuscles = "Abs • Obliques",
        tempoLabel = "CURL • TWIST • EXTEND",
        breathingCue = "Exhale rotating shoulder toward knee, stay steady side to side.",
        supportedEquipment = listOf(EquipmentType.MAT),
        phases = listOf(
            "1. Setup" to "Lower back pressed lightly into mat, fingertips behind ears.",
            "2. Peak" to "Lift shoulder blade rotating opposite armpit toward bent knee.",
            "3. Control" to "Fully extend the opposite leg under steady core tension."
        ),
        doPoints = listOf("Rotate through ribcage", "Keep elbows wide & open"),
        avoidPoints = listOf("Pulling on your neck", "Rushing with momentum")
    )
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormGuideLibrarySheet(
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGuide by remember { mutableStateOf(keyFormGuides.first()) }
    var selectedEquipment by remember(selectedGuide) {
        mutableStateOf(selectedGuide.supportedEquipment.first())
    }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = CircleShape, color = VoltLime, modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Animated Form Guide", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Interactive 60fps posture demos & phase cues",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close form guide")
                }
            }

            // Horizontal Movement Selector
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(keyFormGuides, key = { it.type.name }) { guide ->
                    FilterChip(
                        selected = guide.type == selectedGuide.type,
                        onClick = { selectedGuide = guide },
                        label = { Text(guide.title) },
                        modifier = Modifier.testTag("form_guide_chip_${guide.type.name.lowercase()}")
                    )
                }
            }

            // Animated Canvas Visualizer (Large Hero)
            ExerciseAnimationCanvas(
                animationType = selectedGuide.type,
                equipment = selectedEquipment,
                isPlaying = isPlaying,
                speed = speed,
                tempoLabel = selectedGuide.tempoLabel,
                onTogglePlay = { isPlaying = !isPlaying },
                onCycleSpeed = {
                    speed = when (speed) {
                        0.5f -> 1.0f
                        1.0f -> 1.5f
                        else -> 0.5f
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )

            // Movement Title + Equipment Prop Switcher
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedGuide.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(selectedGuide.primaryMuscles, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = if (speed == 0.5f) "Slow-Mo 0.5x" else "Speed ${speed}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                if (selectedGuide.supportedEquipment.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectedGuide.supportedEquipment.forEach { eq ->
                            FilterChip(
                                selected = selectedEquipment == eq,
                                onClick = { selectedEquipment = eq },
                                label = { Text(eq.label) }
                            )
                        }
                    }
                }
            }

            // Breathing Cue
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "BREATHING RHYTHM",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(selectedGuide.breathingCue, style = MaterialTheme.typography.bodySmall)
                }
            }

            // 3-Step Phase Breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Movement Phases", style = MaterialTheme.typography.titleMedium)
                selectedGuide.phases.forEach { (step, detail) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = step,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.width(64.dp)
                            )
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Do / Avoid Posture Comparison
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldAction.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldAction, modifier = Modifier.size(16.dp))
                            Text("Proper Form", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldAction)
                        }
                        selectedGuide.doPoints.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CoralBurn.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, CoralBurn.copy(alpha = 0.3f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CoralBurn, modifier = Modifier.size(16.dp))
                            Text("Avoid", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CoralBurn)
                        }
                        selectedGuide.avoidPoints.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Got It", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

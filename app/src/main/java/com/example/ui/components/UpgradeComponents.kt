package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FormPulseRepository
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightLogEntity
import com.example.data.model.ActivityLevel
import com.example.data.model.AgeGroup
import com.example.data.model.BiologicalSex
import com.example.data.model.DietPersona
import com.example.data.model.EquipmentMode
import com.example.data.model.FitnessGoal
import com.example.data.model.GenderAgePlanCatalog
import com.example.data.model.PlanTrack
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoralBurn
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.SkyHydrate
import com.example.ui.theme.VoltLime

@Composable
fun SmartCoachInsightCard(
    title: String,
    body: String,
    onActionClick: (() -> Unit)? = null,
    actionLabel: String? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_coach_insight_card"),
        shape = RoundedCornerShape(20.dp),
        color = ObsidianInk,
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = VoltLime.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = VoltLime,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "COACH INSIGHT",
                    style = MaterialTheme.typography.labelSmall,
                    color = VoltLime
                )
                Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onActionClick != null && !actionLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VoltLime,
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onActionClick)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianInk
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryPrepSheet(
    personaTitle: String,
    personaKey: String,
    ingredients: List<String>,
    checkedKeys: Set<String>,
    onToggleItem: (String) -> Unit,
    onResetList: () -> Unit,
    onDismiss: () -> Unit
) {
    val checkedCount = ingredients.count { "$personaKey::$it" in checkedKeys }
    val progress = (checkedCount.toFloat() / ingredients.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = EmeraldAction.copy(alpha = 0.14f), modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ShoppingBasket, contentDescription = null, tint = EmeraldAction)
                        }
                    }
                    Column {
                        Text("Meal Prep List", style = MaterialTheme.typography.headlineMedium)
                        Text("$personaTitle • $checkedCount of ${ingredients.size} ready", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close grocery list")
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = EmeraldAction,
                trackColor = EmeraldAction.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(ingredients, key = { it }) { item ->
                    val isChecked = "$personaKey::$item" in checkedKeys
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isChecked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isChecked) EmeraldAction.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleItem(item) }
                            .testTag("grocery_item_$item")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = if (isChecked) "Checked" else "Unchecked",
                                tint = if (isChecked) EmeraldAction else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = item,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onResetList,
                    modifier = Modifier.testTag("grocery_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Checks")
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Done")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogWeightSheet(
    currentWeightKg: Float,
    onDismiss: () -> Unit,
    onSaveWeight: (Float) -> Unit
) {
    var weight by remember { mutableFloatStateOf(currentWeightKg.coerceIn(30f, 250f)) }
    var textInput by remember { mutableStateOf(String.format("%.1f", weight)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.MonitorWeight, contentDescription = null, tint = SkyHydrate)
                    Text("Log Body Weight", style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close weight sheet")
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    IconButton(
                        onClick = {
                            weight = (weight - 0.5f).coerceIn(30f, 250f)
                            textInput = String.format("%.1f", weight)
                        },
                        modifier = Modifier.size(52.dp).testTag("weight_minus_button")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease weight by 0.5 kg")
                    }
                }
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { raw ->
                        textInput = raw
                        raw.toFloatOrNull()?.let { weight = it.coerceIn(30f, 250f) }
                    },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(140.dp).testTag("weight_input")
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    IconButton(
                        onClick = {
                            weight = (weight + 0.5f).coerceIn(30f, 250f)
                            textInput = String.format("%.1f", weight)
                        },
                        modifier = Modifier.size(52.dp).testTag("weight_plus_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase weight by 0.5 kg")
                    }
                }
            }

            Text(
                text = "Updating your weight automatically recalculates your BMR, calorie allowance, and daily water target.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = { onSaveWeight(weight) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_weight_button")
            ) {
                Text("Save ${String.format("%.1f", weight)} kg", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun WeightTrendChart(
    logs: List<WeightLogEntity>,
    fallbackWeightKg: Float,
    modifier: Modifier = Modifier
) {
    if (logs.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "Current profile weight: ${String.format("%.1f", fallbackWeightKg)} kg. Log today's weigh-in to start tracking your trend curve.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
        return
    }

    val recent = logs.takeLast(10)
    val minW = (recent.minOf { it.weightKg } - 1f)
    val maxW = (recent.maxOf { it.weightKg } + 1f)
    val range = (maxW - minW).coerceAtLeast(1f)
    val lineColor = SkyHydrate
    val guideColor = MaterialTheme.colorScheme.outline

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
        ) {
            val w = size.width
            val h = size.height
            val padH = 18f
            val padV = 16f

            drawLine(guideColor, Offset(0f, padV), Offset(w, padV), strokeWidth = 1.5f)
            drawLine(guideColor, Offset(0f, h - padV), Offset(w, h - padV), strokeWidth = 1.5f)

            val pts = recent.mapIndexed { idx, entry ->
                val x = if (recent.size == 1) w / 2f else padH + (idx.toFloat() / (recent.size - 1)) * (w - padH * 2f)
                val y = (h - padV) - ((entry.weightKg - minW) / range) * (h - padV * 2f)
                Offset(x, y)
            }

            if (pts.size >= 2) {
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        val prev = pts[i - 1]
                        val curr = pts[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(pts.last().x, h - padV)
                    lineTo(pts.first().x, h - padV)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent),
                        startY = padV,
                        endY = h - padV
                    )
                )
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }

            pts.forEachIndexed { idx, pt ->
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(
                    color = if (idx == pts.lastIndex) EmeraldAction else lineColor,
                    radius = 6f,
                    center = pt
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(recent.first().dateKey.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(recent.last().dateKey.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeOnboardingOverlay(
    profile: UserProfileEntity,
    onSkip: () -> Unit,
    onComplete: (
        name: String,
        age: Int,
        heightCm: Int,
        weightKg: Float,
        sex: BiologicalSex,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        persona: DietPersona,
        equipmentMode: EquipmentMode
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(profile.name) }
    var track by remember {
        mutableStateOf(PlanTrack.fromSex(FormPulseRepository.enumValueOrDefault(profile.sex, BiologicalSex.MALE)))
    }
    var ageGroup by remember { mutableStateOf(AgeGroup.fromAge(profile.age)) }
    var goal by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.fitnessGoal, FitnessGoal.WEIGHT_LOSS)) }
    var equipment by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.equipmentMode, EquipmentMode.NO_EQUIPMENT)) }
    var persona by remember { mutableStateOf(FormPulseRepository.enumValueOrDefault(profile.dietPersona, DietPersona.WEIGHT_LOSS)) }

    val matchedDemoPlan = remember(track, ageGroup) {
        GenderAgePlanCatalog.planFor(track, ageGroup)
    }
    val previewTargets = FormPulseRepository.computeTargets(
        profile.copy(
            sex = track.toBiologicalSex().name,
            age = ageGroup.representativeAge,
            fitnessGoal = goal.name,
            dietPersona = persona.name
        )
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianInk,
        contentColor = Color.White
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Atmospheric background hero photo
            LocalCoilImage(
                drawableRes = R.drawable.img_hero_workout_1798186823768,
                contentDescription = "Personal trainer studio",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianInk.copy(alpha = 0.62f),
                                ObsidianInk.copy(alpha = 0.88f),
                                ObsidianInk.copy(alpha = 0.98f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top progress & Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .width(if (idx == step) 28.dp else 10.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (idx <= step) VoltLime else Color.White.copy(alpha = 0.28f))
                            )
                        }
                    }
                    TextButton(onClick = onSkip, modifier = Modifier.testTag("onboarding_skip_button")) {
                        Text("Skip", color = Color.White.copy(alpha = 0.8f))
                    }
                }

                // Step content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                        when (currentStep) {
                            0 -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Surface(shape = RoundedCornerShape(999.dp), color = VoltLime) {
                                    Text(
                                        "FORMPULSE TRAINER",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ObsidianInk,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Text("Train daily.\nFuel smarter.", style = MaterialTheme.typography.displayLarge, color = Color.White)
                                Text(
                                    "Guided workouts with looping animated form models, live voice coaching, dynamic calorie budgets, and personalized meal plans.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("What should Coach call you?") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = VoltLime,
                                        focusedBorderColor = VoltLime,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.42f),
                                        focusedLabelColor = VoltLime,
                                        unfocusedLabelColor = Color.White.copy(alpha = 0.72f),
                                        focusedContainerColor = CharcoalSurface.copy(alpha = 0.55f),
                                        unfocusedContainerColor = CharcoalSurface.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                                )
                                Text("Choose your plan track", style = MaterialTheme.typography.titleSmall, color = VoltLime)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    PlanTrack.entries.forEach { t ->
                                        val isSelected = track == t
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) VoltLime else CharcoalSurface.copy(alpha = 0.85f),
                                            border = BorderStroke(1.dp, if (isSelected) VoltLime else Color.White.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    track = t
                                                    val suggested = GenderAgePlanCatalog.planFor(t, ageGroup)
                                                    goal = suggested.recommendedGoal
                                                    persona = suggested.recommendedPersona
                                                }
                                                .testTag("onboarding_track_${t.name.lowercase()}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = t.label,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isSelected) ObsidianInk else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                                Text("Age group", style = MaterialTheme.typography.titleSmall, color = VoltLime)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AgeGroup.entries.forEach { group ->
                                        val isSelected = ageGroup == group
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                ageGroup = group
                                                val suggested = GenderAgePlanCatalog.planFor(track, group)
                                                goal = suggested.recommendedGoal
                                                persona = suggested.recommendedPersona
                                            },
                                            label = { Text("${group.label} yrs") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = CharcoalSurface.copy(alpha = 0.85f),
                                                labelColor = Color.White.copy(alpha = 0.88f),
                                                selectedContainerColor = VoltLime,
                                                selectedLabelColor = ObsidianInk
                                            ),
                                            border = if (isSelected) null else FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = false,
                                                borderColor = Color.White.copy(alpha = 0.28f),
                                                selectedBorderColor = VoltLime
                                            )
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = CharcoalSurface.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, VoltLime.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "MATCHED: ${matchedDemoPlan.title.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VoltLime
                                        )
                                        Text(
                                            text = matchedDemoPlan.tagline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.82f)
                                        )
                                    }
                                }
                            }

                            1 -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Choose your setup", style = MaterialTheme.typography.displayMedium, color = Color.White)
                                Text(
                                    "Your daily workout plan adapts instantly whenever you switch gear.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                EquipmentMode.entries.forEach { mode ->
                                    val selected = mode == equipment
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (selected) VoltLime else CharcoalSurface,
                                        border = BorderStroke(1.dp, if (selected) VoltLime else CharcoalElevated),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { equipment = mode }
                                            .testTag("onboarding_eq_${mode.name.lowercase()}")
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                mode.label,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (selected) ObsidianInk else Color.White
                                            )
                                            Text(
                                                mode.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (selected) ObsidianInk.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }

                            else -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Goal & dietary style", style = MaterialTheme.typography.displayMedium, color = Color.White)
                                val onboardingChipColors = FilterChipDefaults.filterChipColors(
                                    containerColor = CharcoalSurface.copy(alpha = 0.85f),
                                    labelColor = Color.White.copy(alpha = 0.88f),
                                    selectedContainerColor = VoltLime,
                                    selectedLabelColor = ObsidianInk
                                )
                                val onboardingChipBorder = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = false,
                                    borderColor = Color.White.copy(alpha = 0.28f),
                                    selectedBorderColor = VoltLime
                                )
                                Text("Goal", style = MaterialTheme.typography.titleSmall, color = VoltLime)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FitnessGoal.entries.forEach { g ->
                                        val isSelected = goal == g
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { goal = g },
                                            label = { Text(g.label) },
                                            colors = onboardingChipColors,
                                            border = if (isSelected) null else onboardingChipBorder
                                        )
                                    }
                                }
                                Text("Dietary Type", style = MaterialTheme.typography.titleSmall, color = VoltLime)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DietPersona.entries.forEach { p ->
                                        val isSelected = persona == p
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { persona = p },
                                            label = { Text(p.title) },
                                            colors = onboardingChipColors,
                                            border = if (isSelected) null else onboardingChipBorder
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = CharcoalSurface,
                                    border = BorderStroke(1.dp, VoltLime.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("DAILY BASE ALLOWANCE", style = MaterialTheme.typography.labelSmall, color = VoltLime)
                                        Text("${previewTargets.baseCalories} kcal + workout burn", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                        Text(
                                            "P: ${previewTargets.proteinGrams}g • C: ${previewTargets.carbsGrams}g • F: ${previewTargets.fatGrams}g • Water: ${previewTargets.waterMl} ml",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        TextButton(
                            onClick = { step-- },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Back", color = Color.White)
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 2) {
                                step++
                            } else {
                                onComplete(
                                    name,
                                    ageGroup.representativeAge,
                                    profile.heightCm,
                                    profile.weightKg,
                                    track.toBiologicalSex(),
                                    FormPulseRepository.enumValueOrDefault(profile.activityLevel, ActivityLevel.MODERATE),
                                    goal,
                                    persona,
                                    equipment
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VoltLime, contentColor = ObsidianInk),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = if (step < 2) "Continue" else "Launch My Plan",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
